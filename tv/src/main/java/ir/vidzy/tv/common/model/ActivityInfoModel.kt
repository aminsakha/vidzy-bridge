package ir.vidzy.tv.common.model

data class ActivityInfoModel(
    var disliked: Boolean,
    val entityId: Long,
    var liked: Boolean,
    var numOfDisLikes: Int,
    var numOfLikes: Int,
    val postId: Long,
) {

    fun like() {
        if (disliked) numOfDisLikes--
        disliked = false
        liked = true
        numOfLikes++
    }

    fun removeLike() {
        liked = false
        numOfLikes--
    }

    fun disLike() {
        if (liked) numOfLikes--
        liked = false
        disliked = true
        numOfDisLikes++
    }

    fun removeDisLike() {
        disliked = false
        numOfDisLikes--
    }
}
