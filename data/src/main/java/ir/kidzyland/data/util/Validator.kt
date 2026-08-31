package ir.kidzyland.data.util

import android.text.TextUtils
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result

object Validator {

    private const val MOBILE_NUMBER_LENGTH = 11
    private const val OTP_CODE_LENGTH = 6

    fun isMobileNumberValid(mobileNumber: String): Result<Unit> =
        when {
            TextUtils.isEmpty(mobileNumber) -> {
                Result.Error(Error.Empty)
            }
            !mobileNumber.startsWith("09") -> {
                Result.Error(Error.WrongFormat)
            }
            mobileNumber.length < MOBILE_NUMBER_LENGTH -> {
                Result.Error(Error.NotEnough)
            }
            !onlyContainNumber(mobileNumber) -> {
                Result.Error(Error.NumberOnly)
            }
            else -> {
                Result.Success(Unit)
            }
        }

    fun onlyContainNumber(mobileNumber: String): Boolean {
        return mobileNumber.contains(Regex("^[\\u06F0-\\u06F90-9]*\$"))
    }

    fun isOTPCodeValid(otpCode: String): Result<Unit> =
        when {
            TextUtils.isEmpty(otpCode) -> {
                Result.Error(Error.Empty)
            }
            otpCode.length < OTP_CODE_LENGTH -> {
                Result.Error(Error.NotEnough)
            }
            else -> {
                Result.Success(Unit)
            }
        }
}
