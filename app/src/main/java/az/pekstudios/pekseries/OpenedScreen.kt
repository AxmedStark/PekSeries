package az.pekstudios.pekseries

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import az.pekstudios.pekseries.core.domain.analytics.AppScreen

/**
 * Says once that [screen] is open. Waits until it is in front, because during a back
 * gesture the screen below is already drawn, and the user can still let go.
 */
@Composable
internal fun OpenedScreen(screen: AppScreen, onScreenOpened: (AppScreen) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(screen, lifecycle) {
        lifecycle.withResumed { onScreenOpened(screen) }
    }
}
