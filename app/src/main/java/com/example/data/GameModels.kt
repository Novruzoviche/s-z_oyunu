package com.example.data

enum class QuestionType(val raw: String, val displayLabel: String) {
    CLASSIC("classic", "Klassik Sual"),
    IDIOM("idiom", "Deyim / Atalar Sözü"),
    POEM("poem", "Şeir Parçası");

    companion object {
        fun fromRaw(raw: String): QuestionType = when (raw.lowercase(AzLocale.LOCALE)) {
            "idiom" -> IDIOM
            "poem" -> POEM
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

data class QuestionItem(
    val id: Int,
    val type: QuestionType,
    val question: String,
    val answer: String
)

data class StageData(
    val stageId: Int,
    val letterCount: Int,
    val difficulty: StageDifficulty,
    val questions: List<QuestionItem>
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
