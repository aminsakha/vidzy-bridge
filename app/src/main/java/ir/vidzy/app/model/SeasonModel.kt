package ir.vidzy.app.model

import ir.vidzy.app.util.extension.keepSubstringAfterDelimiter

data class SeasonModel(
    val id: Long,
    val title: String,
    val image: String?,
    val episodes: List<VideoModel>?
) {

    fun getSerialName() = this.title.substringBefore("فصل").replace("-", " ")

    fun getSeasonName() = this.title.keepSubstringAfterDelimiter("فصل").replace("-", " ")
}