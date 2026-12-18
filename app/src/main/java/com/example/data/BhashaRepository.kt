package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.LeaderboardEntry
import com.example.model.LeagueTier
import com.example.model.LessonProgress
import com.example.model.SavedPhrase
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class BhashaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    private fun sanitizeDisplayName(user: FirebaseUser): String {
        val raw = user.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: user.email?.substringBefore('@')?.trim()?.takeIf { it.isNotEmpty() }
            ?: "Learner"
        return raw.take(60)
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/lesson_progress"
        emitAll(
            db.collection("users").document(userId).collection("lesson_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedPhrases(userId: String): Flow<List<SavedPhrase>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/saved_phrases"
        emitAll(
            db.collection("users").document(userId).collection("saved_phrases")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedPhrase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.weeklyXp }
                                .thenByDescending { it.totalXp }
                                .thenByDescending { it.currentStreak }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Signed-in user mismatch." }

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val displayName = sanitizeDisplayName(user)
            val today = todayDateKey()

            if (!snap.exists()) {
                val defaultLang = CurriculumCatalog.languages.first()
                val defaultDialect = defaultLang.dialects.first()
                val avatarIndex = ((uid.hashCode().toLong() and 0x7FFFFFFFL) % 12L)
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to user.email?.take(120),
                    "selectedLanguageId" to defaultLang.id,
                    "selectedDialectId" to defaultDialect.id,
                    "totalXp" to 0L,
                    "weeklyXp" to 0L,
                    "dailyXp" to 0L,
                    "dailyGoalXp" to 50L,
                    "currentStreak" to 0L,
                    "longestStreak" to 0L,
                    "lastActiveDay" to "",
                    "league" to LeagueTier.Bronze.name,
                    "avatarIndex" to avatarIndex,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                userRef.set(profilePayload).await()

                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "visibility" to "PUBLIC",
                    "totalXp" to 0L,
                    "weeklyXp" to 0L,
                    "currentStreak" to 0L,
                    "league" to LeagueTier.Bronze.name,
                    "activeLanguageName" to defaultLang.name,
                    "avatarIndex" to avatarIndex,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("leaderboard").document(uid).set(lbPayload).await()
            } else {
                val existingProfile = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existingProfile != null) {
                    if (existingProfile.lastActiveDay.isNotBlank() &&
                        existingProfile.lastActiveDay != today &&
                        existingProfile.dailyXp > 0L
                    ) {
                        userRef.update(
                            mapOf(
                                "dailyXp" to 0L,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    val lbRef = db.collection("leaderboard").document(uid)
                    val lbSnap = lbRef.get().await()
                    if (!lbSnap.exists()) {
                        val langName = CurriculumCatalog.findLanguage(existingProfile.selectedLanguageId).name
                        lbRef.set(
                            mapOf(
                                "userId" to uid,
                                "displayName" to existingProfile.displayName.ifBlank { displayName }.take(60),
                                "visibility" to "PUBLIC",
                                "totalXp" to existingProfile.totalXp,
                                "weeklyXp" to existingProfile.weeklyXp,
                                "currentStreak" to existingProfile.currentStreak,
                                "league" to LeagueTier.fromName(existingProfile.league).name,
                                "activeLanguageName" to langName,
                                "avatarIndex" to existingProfile.avatarIndex.coerceIn(0L, 11L),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedLanguage(
        userId: String,
        languageId: String,
        dialectId: String,
        languageName: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(languageId.length in 1..32)
            require(dialectId.length in 1..48)
            require(languageName.length in 1..48)

            db.collection("users").document(uid).update(
                mapOf(
                    "selectedLanguageId" to languageId,
                    "selectedDialectId" to dialectId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf(
                        "activeLanguageName" to languageName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(userId: String, goalXp: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeGoal = goalXp.coerceIn(10L, 500L)
            db.collection("users").document(uid).update(
                mapOf(
                    "dailyGoalXp" to safeGoal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordPracticeCompletion(
        userId: String,
        languageId: String,
        dialectId: String,
        languageName: String,
        lessonId: String?,
        quizScorePercent: Int?,
        xpGain: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeXpGain = xpGain.coerceIn(1L, 500L)

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val profile = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, displayName = auth.currentUser?.displayName ?: "Learner")

            val today = todayDateKey()
            val yesterday = yesterdayDateKey()

            val newDailyXp = if (profile.lastActiveDay == today) {
                (profile.dailyXp + safeXpGain).coerceAtMost(100_000L)
            } else {
                safeXpGain
            }
            val newTotalXp = (profile.totalXp + safeXpGain).coerceAtMost(10_000_000L)
            val newWeeklyXp = (profile.weeklyXp + safeXpGain).coerceAtMost(1_000_000L)
            val newStreak = when (profile.lastActiveDay) {
                today -> maxOf(1L, profile.currentStreak)
                yesterday -> (profile.currentStreak + 1L).coerceAtMost(36_500L)
                else -> 1L
            }
            val newLongest = maxOf(profile.longestStreak, newStreak).coerceAtMost(36_500L)
            val newLeague = LeagueTier.forXp(newTotalXp).name

            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "totalXp" to newTotalXp,
                        "weeklyXp" to newWeeklyXp,
                        "dailyXp" to newDailyXp,
                        "currentStreak" to newStreak,
                        "longestStreak" to newLongest,
                        "lastActiveDay" to today,
                        "league" to newLeague,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val displayName = profile.displayName.ifBlank { "Learner" }.take(60)
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "selectedLanguageId" to languageId,
                        "selectedDialectId" to dialectId,
                        "totalXp" to newTotalXp,
                        "weeklyXp" to newWeeklyXp,
                        "dailyXp" to newDailyXp,
                        "dailyGoalXp" to profile.dailyGoalXp.coerceIn(10L, 500L),
                        "currentStreak" to newStreak,
                        "longestStreak" to newLongest,
                        "lastActiveDay" to today,
                        "league" to newLeague,
                        "avatarIndex" to profile.avatarIndex.coerceIn(0L, 11L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            val safeName = profile.displayName.ifBlank { "Learner" }.take(60)
            if (lbSnap.exists()) {
                lbRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "visibility" to "PUBLIC",
                        "totalXp" to newTotalXp,
                        "weeklyXp" to newWeeklyXp,
                        "currentStreak" to newStreak,
                        "league" to newLeague,
                        "activeLanguageName" to languageName.take(48),
                        "avatarIndex" to profile.avatarIndex.coerceIn(0L, 11L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "visibility" to "PUBLIC",
                        "totalXp" to newTotalXp,
                        "weeklyXp" to newWeeklyXp,
                        "currentStreak" to newStreak,
                        "league" to newLeague,
                        "activeLanguageName" to languageName.take(48),
                        "avatarIndex" to profile.avatarIndex.coerceIn(0L, 11L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!lessonId.isNullOrBlank()) {
                val safeLessonId = lessonId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
                val progressRef = userRef.collection("lesson_progress").document(safeLessonId)
                val progressSnap = progressRef.get().await()
                val score = (quizScorePercent ?: 100).coerceIn(0, 100).toLong()
                val stars = when {
                    score >= 90L -> 3L
                    score >= 65L -> 2L
                    else -> 1L
                }
                if (progressSnap.exists()) {
                    val existing = progressSnap.toObject(
                        LessonProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    progressRef.update(
                        mapOf(
                            "dialectId" to dialectId.take(48),
                            "stars" to maxOf(existing?.stars ?: 0L, stars).coerceIn(0L, 3L),
                            "bestScore" to maxOf(existing?.bestScore ?: 0L, score).coerceIn(0L, 100L),
                            "xpEarned" to ((existing?.xpEarned ?: 0L) + safeXpGain).coerceAtMost(100_000L),
                            "completedCount" to ((existing?.completedCount ?: 0L) + 1L).coerceAtMost(10_000L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    progressRef.set(
                        mapOf(
                            "lessonId" to safeLessonId,
                            "languageId" to languageId.take(32),
                            "dialectId" to dialectId.take(48),
                            "stars" to stars,
                            "bestScore" to score,
                            "xpEarned" to safeXpGain,
                            "completedCount" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun savePhrase(userId: String, phrase: SavedPhrase): Result<Unit> {
        val phraseId = UUID.randomUUID().toString()
        val path = "users/$userId/saved_phrases/$phraseId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val source = phrase.sourceText.trim().take(500)
            val translated = phrase.translatedText.trim().take(1000)
            require(source.isNotEmpty()) { "Source text cannot be empty" }
            require(translated.isNotEmpty()) { "Translated text cannot be empty" }

            db.collection("users").document(uid).collection("saved_phrases").document(phraseId)
                .set(
                    mapOf(
                        "sourceText" to source,
                        "sourceLanguage" to phrase.sourceLanguage.ifBlank { "English" }.take(48),
                        "targetLanguage" to phrase.targetLanguage.ifBlank { "Hindi" }.take(48),
                        "dialect" to phrase.dialect.ifBlank { "Standard" }.take(64),
                        "translatedText" to translated,
                        "transliteration" to phrase.transliteration.take(1000),
                        "pronunciationTip" to phrase.pronunciationTip.take(500),
                        "culturalNote" to phrase.culturalNote.take(500),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedPhrase(userId: String, phraseId: String): Result<Unit> {
        val path = "users/$userId/saved_phrases/$phraseId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(phraseId.isNotBlank())
            db.collection("users").document(uid).collection("saved_phrases").document(phraseId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
