package ir.vidzy.domain.model

data class ChallengeQuestion(
    val displayType: DisplayType,
    val questions: List<ChallengeSingleQuestion>
)

data class ChallengeSingleQuestion(
    val id: Long,
    val title: String,
    val type: QuestionType,
    val order: Int,
    val config: Config? = null,
    val options: List<FormOption>? = null
)

data class FormOption(
    val id: Long,
    val title: String,
    val type: String,
    val order: Int,
    val config: Config? = null
)

data class Config(
    val imageUrl: String? = null,
    val maxFileSize: Long? = null,
    val limitFileSize: Boolean? = null,
    val helper: String? = null
)

enum class QuestionType {
    TEXT_BOX,
    TEXT_AREA,
    RADIO,
    CHECK_BOX,
    IMAGE_CHOICE,
    FILE,
    NONE
}

enum class DisplayType {
    CLASSIC, CARD
}
