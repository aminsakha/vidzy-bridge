package ir.vidzy.domain.model

data class Home(
    override val postId: Long,
    override val entityId: Long,
    override val type: ProductType?,
    override val name: String,
    override val description: String?,
    override val price: Int,
    override val thumbnail: String?,
    val isFaved: Boolean,
    val videoHash: String?,
    val jsonAnimationHash: String?,
    val link: String?,
    val gifHash: String?,
    val order: Long,
    val ageRange: Int?,
    val publishYear: Long?,
    ) : Product()

data class HomeGroup(
    val title: String,
    val englishTagName: String,
    val categoryImageHash: String?,
    val items: List<Home>,
    val type: HomeProductType
)

enum class HomeProductType {
    Serials, Films, Banners, Characters, Others
}