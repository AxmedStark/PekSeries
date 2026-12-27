package az.pekstudios.pekseries

import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** The test tools show everything the app sends and receives, so only the build for development has them. */
class TestToolsTest {

    @Test
    fun `only devDebug has the test tools`() {
        val isDevDebug = BuildConfig.FLAVOR == "dev" && BuildConfig.BUILD_TYPE == "debug"

        for (tool in TOOLS) {
            assertWithMessage(tool).that(isIncluded(tool)).isEqualTo(isDevDebug)
        }
    }

    private fun isIncluded(className: String) = runCatching {
        Class.forName(className, false, javaClass.classLoader)
    }.isSuccess

    private companion object {
        val TOOLS = listOf(
            "com.chuckerteam.chucker.api.ChuckerInterceptor",
            "okhttp3.logging.HttpLoggingInterceptor",
        )
    }
}
