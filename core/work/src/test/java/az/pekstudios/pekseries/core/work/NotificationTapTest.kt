package az.pekstudios.pekseries.core.work

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import az.pekstudios.pekseries.core.testing.repository.FakeAuthRepository
import com.google.common.truth.Truth.assertThat
import com.google.firebase.messaging.RemoteMessage
import io.mockk.mockk
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NotificationTapTest {

    @Test
    fun `a tap on a notification opens its show and is known as a tap`() {
        val intent = tapOnNotificationOf(showId = "42")

        assertThat(intent.data).isEqualTo("pekseries://show/42".toUri())
        assertThat(PekDeepLink.isNotificationTap(intent)).isTrue()
    }

    @Test
    fun `a link from another app and a normal start are not taps`() {
        val link = Intent(Intent.ACTION_VIEW, "pekseries://show/42".toUri())

        assertThat(PekDeepLink.isNotificationTap(link)).isFalse()
        assertThat(PekDeepLink.isNotificationTap(Intent(Intent.ACTION_MAIN))).isFalse()
    }

    /** Android starts the app with the last intent again, which can be days old. */
    @Test
    fun `opening the app from the recent apps is not a second tap`() {
        val again = tapOnNotificationOf(showId = "42").addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)

        assertThat(PekDeepLink.isNotificationTap(again)).isFalse()
    }

    private fun tapOnNotificationOf(showId: String): Intent {
        val service = Robolectric.buildService(PekFirebaseMessagingService::class.java).get()
        service.notificationHistory =
            NotificationHistory(FakeAuthRepository().apply { signInAs("me") }, mockk(relaxed = true))

        service.onMessageReceived(RemoteMessage.Builder("to").addData("showId", showId).build())

        return shadowOf(shownNotification().contentIntent).savedIntent
    }

    private fun shownNotification(): Notification {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return shadowOf(context.getSystemService(NotificationManager::class.java)).allNotifications.single()
    }
}
