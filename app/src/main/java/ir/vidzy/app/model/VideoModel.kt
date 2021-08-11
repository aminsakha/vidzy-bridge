package ir.vidzy.app.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 * Could be a season's episode or a film
 */

@Parcelize
data class VideoModel(val entityId: Long, val postId: Long, val title: String, val image: String?, val videoHash: String?, var isFaved: Boolean): Parcelable

data class VideoGroupModel(val title: String, val items: MutableList<VideoModel>)