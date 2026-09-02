package ir.vidzy.data.model.response

import com.google.gson.annotations.SerializedName
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.HomeSection

data class HomePageItemDto(
    @SerializedName("orderNumber") val order: Int,
    @SerializedName("listType") val type: String,
    @SerializedName("persianListName") val persianTitle: String,
    @SerializedName("englishListName") val englishTitle: String,
    @SerializedName("entities") val homeItems: MutableList<HomeItemDto>?,
    @SerializedName("imageHash") val categoryImageHash: String?,
)

internal fun HomePageItemDto.toDomain(): HomeSection {
    return HomeSection(
        title = persianTitle,
        englishTagName = englishTitle,
        categoryImageHash = categoryImageHash,
        items = homeItems?.map { it.toDomain() } ?: kotlin.run { arrayListOf() },
        type =
            when (englishTitle) {
                "mainPageBanners" -> HomeProductType.Banners
                "film_products" -> HomeProductType.Films
                "serial_products" -> HomeProductType.Serials
                "character_products" -> HomeProductType.Characters
                else -> HomeProductType.Others
            },
    )
}
