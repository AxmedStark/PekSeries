package az.pekstudios.pekseries

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Firebase reads these settings from the manifest by their names, so a typing error would go unnoticed. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AnalyticsSettingsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = context.packageManager
        .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA).metaData

    /** It has the same id as the real app, so its numbers would be mixed with the real ones. */
    @Test
    fun `a test build sends nothing`() {
        assertThat(settings.getBoolean("firebase_analytics_collection_enabled", true)).isFalse()
    }

    /** Firebase would report the one activity of the app, which says nothing about the screen. */
    @Test
    fun `only the app itself reports screens`() {
        assertThat(settings.getBoolean("google_analytics_automatic_screen_reporting_enabled", true)).isFalse()
    }

    /** The app has no ads, but the library asks for it. */
    @Test
    fun `the advertising id is not read`() {
        val permissions = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty().toList()

        assertThat(permissions.filter { "AD_ID" in it || "ADSERVICES" in it }).isEmpty()
        assertThat(settings.getBoolean("google_analytics_adid_collection_enabled", true)).isFalse()
    }
}
