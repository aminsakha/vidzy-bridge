package ir.vidzy.data.model.response

data class SerialItemResponseDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val ageRange: Int
) : ProductItemDto()

data class SeasonItemResponseDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    var episodes: List<VideoItemResponseDto>?
) : ProductItemDto()

data class VideoItemResponseDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfoDto?,
    val videoHash: String?,
    val ageRange: Int,
    val publishYear: Long,
    val order: Long,
    val duration: Int?
) : ProductItemDto()


data class HomeItemDto(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfoDto?,
    val videoHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order : Long,
    val ageRange: Int?,
    val publishYear: Long?
):ProductItemDto()


data class UserPostInfoDto(val favorite: Boolean)