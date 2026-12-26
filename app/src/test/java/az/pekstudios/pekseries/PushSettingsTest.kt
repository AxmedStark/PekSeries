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

/** Firebase reads the setting from the manifest by its name, so a typing error would go unnoticed. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PushSettingsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val settings = context.packageManager
        .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA).metaData

    /** Without it Firebase calls onNewToken, which this app no longer has. */
    @Test
    fun `the phone registers with its installation id`() {
        assertThat(settings.getBoolean("firebase_messaging_installation_id_enabled", false)).isTrue()
    }
}
