package mobiledev.unb.ca.nfcquizlab.models

enum class QuizDifficulty(val apiValue: String, val displayName: String) {
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    companion object {
        fun fromApiValue(value: String?): QuizDifficulty =
            entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: EASY
    }
}

enum class QuizCategory(val id: Int, val displayName: String) {
    // Mapped categories to the ones used by Open Trivia DB
    SCIENCE_AND_NATURE(17, "Science & Nature"),
    ANIMALS(27, "Animals"),
    GEOGRAPHY(22, "Geography"),
    ENTERTAINMENT_FILM(11, "Entertainment: Film"),
    CARTOON_AND_ANIMATIONS(32, "Cartoon & Animations");

    companion object {
        fun fromId(id: Int?): QuizCategory =
            entries.find { it.id == id } ?: SCIENCE_AND_NATURE
    }
}
