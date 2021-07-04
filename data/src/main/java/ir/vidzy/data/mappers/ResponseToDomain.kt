package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ConfirmOTPResponse
import ir.vidzy.domain.model.User

/**
 * Profile
 */

internal fun ConfirmOTPResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        avatar = null,
        age = 0
    )
}