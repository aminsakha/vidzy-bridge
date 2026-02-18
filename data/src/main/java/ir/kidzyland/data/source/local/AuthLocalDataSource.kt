package ir.kidzyland.data.source.local


import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.entity.toEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.models.auth.VerifyOtpForParent
import javax.inject.Inject

class AuthLocalDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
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


    suspend fun saveMobileAndVerifiedData(
        data: VerifyOtpForParent,
        mobileNumber: String,
    ) {
        storyPreferences.apply {
            parentIdToken = data.idToken
            loggedInMobileNumber = mobileNumber
            parentRefreshToken = data.refreshToken
            updateToken(
                userToken = data.accessToken,
                refreshToken = data.refreshToken,
            )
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
        storyPreferences.updateToken(
            userToken = accessToken,
            refreshToken = refreshToken
        )
    }

    fun getLoggedInPhoneNumber(): String = storyPreferences.loggedInMobileNumber ?: ""

}