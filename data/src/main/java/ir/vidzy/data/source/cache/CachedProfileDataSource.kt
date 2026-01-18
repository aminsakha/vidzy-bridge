package ir.vidzy.data.source.cache

import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val userDAO: UserDAO) {

    fun isLoggedIn(): Boolean {
        return vidzyPreferences.isUserLoggedIn()
    }

    fun getChildProfile(): Flow<User?> = userDAO.getUser().map { it?.toDomain(true) }

    suspend fun saveUserProfile(
        newName: String?,
        newAge: Int,
        newAvatar: String?,
        isAuthorized: Boolean,
        isChild: Boolean
    ) {
        val user = userDAO.getUser().firstOrNull()
        user?.let {
            it.name = newName
            it.age = newAge
            it.image = newAvatar
            it.isAuthorized = isAuthorized
            it.isChild = isChild
            userDAO.saveUser(it)
        }
    }

    fun getSupportNumber(): String {
        return vidzyPreferences.supportNumber?.let {
            it
        } ?: kotlin.run {
            ""
        }
    }

}