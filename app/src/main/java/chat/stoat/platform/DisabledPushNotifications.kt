package chat.stoat.platform

import android.content.Context
import androidx.core.app.NotificationManagerCompat

class DisabledPushNotifications(
    private val context: Context
) : PushNotifications {

    override fun areNotificationsEnabled(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    override fun isPushServiceAvailable(): Boolean = false

    override suspend fun fetchToken(): String? = null
}
