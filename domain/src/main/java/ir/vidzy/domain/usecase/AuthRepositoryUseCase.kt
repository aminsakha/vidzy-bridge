package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepositoryUseCase @Inject constructor(private val iAuthRepository: IAuthRepository) {

    suspend fun getSavesMobileNumber() = iAuthRepository.getSavesMobileNumber()

    suspend fun getSavesUserName() = iAuthRepository.getSavesUserName()

    suspend fun revokeToken() = iAuthRepository.revokeToken()


    /**
     * New Login flow
     */
    suspend fun requestOtpForParent(parentPhoneNumber: String) =
        iAuthRepository.requestOtpForParent(parentPhoneNumber)

    suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String) =
        iAuthRepository.confirmParentOtpCode(otpCode, phoneNumber)

    suspend fun getAuthorizedChildren(isLoginProcess: Boolean) =
        iAuthRepository.getAuthorizedChildren(isLoginProcess)

    suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> =
        iAuthRepository.loginAuthorizedChild(childSSOId, deviceId)

    suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<String> =
        iAuthRepository.switchAuthorizedChild(childSSOId, deviceId)
}