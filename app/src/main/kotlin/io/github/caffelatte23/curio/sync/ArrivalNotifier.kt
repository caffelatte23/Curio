package io.github.caffelatte23.curio.sync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import io.github.caffelatte23.curio.MainActivity
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.ui.shorten
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Claudeの案が届いたことを、端末の通知で知らせる。 */
class ArrivalNotifier(private val context: Context, private val preferences: DataStore<Preferences>) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** 知らせるかどうかの、アプリの中での設定。初めは知らせる。 */
    val enabled: Flow<Boolean> = preferences.data.map { it[ENABLED] ?: true }.distinctUntilChanged()

    /** 端末の側で、通知を許しているか。 */
    val permitted: Boolean
        get() = manager.areNotificationsEnabled()

    /** アプリを開いている間は、箱に並ぶので知らせない。 */
    @Volatile
    private var appOpen = false

    /** アプリを開いたら、出ている知らせは役目を終える。 */
    fun onAppOpen() {
        appOpen = true
        manager.cancelAll()
    }

    fun onAppClose() {
        appOpen = false
    }

    suspend fun saveEnabled(value: Boolean) {
        preferences.edit { it[ENABLED] = value }
    }

    suspend fun notify(arrived: List<ItemEntity>) {
        if (appOpen || !enabled.first() || !permitted) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.state_proposed),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val openBox = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_BOX)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val title = arrived.first().title.shorten()
        val text = if (arrived.size == 1) {
            context.getString(R.string.arrived_one, title)
        } else {
            context.getString(R.string.arrived_many, title, arrived.size - 1)
        }
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_box)
            .setColor(context.getColor(R.color.notification))
            .setContentTitle(context.getString(R.string.arrived_title, arrived.size))
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openBox)
            .addAction(Notification.Action.Builder(null, context.getString(R.string.open_box), openBox).build())
            .setAutoCancel(true)
            .build()
        // 前の知らせを読む前に次が届いても、消さずに並べる
        manager.notify(arrived.first().id, ID, notification)
    }

    companion object {
        const val ACTION_OPEN_BOX = "io.github.caffelatte23.curio.OPEN_BOX"
        private const val CHANNEL = "arrivals"
        private const val ID = 1
        private val ENABLED = booleanPreferencesKey("notify_arrivals")
    }
}
