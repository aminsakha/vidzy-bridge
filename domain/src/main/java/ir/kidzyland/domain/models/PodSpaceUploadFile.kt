package ir.kidzyland.domain.models

data class PodSpaceUploadFile(
    val hash: String? = null,
    val name: String,
    val progress: Int = 0,
) {
    fun isCompleted() = !hash.isNullOrEmpty()
}
