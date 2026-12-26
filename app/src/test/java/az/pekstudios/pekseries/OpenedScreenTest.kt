package az.pekstudios.pekseries

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import az.pekstudios.pekseries.core.domain.analytics.AppScreen
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class OpenedScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this)
    }
    private val opened = mutableListOf<AppScreen>()
    private var screen by mutableStateOf(AppScreen.Home)

    @Before
    fun setUp() {
        owner.lifecycle.currentState = Lifecycle.State.STARTED
        compose.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                OpenedScreen(screen, onScreenOpened = { opened += it })
            }
        }
    }

    /** During a back gesture the screen below is already drawn, but the user can still let go. */
    @Test
    fun `a screen counts as opened once it is in front`() {
        compose.waitForIdle()
        assertThat(opened).isEmpty()

        moveTo(Lifecycle.State.RESUMED)

        assertThat(opened).containsExactly(AppScreen.Home)
    }

    @Test
    fun `coming back to the app does not open the screen again`() {
        moveTo(Lifecycle.State.RESUMED)

        moveTo(Lifecycle.State.CREATED)
        moveTo(Lifecycle.State.RESUMED)

        assertThat(opened).containsExactly(AppScreen.Home)
    }

    @Test
    fun `another tab is another screen`() {
        moveTo(Lifecycle.State.RESUMED)

        compose.runOnIdle { screen = AppScreen.Search }
        compose.waitForIdle()

        assertThat(opened).containsExactly(AppScreen.Home, AppScreen.Search).inOrder()
    }

    private fun moveTo(state: Lifecycle.State) {
        compose.runOnIdle { owner.lifecycle.currentState = state }
        compose.waitForIdle()
    }
}
