package ir.vidzy.data.model.response.search

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video

data class SearchResultDto(
    @SerializedName("entityId") val entityId: Long,
    @SerializedName("cmsProductTypeUniqueId") val type: String,
    @SerializedName("name") val title: String,
    @SerializedName("imageHash") val thumbnailHash: String?,
    @SerializedName("desktopCoverHash") val desktopCover: String?,
)

internal fun SearchResultDto.toDomain(): Video =
    Video(
        postId = 0,
        entityId = entityId,
        type = type.toProductType(),
        name = title,
        description = null,
        thumbnail = thumbnailHash,
        isFaved = false,
        videoHash = null,
        ageRange = null,
        duration = null,
        desktopCover = desktopCover
    )

private fun String.toProductType(): ProductType =
    when (this) {
        "serial" -> ProductType.Serial
        "season" -> ProductType.Season
        "episode" -> ProductType.Episode
        else -> ProductType.Film
    }
