package com.blazify.music.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blazify.music.R
import com.blazify.music.constants.MiniPlayerBottomSpacing
import com.blazify.music.constants.MiniPlayerHeight
import com.blazify.music.constants.NavigationBarHeight
import com.blazify.music.ui.component.AppNavigationBar
import com.blazify.music.ui.screens.Screens
import com.blazify.music.ui.screens.library.BentoPlaylistCard
import java.io.File
import java.io.FileOutputStream
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Bukti render v1.2.2: kartu Pustaka asli (BentoPlaylistCard) + dock asli
 * (AppNavigationBar) dengan inset navigasi sistem gesture vs 3-button.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class NavLocalRenderTest {

    private val charcoal = listOf(Color(0xFF262136), Color(0xFF1C1928))
    private val deepPurple = listOf(Color(0xFF312047), Color(0xFF1E1038))
    private val liked = listOf(Color(0xFFC2187A), Color(0xFF7C3AED))

    @Composable
    private fun Panel(widthDp: Int, fontScale: Float, systemNav: Dp, label: String) {
        CompositionLocalProvider(LocalDensity provides Density(3f, fontScale)) {
            MaterialTheme(
                colorScheme = darkColorScheme(primary = Color(0xFF8B5CF6), background = Color.Black),
            ) {
                Box(
                    Modifier
                        .width(widthDp.dp)
                        .height(840.dp)
                        .background(Color.Black),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(
                                bottom = systemNav + NavigationBarHeight +
                                    MiniPlayerBottomSpacing + MiniPlayerHeight + 8.dp,
                            ),
                    ) {
                        Text(
                            label,
                            color = Color(0xFFC4B5FD),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                        Text(
                            "Pustaka",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        )
                        Row(
                            Modifier.fillMaxWidth().height(168.dp)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BentoPlaylistCard(
                                title = "Disukai", subtitle = "0 lagu",
                                thumbnails = emptyList(), gradient = liked,
                                iconRes = R.drawable.favorite, titleSize = 22,
                                iconSize = 38.dp, bordered = false, onClick = {},
                                modifier = Modifier.weight(1.55f).fillMaxHeight(),
                            )
                            BentoPlaylistCard(
                                title = "Top 50 Anda", subtitle = "",
                                thumbnails = emptyList(), gradient = charcoal,
                                iconRes = R.drawable.trending_up, titleSize = 17,
                                iconSize = 30.dp, bordered = true, onClick = {},
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth().height(184.dp)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BentoPlaylistCard(
                                title = "Tersimpan di Cache", subtitle = "",
                                thumbnails = emptyList(), gradient = charcoal,
                                iconRes = R.drawable.cached, bordered = true, onClick = {},
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            BentoPlaylistCard(
                                title = "Diunduh", subtitle = "",
                                thumbnails = emptyList(), gradient = deepPurple,
                                iconRes = R.drawable.download, bordered = true, onClick = {},
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth().height(184.dp)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BentoPlaylistCard(
                                title = "Musik di perangkat ini",
                                subtitle = "Cari musik yang tersimpan di ponsel ini",
                                thumbnails = emptyList(), gradient = deepPurple,
                                iconRes = R.drawable.library_music,
                                bordered = true, onClick = {},
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            BentoPlaylistCard(
                                title = "Diunggah", subtitle = "",
                                thumbnails = emptyList(), gradient = charcoal,
                                iconRes = R.drawable.upload, bordered = true, onClick = {},
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Konten terakhir tidak tertutup mini player/dock",
                            color = Color(0xFFC4B5FD),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                    // Mini player kapsul (penanda posisi relatif terhadap dock).
                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                start = 16.dp, end = 16.dp,
                                bottom = systemNav + NavigationBarHeight + MiniPlayerBottomSpacing,
                            )
                            .fillMaxWidth()
                            .height(MiniPlayerHeight)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color(0xFF17171C))
                            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF6B6B2A)))
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("Teh Hijau", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Tulus", color = Color(0xFFA79FC0), fontSize = 12.sp)
                        }
                    }
                    AppNavigationBar(
                        navigationItems = Screens.MainScreens,
                        currentRoute = "library",
                        onItemClick = { _, _ -> },
                        pureBlack = true,
                        systemNavBottomOverride = systemNav,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .height(systemNav + NavigationBarHeight),
                    )
                    // Indikator navigasi sistem di dalam area inset-nya.
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(systemNav),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (systemNav > 24.dp) {
                            Row(horizontalArrangement = Arrangement.spacedBy(72.dp)) {
                                Text("◁", color = Color.White, fontSize = 16.sp)
                                Text("○", color = Color.White, fontSize = 16.sp)
                                Text("□", color = Color.White, fontSize = 16.sp)
                            }
                        } else {
                            Box(
                                Modifier.width(120.dp).height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White.copy(alpha = 0.85f)),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun render(name: String, widthDp: Int, fontScale: Float, systemNav: Dp, label: String) {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        activity.setContent {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.TopCenter) {
                Panel(widthDp, fontScale, systemNav, label)
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val w = widthDp * 3
        val h = 840 * 3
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

    @Test fun render412Gesture() = render("navlocal_412_gesture", 412, 1f, 16.dp, "412dp · gesture (inset 16dp)")
    @Test fun render360Gesture() = render("navlocal_360_gesture", 360, 1f, 16.dp, "360dp · gesture (inset 16dp)")
    @Test fun render412LargeFont() = render("navlocal_412_bigfont", 412, 1.3f, 16.dp, "412dp · font 1,3x · gesture")
    @Test fun render412ThreeButton() = render("navlocal_412_3button", 412, 1f, 48.dp, "412dp · 3-button (inset 48dp)")
}
