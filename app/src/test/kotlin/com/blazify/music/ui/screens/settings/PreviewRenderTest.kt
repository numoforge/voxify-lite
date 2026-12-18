package com.blazify.music.ui.screens.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.blazify.music.ui.theme.BlazeThemeColor
import java.io.File
import java.io.FileOutputStream
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class PreviewRenderTest {

    private fun render(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        activity.setContent {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                content()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val decor = activity.window.decorView
        decor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(1233, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(2673, android.view.View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1233, 2673)
        shadowOf(Looper.getMainLooper()).idle()
        val bitmap = Bitmap.createBitmap(1233, 2673, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))
        val out = File("/tmp/$name.png")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("WROTE ${out.absolutePath} ${out.length()} bytes")
        controller.close()
    }

    @Test
    fun renderSettingsPreview() {
        render("preview_settings") {
            ThemePhoneMock(height = 425.dp) {
                ThemePhonePreview(darkMode = DarkMode.ON, pureBlack = true, themeColor = BlazeThemeColor)
            }
        }
    }

    @Test
    fun renderOnboardingPreview() {
        // Onboarding phones are unscaled now (no baseWidth/graphicsLayer).
        render("preview_onboarding") {
            ThemePhoneMock(height = 560.dp) {
                ThemePhonePreview(darkMode = DarkMode.ON, pureBlack = true, themeColor = BlazeThemeColor)
            }
        }
    }

    @Test
    fun renderSmallPreview() {
        // Smallest Look & Feel frame: the dock must still sit below the mini capsule.
        render("preview_small") {
            ThemePhoneMock(height = 300.dp) {
                ThemePhonePreview(darkMode = DarkMode.ON, pureBlack = true, themeColor = BlazeThemeColor)
            }
        }
    }
}
