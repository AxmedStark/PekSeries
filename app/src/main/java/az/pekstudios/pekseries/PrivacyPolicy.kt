package az.pekstudios.pekseries

import androidx.compose.ui.platform.UriHandler
import timber.log.Timber

/** The page is in the PekStudios repository. Google Play asks for this link inside the app too. */
private const val PRIVACY_POLICY_URL = "https://axmedstark.github.io/PekStudios/pekseries/privacy/"

internal fun UriHandler.openPrivacyPolicy() {
    try {
        openUri(PRIVACY_POLICY_URL)
    } catch (e: IllegalArgumentException) {
        Timber.w(e, "This phone has no app that opens web pages")
    }
}
