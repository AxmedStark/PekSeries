package az.pekstudios.pekseries.core.work

import android.content.Intent
import az.pekstudios.pekseries.core.model.ShowId
import az.pekstudios.pekseries.core.model.TvMazeId

/**
 * Deep-link contract shared between the notification builder and the app's
 * navigation graph.
 *
 * :core:work cannot reference MainActivity without inverting the module
 * dependency, so the notification fires an implicit VIEW intent at this URI and
 * the app module declares the matching intent-filter.
 */
object PekDeepLink {
    const val SCHEME = "pekseries"
    const val HOST_SHOW = "show"

    internal const val EXTRA_FROM_NOTIFICATION = "fromNotification"

    /** pekseries://show/{showId} */
    fun showUri(showId: TvMazeId): String = "$SCHEME://$HOST_SHOW/${showId.value}"

    /** Reads the id in a push or a link. It is always a TVMaze one, although the Cloud Function does not mark it. */
    fun showId(text: String): TvMazeId = ShowId.fromKey(text) as? TvMazeId ?: TvMazeId(text)

    /** Whether a tap on a notification opened the app. Any other app can send the same link. */
    fun isNotificationTap(intent: Intent): Boolean {
        // From the recent apps, Android starts the app with its last intent again.
        val isRepeated = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        return !isRepeated && intent.getBooleanExtra(EXTRA_FROM_NOTIFICATION, false)
    }
}

object PekNotificationChannels {
    const val NEW_EPISODES_ID = "pekseries_new_episodes"
}
