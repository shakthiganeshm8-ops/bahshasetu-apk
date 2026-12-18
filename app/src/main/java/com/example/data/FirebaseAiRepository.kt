package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.FluencyCoachResult
import com.example.model.QuestionType
import com.example.model.QuizQuestion
import com.example.model.TranslationResult
import com.example.model.WritingFeedbackResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FirebaseAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class FirebaseAiRepository {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedText" to Schema.string(description = "Translation in the target Indian language and native script"),
            "transliteration" to Schema.string(description = "Easy Romanized phonetic transliteration"),
            "pronunciationTip" to Schema.string(description = "Practical pronunciation guide for learners"),
            "culturalNote" to Schema.string(description = "Regional dialect nuance or politeness note"),
            "dialogueExample" to Schema.string(description = "Short natural two-line sample conversation using the phrase")
        )
    )

    private val writingSchema = Schema.obj(
        properties = mapOf(
            "recognizedCharacter" to Schema.string(description = "What character or shape appears in the drawing"),
            "accuracyScore" to Schema.integer(description = "Accuracy score from 0 to 100"),
            "isGoodMatch" to Schema.boolean(description = "True if the written glyph matches the target character recognizably"),
            "strokeFeedback" to Schema.string(description = "Specific constructive stroke and proportion feedback"),
            "encouragement" to Schema.string(description = "Brief encouraging coaching remark")
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear quiz question prompt in English"),
                        "targetPhrase" to Schema.string(description = "Phrase or word in the target Indian native script"),
                        "transliteration" to Schema.string(description = "Romanized pronunciation"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 distinct multiple choice answer options"
                        ),
                        "correctAnswer" to Schema.string(description = "Exact string matching one of the 4 options"),
                        "explanation" to Schema.string(description = "Brief explanation of meaning and regional dialect flavor")
                    )
                ),
                description = "List of 4 regional dialect quiz questions"
            )
        )
    )

    private val fluencySchema = Schema.obj(
        properties = mapOf(
            "replyInDialect" to Schema.string(description = "Natural conversational reply in the native script and dialect"),
            "transliteration" to Schema.string(description = "Romanized pronunciation of the reply"),
            "englishMeaning" to Schema.string(description = "Natural English meaning of the reply"),
            "feedbackTip" to Schema.string(description = "Helpful correction or fluency tip on the learner's attempt")
        )
    )

    private fun jsonConfig(schema: Schema, level: ThinkingLevel, tokens: Int = 4096): GenerationConfig =
        generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = tokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }

    private val primaryTranslationModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, jsonConfig(translationSchema, ThinkingLevel.LOW))
    }
    private val fallbackTranslationModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, jsonConfig(translationSchema, ThinkingLevel.MINIMAL))
    }

    private val primaryWritingModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, jsonConfig(writingSchema, ThinkingLevel.LOW))
    }
    private val fallbackWritingModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, jsonConfig(writingSchema, ThinkingLevel.MINIMAL))
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, jsonConfig(quizSchema, ThinkingLevel.LOW, tokens = 6144))
    }
    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, jsonConfig(quizSchema, ThinkingLevel.MINIMAL, tokens = 6144))
    }

    private val primaryFluencyModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, jsonConfig(fluencySchema, ThinkingLevel.LOW))
    }
    private val fallbackFluencyModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, jsonConfig(fluencySchema, ThinkingLevel.MINIMAL))
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        promptText: String
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(promptText).collect { chunk ->
            buffer.append(chunk.text.orEmpty())
        }
        buffer.toString()
    }

    suspend fun translateWithDialect(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        targetDialect: String
    ): TranslationResult {
        val prompt = """
            You are an expert Indian linguist and regional dialect tutor.
            Translate the following text from $sourceLanguage into $targetLanguage ($targetDialect dialect).
            Keep the translation authentic to how locals in the $targetDialect region actually speak day-to-day.
            Provide the native script translation, clear Romanized transliteration, pronunciation tip, cultural/dialect note, and a short 2-line sample dialogue.
            Text to translate: "$text"
        """.trimIndent()

        val rawJson = streamJson(primaryTranslationModel, fallbackTranslationModel, prompt)
        if (rawJson.isBlank()) throw IllegalStateException("Translator returned an empty response.")
        val json = JSONObject(rawJson)
        return TranslationResult(
            sourceText = text,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            dialect = targetDialect,
            translatedText = json.getString("translatedText"),
            transliteration = json.optString("transliteration", ""),
            pronunciationTip = json.optString("pronunciationTip", ""),
            culturalNote = json.optString("culturalNote", ""),
            dialogueExample = json.optString("dialogueExample", "")
        )
    }

    suspend fun evaluateHandwriting(
        drawnBitmap: Bitmap,
        targetCharacter: String,
        scriptName: String,
        languageName: String,
        pronunciation: String
    ): WritingFeedbackResult {
        val scaledBitmap = scaleBitmapForAi(drawnBitmap, 512)
        val promptContent = content {
            image(scaledBitmap)
            text(
                """
                You are an encouraging Indian script calligraphy teacher for $languageName ($scriptName script).
                The student drew a handwritten attempt on a digital canvas for the target character "$targetCharacter" (pronounced "$pronunciation").
                Evaluate the handwritten strokes in the image against the target character "$targetCharacter".
                If the canvas is blank or scribbles don't resemble "$targetCharacter", give a low accuracyScore and set isGoodMatch to false.
                If it clearly resembles "$targetCharacter", score generously (70-100) and give helpful stroke advice.
                """.trimIndent()
            )
        }

        val rawJson = runWithFallback(primaryWritingModel, fallbackWritingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) throw IllegalStateException("Writing evaluator returned an empty response.")
        val json = JSONObject(rawJson)
        return WritingFeedbackResult(
            recognizedCharacter = json.optString("recognizedCharacter", targetCharacter),
            accuracyScore = json.optInt("accuracyScore", 75).coerceIn(0, 100),
            isGoodMatch = json.optBoolean("isGoodMatch", false),
            strokeFeedback = json.optString("strokeFeedback", "Keep practicing smooth curves and consistent proportions."),
            encouragement = json.optString("encouragement", "Great effort practicing $scriptName script!")
        )
    }

    suspend fun generateDialectQuiz(
        languageName: String,
        dialectName: String,
        topic: String
    ): List<QuizQuestion> {
        val prompt = """
            Create 4 engaging, beginner-to-intermediate interactive quiz questions for learning $languageName in the $dialectName dialect, focused on "$topic".
            Include authentic native script phrases, accurate Romanized transliterations, and 4 distinct options where one exactly matches correctAnswer.
            Highlight real regional vocabulary or phrasing unique to $dialectName where relevant.
        """.trimIndent()

        val rawJson = streamJson(primaryQuizModel, fallbackQuizModel, prompt)
        if (rawJson.isBlank()) throw IllegalStateException("Quiz generator returned an empty response.")
        val json = JSONObject(rawJson)
        val arr = json.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val item = arr.getJSONObject(idx)
            val optsJson = item.getJSONArray("options")
            val options = (0 until optsJson.length()).map { optsJson.getString(it) }
            val correct = item.getString("correctAnswer")
            val finalOptions = if (correct in options) options else (options.dropLast(1) + correct)
            QuizQuestion(
                id = "ai_q_${System.currentTimeMillis()}_$idx",
                type = QuestionType.DIALECT_NUANCE,
                prompt = item.getString("prompt"),
                targetPhrase = item.getString("targetPhrase"),
                transliteration = item.optString("transliteration", ""),
                dialectTag = dialectName,
                options = finalOptions,
                correctAnswer = correct,
                explanation = item.optString("explanation", "")
            )
        }
    }

    suspend fun coachConversation(
        languageName: String,
        dialectName: String,
        userAttempt: String,
        scenario: String
    ): FluencyCoachResult {
        val prompt = """
            You are a warm conversational partner helping a learner become fluent in $languageName ($dialectName dialect).
            Scenario: $scenario.
            The learner said (in English, Romanized $languageName, or native script): "$userAttempt".
            Reply naturally in $languageName ($dialectName dialect) to continue the scenario, provide transliteration, English meaning, and one friendly tip to sound even more fluent in $dialectName.
        """.trimIndent()

        val rawJson = streamJson(primaryFluencyModel, fallbackFluencyModel, prompt)
        if (rawJson.isBlank()) throw IllegalStateException("Fluency coach returned an empty response.")
        val json = JSONObject(rawJson)
        return FluencyCoachResult(
            replyInDialect = json.getString("replyInDialect"),
            transliteration = json.optString("transliteration", ""),
            englishMeaning = json.optString("englishMeaning", ""),
            feedbackTip = json.optString("feedbackTip", "")
        )
    }

    private fun scaleBitmapForAi(source: Bitmap, maxDim: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDim && height <= maxDim) return source
        val ratio = minOf(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
