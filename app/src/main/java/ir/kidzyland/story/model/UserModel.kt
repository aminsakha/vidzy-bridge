package ir.kidzyland.story.model

import android.content.Context
import android.text.TextUtils
import ir.kidzyland.story.R


data class UserModel(
    val userId: Long,
    var fullName: String?,
    var avatar: String?,
    var age: Int?
) {
    fun isGuest(): Boolean = userId == 0L

    fun getDisplayName(context: Context): String {
        return if (!TextUtils.isEmpty(fullName))
            fullName!!
        else
            context.getString(R.string.default_username)
    }

}

data class UserStatusModel(
    // in seconds
    val bannedTime: Long,
    val username: String?,
    val avatar: String?,
)