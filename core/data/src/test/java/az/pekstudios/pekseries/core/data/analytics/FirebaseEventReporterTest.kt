package az.pekstudios.pekseries.core.data.analytics

import android.os.Bundle
import az.pekstudios.pekseries.core.domain.analytics.AnalyticsEvent
import az.pekstudios.pekseries.core.domain.analytics.AppScreen
import com.google.common.truth.Truth.assertThat
import com.google.firebase.analytics.FirebaseAnalytics
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The names are what the Firebase console shows. With another name the numbers would start again at zero. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FirebaseEventReporterTest {

    private val sent = mutableListOf<Pair<String, Map<String, String?>>>()
    private val firebase = mockk<FirebaseAnalytics> {
        every { logEvent(any(), any()) } answers {
            val details = secondArg<Bundle?>()
            sent += firstArg<String>() to details?.keySet().orEmpty().associateWith { details?.getString(it) }
        }
    }
    private val reporter = FirebaseEventReporter(firebase)

    @Test
    fun `a screen is reported by its name and nothing else`() {
        AppScreen.entries.forEach { reporter.report(AnalyticsEvent.ScreenOpened(it)) }

        assertThat(sent).containsExactly(
            "screen_view" to mapOf("screen_name" to "sign_in"),
            "screen_view" to mapOf("screen_name" to "home"),
            "screen_view" to mapOf("screen_name" to "search"),
            "screen_view" to mapOf("screen_name" to "watchlist"),
            "screen_view" to mapOf("screen_name" to "profile"),
            "screen_view" to mapOf("screen_name" to "notifications"),
            "screen_view" to mapOf("screen_name" to "show_details"),
        ).inOrder()
    }

    @Test
    fun `the other events carry no details`() {
        reporter.report(AnalyticsEvent.SignedIn)
        reporter.report(AnalyticsEvent.ShowAdded)
        reporter.report(AnalyticsEvent.ShowRemoved)
        reporter.report(AnalyticsEvent.NotificationOpened)

        assertThat(sent).containsExactly(
            "login" to emptyMap<String, String?>(),
            "show_added" to emptyMap<String, String?>(),
            "show_removed" to emptyMap<String, String?>(),
            "notification_opened" to emptyMap<String, String?>(),
        ).inOrder()
    }
}
