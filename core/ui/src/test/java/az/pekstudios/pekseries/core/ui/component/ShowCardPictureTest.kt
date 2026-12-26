package az.pekstudios.pekseries.core.ui.component

import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import coil.Coil
import coil.ImageLoader
import coil.decode.DataSource
import coil.intercept.Interceptor
import coil.request.SuccessResult
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Draws the preview of the show card and compares it with the picture saved in `src/test/pictures`. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xhdpi")
class ShowCardPictureTest {

    @Before
    fun `load a blue square instead of posters from the internet`() {
        val blueSquare = Interceptor { chain ->
            SuccessResult(ColorDrawable(0xFF3F51B5.toInt()), chain.request, DataSource.MEMORY)
        }
        Coil.setImageLoader(
            ImageLoader.Builder(ApplicationProvider.getApplicationContext())
                .components { add(blueSquare) }
                .build(),
        )
    }

    @After
    fun `forget the blue square`() = Coil.reset()

    @Test
    fun `show card`() = captureRoboImage("src/test/pictures/show-card.png") { ShowCardPreview() }
}
