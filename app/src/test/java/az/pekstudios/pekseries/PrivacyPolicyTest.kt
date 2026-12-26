package az.pekstudios.pekseries

import androidx.compose.ui.platform.UriHandler
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PrivacyPolicyTest {

    private val opened = mutableListOf<String>()

    @Test
    fun `the link opens the page of PekSeries`() {
        val browser = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
            }
        }

        browser.openPrivacyPolicy()

        assertThat(opened).containsExactly("https://axmedstark.github.io/PekStudios/pekseries/privacy/")
    }

    @Test
    fun `a phone without a browser does not crash`() {
        val noBrowser = object : UriHandler {
            override fun openUri(uri: String) {
                opened += uri
                throw IllegalArgumentException("Can't open $uri.")
            }
        }

        noBrowser.openPrivacyPolicy()

        assertThat(opened).hasSize(1)
    }
}
