package ir.kidzyland.story.notification

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.TextUtils
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import io.adtrace.sdk.AdTrace
import ir.kidzy.logger.Logger
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.view.utils.extension.createImageUrlFromHash
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

@AndroidEntryPoint
class FirebaseMessagingService(
) : FirebaseMessagingService() {

//    @Inject
//    lateinit var profileRepositoryUseCase: ProfileRepositoryUseCase

    @Inject
    lateinit var notificationManager: NotificationManager

    companion object {
        // Types
        private const val NOTIFICATION_TYPE_LINK = "Link"
        private const val NOTIFICATION_TYPE_ALERT = "Alarm"

        // Keys
        private const val NOTIFICATION_TYPE_KEY = "NotificationType"
        private const val NOTIFICATION_USER_ID_KEY = "UserId"
        private const val NOTIFICATION_TITLE_KEY = "MessageTitle"
        private const val NOTIFICATION_BODY_KEY = "MessageBody"
        private const val NOTIFICATION_IMAGE_KEY = "ImageUrl"
        private const val NOTIFICATION_LINK_KEY = "Link"
        private const val NOTIFICATION_ID_KEY = "NotificationId"
        private const val NOTIFICATION_MESSAGE_ID_KEY = "MessageId"

    }

    override fun onMessageReceived(newMessage: RemoteMessage) {
        Logger.d("New Push Received : ${Gson().toJson(newMessage.data)}")

        val extras = newMessage.data

        if (extras.isNullOrEmpty())
            return
        CoroutineScope(Dispatchers.IO).launch {
            extras.apply {
                var userId: Long = 0
//                if (containsKey(NOTIFICATION_USER_ID_KEY)) {
//                    userId = get(NOTIFICATION_USER_ID_KEY)!!.toLong()
//                    //check it's this user or not
//                    if (!::profileRepositoryUseCase.isInitialized || !profileRepositoryUseCase.isMe(
//                            userId
//                        )
//                    )
//                        return@launch
//                }

                val type: NotificationType
                if (containsKey(NOTIFICATION_TYPE_KEY)) {
                    type = when (get(NOTIFICATION_TYPE_KEY)) {
                        NOTIFICATION_TYPE_LINK -> NotificationType.LINK
                        else -> NotificationType.ALERT
                    }
                } else {
                    return@launch
                }

                val notificationId = if (containsKey(NOTIFICATION_ID_KEY)) {
                    get(NOTIFICATION_ID_KEY)!!.toLong()
                } else {
                    // generate random notification id
                    (10000..99999).random().toLong()
                }

                val title: String
                if (containsKey(NOTIFICATION_TITLE_KEY)) {
                    title = get(NOTIFICATION_TITLE_KEY)!!
                } else {
                    return@launch
                }

                val body: String
                if (containsKey(NOTIFICATION_BODY_KEY)) {
                    body = get(NOTIFICATION_BODY_KEY)!!
                } else {
                    return@launch
                }

                val link = get(NOTIFICATION_LINK_KEY)
                if (type == NotificationType.LINK && TextUtils.isEmpty(link))
                    return@launch

                val imageHash = get(NOTIFICATION_IMAGE_KEY)
                // get image bitmap
                val image = getBitmapFromUrl(createImageUrlFromHash(imageHash))

                var messageId: Long = -1L
                if (containsKey(NOTIFICATION_MESSAGE_ID_KEY))
                    messageId = get(NOTIFICATION_MESSAGE_ID_KEY)!!.toLong()

                val notificationModel = NotificationModel(
                    type, notificationId, userId, title, body, link, image, messageId
                )
                notificationManager.showNotification(notificationModel)

            }
        }

    }

    private fun getBitmapFromUrl(imageUrl: String): Bitmap? {
        return try {
            val connection = URL(imageUrl).openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: Exception) {
            null
        }
    }


    /**
     * There are two scenarios when onNewToken is called:
     * 1) When a new token is generated on initial app startup
     * 2) Whenever an existing token is changed
     * Under #2, there are three scenarios when the existing token is changed:
     * A) App is restored to a new device
     * B) User uninstalls/reinstalls the app
     * C) User clears app data
     */

    override fun onNewToken(newToken: String) {
        Logger.d("New Firebase token : $newToken")
        AdTrace.setPushToken(newToken, this)
    }

}