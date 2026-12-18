package com.example.model

data class RegionalDialect(
    val id: String,
    val name: String,
    val region: String,
    val signatureGreeting: String,
    val greetingMeaning: String,
    val dialectNote: String,
)

data class IndianLanguage(
    val id: String,
    val name: String,
    val nativeName: String,
    val scriptName: String,
    val localeTag: String,
    val accentColorHex: Long,
    val sampleAkshara: String,
    val speakersInfo: String,
    val dialects: List<RegionalDialect>,
    val units: List<LessonUnit>,
    val writingCharacters: List<WritingCharacter>,
)

data class LessonUnit(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val xpReward: Int,
    val questions: List<QuizQuestion>,
)

enum class QuestionType {
    MULTIPLE_CHOICE,
    SENTENCE_BUILDER,
    DIALECT_NUANCE,
    SCRIPT_RECOGNITION
}

data class QuizQuestion(
    val id: String,
    val type: QuestionType,
    val prompt: String,
    val targetPhrase: String,
    val transliteration: String,
    val dialectTag: String,
    val options: List<String>,
    val correctAnswer: String,
    val wordBank: List<String> = emptyList(),
    val explanation: String = "",
)

data class WritingCharacter(
    val id: String,
    val character: String,
    val transliteration: String,
    val phoneticHint: String,
    val strokeTip: String,
    val sampleWord: String,
    val sampleMeaning: String,
    val category: String,
)

data class TranslationResult(
    val sourceText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val dialect: String,
    val translatedText: String,
    val transliteration: String,
    val pronunciationTip: String,
    val culturalNote: String,
    val dialogueExample: String,
)

data class WritingFeedbackResult(
    val recognizedCharacter: String,
    val accuracyScore: Int,
    val isGoodMatch: Boolean,
    val strokeFeedback: String,
    val encouragement: String,
)

data class FluencyCoachResult(
    val replyInDialect: String,
    val transliteration: String,
    val englishMeaning: String,
    val feedbackTip: String,
)
