package ir.kidzyland.data.models.response.story

import com.google.gson.annotations.SerializedName
import ir.kidzyland.domain.models.story.CategoryStory

data class CategoryStoryDto(
    val entityId: Long,
    val name: String?,
    val rate: RateDto?,
    val customFields: CustomFieldsDto?,
    val imageHash: String? = null,
) {
    data class RateDto(
        val rate: Float?,
    )

    data class CustomFieldsDto(
        @SerializedName("persianName") val persianName: FieldDto?,
        @SerializedName("previewImage") val previewImage: FieldDto?,
    )

    data class FieldDto(
        @SerializedName("fieldValue") val value: String?,
    )
}

internal fun CategoryStoryDto.toDomain(imageBaseUrl: String) =
    CategoryStory(
        entityId = entityId,
        name = customFields?.persianName?.value?.takeIf(String::isNotBlank) ?: name.orEmpty(),
        previewImageUrl = customFields?.previewImage?.value.toImageUrl(imageBaseUrl)
            ?: imageHash.toImageUrl(imageBaseUrl),
        rate = rate?.rate ?: 0f,
    )

private fun String?.toImageUrl(imageBaseUrl: String): String? =
    takeUnless { it.isNullOrBlank() }?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) path else imageBaseUrl + path
    }
