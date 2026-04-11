package ir.kidzyland.data.source.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.entity.toEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.models.auth.SavedToken
import ir.kidzyland.domain.models.auth.VerifyOtpForParent
import javax.inject.Inject

class AuthLocalDataSource
@Inject
constructor(
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val gson: Gson,
) {

    fun isLoggedIn(): Boolean = storyPreferences.isUserLoggedIn()

    suspend fun saveUser(userEntity: UserEntity) {
        userDAO.removeTable()
        userDAO.saveUser(userEntity)
    }

    fun getSavedMobileNumber(): String? = storyPreferences.loggedInMobileNumber

    fun saveKeyId(keyId: String?) {
        storyPreferences.keyId = keyId
    }

    fun getKeyId() = storyPreferences.keyId

    suspend fun saveMobileAndVerifiedData(data: VerifyOtpForParent, mobileNumber: String) {
        storyPreferences.apply {
            parentIdToken = data.idToken
            loggedInMobileNumber = mobileNumber
            parentRefreshToken = data.refreshToken
            updateToken(userToken = data.accessToken, refreshToken = data.refreshToken)
        }
        saveUser(data.toEntity(mobileNumber))
    }

    fun getParentRefreshToken(): String? = storyPreferences.parentRefreshToken

    fun getToken() = storyPreferences.userToken

    fun setAccessToken(accessToken: String) {
        storyPreferences.userToken = accessToken
    }

    fun getRefreshToken() = storyPreferences.refreshToken

    fun setRefreshToken(refreshToken: String) {
        storyPreferences.refreshToken = refreshToken
    }

    fun updateToken(accessToken: String?, refreshToken: String?) {
        storyPreferences.updateToken(userToken = accessToken, refreshToken = refreshToken)
    }

    fun getLoggedInPhoneNumber(): String = storyPreferences.loggedInMobileNumber ?: ""

    fun getSavedRefreshTokens(): List<SavedToken> {
        val json = storyPreferences.savedRefreshTokens ?: return emptyList()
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
            storyPreferences.savedRefreshTokens = gson.toJson(currentTokens)
        }
    }

    fun removeSavedRefreshToken(token: String) {
        val currentTokens = getSavedRefreshTokens().filter { it.token != token }
        storyPreferences.savedRefreshTokens = gson.toJson(currentTokens)
    }
}
