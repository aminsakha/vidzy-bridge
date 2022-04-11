package ir.kidzyland.data.source


import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.*
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.data.util.Validator
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DependentUser
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthDataSource @Inject constructor(
    private val authApiService: AuthApiService,
    private val profileApiService: ProfileApiService,
    private val favouriteDataSource: FavouriteDataSource,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val cacher: Cacher,
    private val storyPref: StoryPreferences,
    private val eventManager: EventManager
) {

    suspend fun getSavedMobileNumber(): String? = storyPref.loggedInMobileNumber

    suspend fun getSavedUserName(): String? = storyPref.loggedInUsername


    suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>> {
        Validator.isMobileNumberValid(mobileNumber).let {
            if (it is Result.Error)
                return it
        }

        // Check for tester mobile number
        if (mobileNumber == BuildConfig.TESTER_MOBILE_NUMBER) {
            // get user access token
            when (val response = authApiService.refreshToken(RefreshTokenBody(BuildConfig.TESTER_REFRESH_TOKEN))) {
                is NetworkResponse.Success -> {
                    response.body?.let { tokenResponse ->
                        saveUserAccessToken(tokenResponse.accessToken, BuildConfig.TESTER_REFRESH_TOKEN)
                        val userEntity = UserEntity(
                            BuildConfig.TESTER_USER_ID.toLong(),
                            BuildConfig.TESTER_SSO_ID,
                            tokenResponse.accessToken,
                            BuildConfig.TESTER_USERNAME,
                            null,
                            null,
                            null,
                            null,
                            0
                        )
                        getProfile(userEntity)
                        return Result.Error(Error.TestUser)
                    }
                }
                else -> {
                    return Result.Error(Error.Unknown)
                }
            }
        }
        return when (val response = authApiService.getDependentUsers(mobileNumber = mobileNumber)) {
            is NetworkResponse.Success -> {
                val dependentUsers = response.body.entities
                val dependentUsersItems = dependentUsers.map { it.toDomain() }
                return Result.Success(dependentUsersItems)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }
            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    /**
     * Request to send a code to user's mobile number
     *
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun requestOTP(childUserName: String, mobileNumber: String): Result<Unit> {

        //check mobile number
        Validator.isMobileNumberValid(mobileNumber).let {
            if (it is Result.Error)
                return it
        }

        return when (val response =
            authApiService.requestOTP(
                RequestOTPBody(
                    mobileNumber = mobileNumber,
                    childUserName = childUserName
                )
            )) {
            is NetworkResponse.Success -> {
                storyPref.keyId = response.body.keyId
                Result.Success(Unit)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * Confirm OTP code and Login user
     *
     * @param code OTP code that sent to user mobile number
     * @param mobileNumber User's mobile number
     *
     */
    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int = 1,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ): Result<Unit> {

        //check otp
        Validator.isOTPCodeValid(code).let {
            if (it is Result.Error)
                return it
        }

        // get key id from preferences
        val keyId = storyPref.keyId!!
        return when (val response =
            authApiService.confirmOTP(ConfirmOTPBody(code, keyId, mobileNumber, deviceId))) {
            is NetworkResponse.Success -> {
                Logger.d("confirmOTP : isNewUser =  $isNewUser")
                response.body.let {
                    storyPref.loggedInMobileNumber = mobileNumber
                    saveUserAccessToken(it.accessToken, it.refreshToken)
                    val userEntity = it.toDomain().toEntity()
                    return if (!isNewUser) {
                        favouriteDataSource.getFavouritesFromServerAndSaveInDb()
                        getProfile(userEntity)
                    } else {
                        delay(2000)
                        updateProfile(userEntity, name, age, avatar)
                    }
                }
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getProfile(userEntity: UserEntity): Result<Unit> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                eventManager.loginAsDependentUser()
                //override user data with meta data values
                response.body.let { metaData ->
                    userEntity.nickName = metaData.entity?.nickname
                    userEntity.age = metaData.entity?.age ?: 0
                    userEntity.picture = metaData.entity?.avatar
                }
                saveUserInDatabase(userEntity)
                return Result.Success(Unit)
            }
            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    private suspend fun updateProfile(
        userEntity: UserEntity,
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Unit> {
        return when (val response = profileApiService.updateUserMetaData(
            UpdateMetaDataBody(
                age = newAge,
                nickname = newName,
                avatar = newAvatar
            )
        )) {
            is NetworkResponse.Success -> {
                eventManager.signupAsDependentUser()
                Logger.d("updateProfile : nickName =  $newName")
                Logger.d("updateProfile : age =  $newAge")
                Logger.d("updateProfile : avatar =  $newAvatar")
                //override user data with meta data values
                userEntity.nickName = newName
                userEntity.age = newAge
                userEntity.picture = newAvatar
                saveUserInDatabase(userEntity)
                return Result.Success(Unit)
            }
            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }


    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(refreshToken: String): Result<Unit> {

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (storyPref.refreshToken!! == BuildConfig.TESTER_REFRESH_TOKEN){
            afterLogOutWorks()
            return Result.Success(Unit)
        }

        return when (val response =
            authApiService.revokeToken(RevokeTokenBody(refreshToken))) {
            is NetworkResponse.Success -> {
                afterLogOutWorks()
                return Result.Success(Unit)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }
            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        storyPref.clearAll()
        cacher.clearDiskCache()
    }

    /**
     * save user in database after successful login
     */
    private suspend fun saveUserInDatabase(userEntity: UserEntity) {
        //first remove old user data then save new user
        userDAO.removeTable()
        userDAO.saveUser(userEntity)
    }

    /**
     * save user accessToken and refreshToken in preferences
     */
    private fun saveUserAccessToken(accessToken: String, refreshToken: String) {
        storyPref.userToken = accessToken
        storyPref.refreshToken = refreshToken
    }
}