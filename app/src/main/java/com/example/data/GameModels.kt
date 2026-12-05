package com.example.data

enum class QuestionType(val raw: String, val displayLabel: String) {
    CLASSIC("classic", "Klassik Sual"),
    IDIOM("idiom", "Deyim / Atalar Sözü"),
    POEM("poem", "Şeir Parçası"),
    SYNONYM("synonym", "Sinonimlər"),
    ANTONYM("antonym", "Antonimlər"),
    POEM_COMPLETE("poem_complete", "Şeir Tamamlama"),
    DIALECT("dialect", "Dialekt və Bölgə");

    companion object {
        fun fromRaw(raw: String): QuestionType = when (raw.lowercase(AzLocale.LOCALE)) {
            "idiom" -> IDIOM
            "poem" -> POEM
            "synonym" -> SYNONYM
            "antonym" -> ANTONYM
            "poem_complete" -> POEM_COMPLETE
            "dialect" -> DIALECT
            else -> CLASSIC
        }
    }
}

enum class StageDifficulty(
    val raw: String,
    val displayLabel: String,
    val bonusLettersPerSolve: Int
) {
    EASY("asan", "Asan", 2),
    HARD("cetin", "Çətin", 1);

    companion object {
        fun fromRaw(raw: String): StageDifficulty = when (raw.lowercase(AzLocale.LOCALE)) {
            "cetin", "çətin" -> HARD
            else -> EASY
        }
    }
}

enum class PuzzleMode {
    CHAPTER,
    WEEKLY_LETTER,
    SEASONAL,
    COMMUNITY,
    RACE
}

data class QuestionItem(
    val id: Int,
    val type: QuestionType,
    val question: String,
    val answer: String,
    val helperHint: String? = null,
    val wordInfo: String? = null
)

data class StageData(
    val stageId: Int,
    val letterCount: Int,
    val difficulty: StageDifficulty,
    val questions: List<QuestionItem>,
    val isMixedLength: Boolean = false
)

data class ArtifactBook(
    val title: String,
    val subtitle: String,
    val unlockedContent: String
)

data class ChapterMeta(
    val chapterId: Int,
    val title: String,
    val theme: String,
    val artifactBook: ArtifactBook
)

data class ChapterData(
    val meta: ChapterMeta,
    val stages: List<StageData>
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String
)

data class SeasonalEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateWindowLabel: String,
    val rewardCoins: Int,
    val stage: StageData,
    val isActiveNow: Boolean
)

data class WeeklyLetterChallenge(
    val weekKey: String,
    val targetLetter: Char,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val stage: StageData
)

enum class WordleTileState {
    EMPTY,
    ABSENT,
    PRESENT,
    CORRECT
}
