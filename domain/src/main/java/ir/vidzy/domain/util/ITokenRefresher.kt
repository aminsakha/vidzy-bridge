package ir.vidzy.domain.util

interface ITokenRefresher {
    fun refreshToken(): String?
}
