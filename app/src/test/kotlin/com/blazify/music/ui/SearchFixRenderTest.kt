package com.blazify.music.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blazify.innertube.YouTube
import com.blazify.innertube.models.AlbumItem
import com.blazify.innertube.models.ArtistItem
import com.blazify.innertube.models.SongItem
import com.blazify.innertube.models.response.SearchResponse
import com.blazify.music.ui.component.ChipsRow
import com.blazify.music.ui.component.ListItem
import com.blazify.music.ui.component.NavigationTitle
import com.blazify.music.ui.component.shimmer.ListItemPlaceHolder
import com.blazify.music.ui.component.shimmer.ShimmerHost
import com.blazify.music.ui.screens.search.SearchStatePlaceholder
import java.io.File
import java.io.FileOutputStream
import kotlinx.serialization.json.Json
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Preview perbaikan pencarian: komponen asli (ChipsRow, NavigationTitle,
 * ListItem, SearchStatePlaceholder, shimmer) dengan hasil nyata terparse dari
 * respons server untuk "hindia" (fixture), plus state loading/kosong/gagal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class SearchFixRenderTest {

    private fun hindiaPage() = YouTube.parseSearchSummary(
        Json { ignoreUnknownKeys = true; explicitNulls = false }.decodeFromString<SearchResponse>(
            javaClass.getResourceAsStream("/search/hindia.json")!!.readBytes().decodeToString(),
        ),
    )

    @Composable
    private fun Panel(state: String) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = Color(0xFF8B5CF6),
                background = Color(0xFF0A0A0C),
                surface = Color(0xFF17171C),
                onBackground = Color.White,
                onSurface = Color.White,
            ),
        ) {
          CompositionLocalProvider(LocalContentColor provides Color.White) {
            Column(Modifier.fillMaxSize().background(Color(0xFF0A0A0C))) {
                Text(
                    when (state) {
                        "results" -> "Hasil pencarian nyata: hindia"
                        "loading" -> "Sedang mencari"
                        "empty" -> "Tidak ada hasil"
                        else -> "Gagal + Coba lagi"
                    },
                    color = Color(0xFFC4B5FD), fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
                OutlinedTextField(
                    value = "hindia", onValueChange = {}, singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF17171C),
                        unfocusedContainerColor = Color(0xFF17171C),
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                )
                ChipsRow(
                    chips = listOf(null to "Semua", "song" to "Lagu", "video" to "Video", "album" to "Album"),
                    currentValue = null, onValueUpdate = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                // Render harness: manual decor draw never composes LazyColumn items, so the
                // preview uses a scrolling Column with the same components and content.
                Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
                    when (state) {
                        "results" -> {
                            hindiaPage().summaries.take(3).forEach { summary ->
                                NavigationTitle(summary.title)
                                summary.items.take(4).forEach { item ->
                                    ListItem(
                                        title = item.title,
                                        subtitle = when (item) {
                                            is SongItem -> item.artists.joinToString(", ") { it.name }
                                            is AlbumItem -> item.artists?.joinToString(", ") { it.name }
                                            is ArtistItem -> "Artis"
                                            else -> null
                                        },
                                        thumbnailContent = {
                                            Box(
                                                Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(Color(0xFF7C3AED), Color(0xFF3B1470)),
                                                        ),
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    item.title.take(1), color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        "loading" -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFF8B5CF6),
                                    modifier = Modifier.padding(vertical = 20.dp),
                                )
                                ShimmerHost(modifier = Modifier.fillMaxWidth()) {
                                    repeat(8) { ListItemPlaceHolder() }
                                }
                            }
                        }
                        "empty" -> {
                            SearchStatePlaceholder(text = "Tidak ada hasil yang ditemukan")
                        }
                        else -> {
                            SearchStatePlaceholder(text = "Tidak ada koneksi jaringan", onRetry = {})
                        }
                    }
                    Spacer(Modifier.height(120.dp))
                }
            }
          }
        }
    }

    private fun render(state: String) {
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        activity.setContent { Panel(state) }
        shadowOf(Looper.getMainLooper()).idle()
        val w = 412 * 3; val h = 840 * 3
        val decor = activity.window.decorView
        decor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
        // Lazy items compose on a frame; drive the choreographer until they land.
        repeat(3) {
            shadowOf(Looper.getMainLooper()).idle()
            decor.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY),
            )
            decor.layout(0, 0, w, h)
        }
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))
        val out = File("/tmp/search_fix_$state.png")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("WROTE ${out.absolutePath} ${out.length()}")
        controller.close()
    }

    @Test fun results() = render("results")
    @Test fun loading() = render("loading")
    @Test fun empty() = render("empty")
    @Test fun failed() = render("failed")
}
