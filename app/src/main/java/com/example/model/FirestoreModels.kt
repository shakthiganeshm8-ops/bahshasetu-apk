package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class LeagueTier(
    val title: String,
    val culturalTitle: String,
    val minXp: Long,
    val badgeEmoji: String
) {
    Bronze("Bronze", "Tamra (Bronze)", 0L, "🪔"),
    Silver("Silver", "Chandi (Silver)", 150L, "🌙"),
    Gold("Gold", "Swarna (Gold)", 400L, "👑"),
    Emerald("Emerald", "Panna (Emerald)", 900L, "🦚"),
    Diamond("Diamond", "Heera (Diamond)", 1800L, "💎");

    companion object {
        fun fromName(raw: String?): LeagueTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: Bronze

        fun forXp(totalXp: Long): LeagueTier =
            entries.lastOrNull { totalXp >= it.minXp } ?: Bronze
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String = "",
    val selectedLanguageId: String = "hindi",
    val selectedDialectId: String = "hindi_standard",
    val totalXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val dailyXp: Long = 0L,
    val dailyGoalXp: Long = 50L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val lastActiveDay: String = "",
    val league: String = "Bronze",
    val avatarIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val languageId: String = "",
    val dialectId: String = "",
    val stars: Long = 0L,
    val bestScore: Long = 0L,
    val xpEarned: Long = 0L,
    val completedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedPhrase(
    @DocumentId val id: String = "",
    val sourceText: String = "",
    val sourceLanguage: String = "",
    val targetLanguage: String = "",
    val dialect: String = "",
    val translatedText: String = "",
    val transliteration: String = "",
    val pronunciationTip: String = "",
    val culturalNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val visibility: String = "PUBLIC",
    val totalXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val currentStreak: Long = 0L,
    val league: String = "Bronze",
    val activeLanguageName: String = "Hindi",
    val avatarIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
