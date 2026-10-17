package ir.kidzyland.story.feature.login.device

import com.google.firebase.installations.FirebaseInstallations
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class FirebaseInstallationIdProvider @Inject constructor() {
    suspend fun getInstallationId(): String? =
        suspendCancellableCoroutine { continuation ->
            FirebaseInstallations.getInstance().id.addOnCompleteListener { task ->
                if (continuation.isActive) {
                    continuation.resume(if (task.isSuccessful) task.result else null)
                }
            }
        }
}
