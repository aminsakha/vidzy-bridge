package ir.kidzygame.data.api.middleware

import ir.kidzyland.data.util.TokenRefresher
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject


class TokenAuthenticator @Inject constructor(private val tokenRefresher: TokenRefresher) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        return tokenRefresher.refreshToken()?.let {
            response.request().newBuilder()
                .header("Authorization", "Bearer $it")
                .build()
        } ?: kotlin.run {
            response.request().newBuilder().build()
        }
    }
}