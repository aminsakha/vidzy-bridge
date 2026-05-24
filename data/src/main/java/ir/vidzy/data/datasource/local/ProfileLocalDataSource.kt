package ir.vidzy.data.datasource.local

import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.model.entity.toDomain
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileLocalDataSource @Inject constructor(
    private val userDAO: UserDAO,
    private val vidzyPreferences: VidzyPreferences
) {

    fun isUserLogIn(): Boolean = vidzyPreferences.isUserLoggedIn()

    fun getToken(): String? = vidzyPreferences.userToken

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

}
