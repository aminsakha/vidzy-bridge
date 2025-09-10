package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.User
import kotlinx.coroutines.flow.Flow

interface IProfileRepository {


    fun isLoggedIn(): Boolean

    fun getChildProfile(needUpdated: Boolean): Flow<Result<User>>

    suspend fun getAvatars(): Result<List<AvatarCategory>>

    suspend fun getAvatarsForLogin(): Result<List<Avatar>>

    fun getSavedMobileNumber():String?

    fun getSupportNumber():String

    fun settingIconIsClicked(): Boolean

    fun setSettingIconIsClicked()


}