package ir.vidzy.data.datasource.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SavedToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthLocalDataSource
@Inject
constructor(
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val vidzyPreferences: VidzyPreferences,
    private val gson: Gson,
) {

    fun userNotLoggedIn(): Boolean = vidzyPreferences.userNotLoggedIn()

    fun getSavedMobileNumber(): String? = vidzyPreferences.userPhoneNumber

    fun getSavedUserName(): String? = vidzyPreferences.loggedInUsername

    fun getKeyId(): String? = vidzyPreferences.keyId

    fun getUserSsoId(): Long? = vidzyPreferences.userSsoId

    fun getParentIdToken(): String? = vidzyPreferences.parentIdToken

    fun saveKeyId(keyId: String?) {
        vidzyPreferences.keyId = keyId
    }

    fun saveSsoId(childSSOId: Long) {
        vidzyPreferences.userSsoId = childSSOId
    }

    fun saveUserPhoneNumber(phoneNumber: String?) {
        vidzyPreferences.userPhoneNumber = phoneNumber
    }

    fun saveParentToken(parentRefreshToken: String?, parentIdToken: String?) {
        vidzyPreferences.parentRefreshToken = parentRefreshToken
        vidzyPreferences.parentIdToken = parentIdToken
    }

    fun saveUserTokens(accessToken: String, refreshToken: String) {
        vidzyPreferences.userToken = accessToken
        vidzyPreferences.refreshToken = refreshToken
        vidzyPreferences.updateTokenTime()
    }

    suspend fun saveUserInDatabase(userEntity: UserEntity) {
        // first remove old user data then save new user
        userDAO.removeTable()
        userDAO.saveUser(userEntity)
    }

    suspend fun saveProfileDataAndUpdateSubscription(userEntity: UserEntity): Result<Boolean> {
        saveUserInDatabase(userEntity)
        return Result.Success(false)
    }

    suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        vidzyPreferences.clearAll()
    }

    fun getToken() = vidzyPreferences.userToken

    fun setAccessToken(accessToken: String) {
        vidzyPreferences.userToken = accessToken
    }

    fun getRefreshToken() = vidzyPreferences.refreshToken ?: ""

    fun setRefreshToken(refreshToken: String) {
        vidzyPreferences.refreshToken = refreshToken
    }

    fun getSavedRefreshTokens(): List<SavedToken> {
        val json = vidzyPreferences.savedRefreshTokens ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SavedToken>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addSavedRefreshToken(token: String, name: String?) {
        val currentTokens = getSavedRefreshTokens().toMutableList()
        if (currentTokens.none { it.token == token }) {
            currentTokens.add(0, SavedToken(name, token))
            vidzyPreferences.savedRefreshTokens = gson.toJson(currentTokens)
        }
    }

    fun removeSavedRefreshToken(token: String) {
        val currentTokens = getSavedRefreshTokens().filter { it.token != token }
        vidzyPreferences.savedRefreshTokens = gson.toJson(currentTokens)
    }
}
