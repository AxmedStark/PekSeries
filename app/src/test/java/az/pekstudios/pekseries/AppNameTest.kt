package az.pekstudios.pekseries

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AppNameTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** The testers get both builds, and the icon is the same. */
    @Test
    fun `only the dev build says DEV under its icon`() {
        val name = context.applicationInfo.loadLabel(context.packageManager).toString()

        assertThat(name).isEqualTo(if (BuildConfig.FLAVOR == "dev") "PekSeries DEV" else "PekSeries")
    }
}
