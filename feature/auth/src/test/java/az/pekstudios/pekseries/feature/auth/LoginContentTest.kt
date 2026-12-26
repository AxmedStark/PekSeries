package az.pekstudios.pekseries.feature.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import az.pekstudios.platform.common.DataError
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LoginContentTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `a failed sign-in says why and can be tried again`() {
        var clicks = 0
        compose.setContent {
            LoginContent(
                uiState = LoginUiState(error = DataError.Auth.InvalidCredentials),
                onSignInClick = { clicks++ },
                onPrivacyPolicy = {},
            )
        }

        compose.onNodeWithText("Google could not confirm this account. Please try again.").assertIsDisplayed()
        compose.onNodeWithText("Sign in with Google").performClick()

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun `the privacy policy can be opened before signing in`() {
        var clicks = 0
        compose.setContent {
            LoginContent(LoginUiState(), onSignInClick = {}, onPrivacyPolicy = { clicks++ })
        }

        compose.onNodeWithText("Privacy policy").performClick()

        assertThat(clicks).isEqualTo(1)
    }
}
