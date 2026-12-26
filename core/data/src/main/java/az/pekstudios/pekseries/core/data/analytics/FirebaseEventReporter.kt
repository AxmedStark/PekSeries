package az.pekstudios.pekseries.core.data.analytics

import androidx.core.os.bundleOf
import az.pekstudios.pekseries.core.domain.analytics.Analytics
import az.pekstudios.pekseries.core.domain.analytics.AnalyticsEvent
import az.pekstudios.pekseries.core.domain.analytics.AppScreen
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject

class FirebaseEventReporter @Inject constructor(private val firebase: FirebaseAnalytics) : Analytics {

    override fun report(event: AnalyticsEvent) = when (event) {
        is AnalyticsEvent.ScreenOpened -> firebase.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            bundleOf(FirebaseAnalytics.Param.SCREEN_NAME to event.screen.reportedName),
        )

        AnalyticsEvent.SignedIn -> firebase.logEvent(FirebaseAnalytics.Event.LOGIN, null)

        AnalyticsEvent.ShowAdded -> firebase.logEvent("show_added", null)

        AnalyticsEvent.ShowRemoved -> firebase.logEvent("show_removed", null)

        AnalyticsEvent.NotificationOpened -> firebase.logEvent("notification_opened", null)
    }

    private val AppScreen.reportedName: String
        get() = when (this) {
            AppScreen.SignIn -> "sign_in"
            AppScreen.Home -> "home"
            AppScreen.Search -> "search"
            AppScreen.Watchlist -> "watchlist"
            AppScreen.Profile -> "profile"
            AppScreen.Notifications -> "notifications"
            AppScreen.ShowDetails -> "show_details"
        }
}
