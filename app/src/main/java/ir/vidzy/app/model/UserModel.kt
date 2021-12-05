package ir.vidzy.app.model

import android.content.Context
import android.text.TextUtils
import ir.vidzy.app.R

data class UserModel(
    val userId: Long,
    var fullName: String?,
    var avatar: String?,
    var age: Int = 1
) {
    fun isGuest(): Boolean = userId == 0L

    fun getDisplayName(context: Context): String {
        return if (!TextUtils.isEmpty(fullName))
            fullName!!
        else
            context.getString(R.string.default_username)
    }
}