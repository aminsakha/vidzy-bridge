package ir.vidzy.data.model.response

data class SerialItem(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val ageRange: Int
) : ProductItem()

data class SeasonItem(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    var episodes: List<VideoItem>?
) : ProductItem()

data class VideoItem(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfo?,
    val videoHash: String?,
    val ageRange: Int,
    val publishYear: Long,
    val order: Long,
    val duration: Int?
) : ProductItem()


data class HomeItem(
    override val postId: Long,
    override val entityId: Long,
    override val cmsProductTypeUniqueId: String,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val imageHash: String?,
    val userPostInfo: UserPostInfo?,
    val videoHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order: Long,
    val ageRange: Int?,
    val publishYear: Long?
) : ProductItem()


data class UserPostInfo(val favorite: Boolean)