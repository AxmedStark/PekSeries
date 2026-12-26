package az.pekstudios.pekseries.core.domain.analytics

/** Counts what people do in the app. An event never says who it was or which show it was about. */
interface Analytics {
    fun report(event: AnalyticsEvent)
}

sealed interface AnalyticsEvent {
    data class ScreenOpened(val screen: AppScreen) : AnalyticsEvent

    data object SignedIn : AnalyticsEvent

    data object ShowAdded : AnalyticsEvent

    data object ShowRemoved : AnalyticsEvent

    data object NotificationOpened : AnalyticsEvent
}

enum class AppScreen { SignIn, Home, Search, Watchlist, Profile, Notifications, ShowDetails }
