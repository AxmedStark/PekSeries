package az.pekstudios.pekseries

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import az.pekstudios.platform.ui.R as PlatformR

/** The shared parts ask for a text by its name in `:platform:ui`. The user has to see the words of this app. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SharedTextsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `a missing show is called a show`() {
        assertThat(context.getString(PlatformR.string.error_not_found)).isEqualTo("We couldn't find that show.")
    }

    @Test
    fun `the notification card talks about new episodes`() {
        assertThat(context.getString(PlatformR.string.notifications_off_about)).contains("new episodes")
        assertThat(context.getString(PlatformR.string.battery_restricted_about)).startsWith("New episodes")
    }
}
