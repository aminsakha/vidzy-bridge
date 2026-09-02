package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import kotlinx.coroutines.flow.Flow

interface IProfileRepository {

    fun isUserLogIn(): Boolean

    fun getToken(): String?

    fun getUserProfile(): Flow<User?>

    suspend fun getAuthorizedChildren(): Result<List<User>>

    suspend fun updateUserProfile(): Result<Unit>
}
