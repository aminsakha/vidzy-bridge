package ir.vidzy.tv.common.model

data class SeasonModel(
    val id: Long,
    val title: String,
    val image: String?,
    val episodes: List<VideoModel>?,
) {

    fun getSerialName() = this.title.substringBefore("فصل").replace("-", " ")

    fun getSeasonName() = this.title.keepSubstringAfterDelimiter("فصل").replace("-", " ")
}

fun String.keepSubstringAfterDelimiter(delimiter: String): String {
    val index = this.indexOf(delimiter)
    return if (index != -1) this.substring(index, this.length) else this
}
