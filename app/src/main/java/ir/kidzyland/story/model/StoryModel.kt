package ir.kidzyland.story.model

import android.os.Parcelable
import ir.kidzyland.data.models.entity.UserEntity
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StoryModel(
    val id: Int,
    val entityId : Int,
    val imagesGallery: List<String>?,
    val numOfComments: Int?,
    val numOfDisLikes: Int?,
    val numOfFavorites: Int?,
    val numOfLikes: Int?,
    val numOfShare: Int?,
    val storyCollectionId: Int?,
    val tags: List<String>?,
    val timelineId: Int?,
    val storyInfo: StoryInfoModel?
) : Parcelable{

    //fun isLocked(): Boolean = storyInfo.price!!.toLong() > 0 && storyInfo.audioFile.isNullOrEmpty() && !hasSubscription

}


data class Rate(
    val myRate: Int,
    val rateCount: Int,
    val rate_: Int
)

data class UserPostInfo(
    val disliked: Boolean,
    val favorite: Boolean,
    val liked: Boolean,
    val postId: Int
)