package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.User

interface IProfileRepository {


    fun isLoggedIn(): Boolean

    suspend fun getProfile(): Result<User>

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit>

    suspend fun getAvatars(): Result<List<AvatarCategory>>

    suspend fun getAvatarsForGuest(): Result<List<Avatar>>

}