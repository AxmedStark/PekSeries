package az.pekstudios.pekseries.core.testing.analytics

import az.pekstudios.pekseries.core.domain.analytics.Analytics
import az.pekstudios.pekseries.core.domain.analytics.AnalyticsEvent

class FakeAnalytics : Analytics {

    val events = mutableListOf<AnalyticsEvent>()

    override fun report(event: AnalyticsEvent) {
        events += event
    }
}
