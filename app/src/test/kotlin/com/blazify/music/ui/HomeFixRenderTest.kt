package com.blazify.music.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blazify.music.ui.component.AppNavigationBar
import com.blazify.music.ui.component.BlazeHomeHeader
import com.blazify.music.ui.component.ChipsRow
import com.blazify.music.ui.screens.MoodAndGenresButton
import com.blazify.music.ui.screens.Screens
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
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class HomeFixRenderTest {

    @Composable
    private fun HomeMock(widthDp: Int, fontScale: Float) {
        CompositionLocalProvider(LocalDensity provides Density(3f, fontScale)) {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF8B5CF6), background = Color.Black)) {
                Box(
                    Modifier
                        .width(widthDp.dp)
                        .height(760.dp)
                        .background(Color.Black),
                ) {
                    Column(Modifier.fillMaxSize().padding(bottom = 84.dp)) {
                        BlazeHomeHeader(
                            onForYouClick = {},
                            onSpeedDialClick = {},
                            onFavoritesClick = {},
                            onOfflineClick = {},
                            speedDialCount = 12,
                        )
                        Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.CenterStart) {
                            ChipsRow(
                                chips = listOf("Senang", "Bersantai", "Olahraga", "Perjalanan", "Fokus")
                                    .map { it to it },
                                currentValue = "Senang",
                                onValueUpdate = {},
                            )
                        }
                        Text(
                            "Mood dan Genre",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        listOf("Bepergian" to "Olah Raga", "Fokus" to "Pesta", "Gaming" to "Romantis")
                            .forEach { (a, b) ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                ) {
                                    MoodAndGenresButton(a, {}, Modifier.weight(1f))
                                    MoodAndGenresButton(b, {}, Modifier.weight(1f))
                                }
                            }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Konten terakhir tidak tertutup dock",
                            color = Color(0xFFC4B5FD),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    AppNavigationBar(
                        navigationItems = Screens.MainScreens,
                        currentRoute = "home",
                        onItemClick = { _, _ -> },
                        pureBlack = true,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }

    private fun render(name: String, widthDp: Int, fontScale: Float) {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        activity.setContent {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.TopCenter) {
                HomeMock(widthDp, fontScale)
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val w = widthDp * 3
        val h = 760 * 3
        val decor = activity.window.decorView
        decor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
        shadowOf(Looper.getMainLooper()).idle()
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))
        val out = File("/tmp/$name.png")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("WROTE ${out.absolutePath} ${out.length()} bytes")
        controller.close()
    }

    @Test fun render412() = render("home_fix_412", 412, 1f)
    @Test fun render360() = render("home_fix_360", 360, 1f)
    @Test fun render412LargeFont() = render("home_fix_412_bigfont", 412, 1.3f)
}
