/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 *
 * First-run onboarding: four pages that show what Blazify does, each with a pair
 * of phone frames illustrating the feature. Shown once, then never again.
 */

package com.blazify.music.ui.screens

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.blazify.music.R
import androidx.compose.ui.graphics.lerp
import com.blazify.music.ui.screens.settings.DarkMode
import com.blazify.music.ui.screens.settings.LyricsPosition
import com.blazify.music.ui.screens.settings.LyricsSampleInterior
import com.blazify.music.ui.screens.settings.ThemePhoneFrame
import com.blazify.music.ui.screens.settings.ThemePhoneMock
import com.blazify.music.ui.screens.settings.MockPhoneWidth
import com.blazify.music.ui.screens.settings.MockPhoneHeight
import com.blazify.music.ui.screens.settings.ThemePhonePreview
import com.blazify.music.ui.theme.BlazifyTheme
import com.blazify.music.ui.theme.BlazeGradientEnd
import com.blazify.music.ui.theme.BlazeThemeColor
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import kotlinx.coroutines.launch

/** Which mock the phone frames show — one per page, matching what the copy claims. */
private enum class OnboardScreen { HOME, LYRICS, THEME }

private data class OnboardPage(
    val titleRes: Int,
    val bodyRes: Int,
    val iconRes: Int,
    /** Front frame — the screen this page is actually about. */
    val front: OnboardScreen,
    /** Back frame — a second, different screen so the pair doesn't read as a duplicate. */
    val back: OnboardScreen,
)

/**
 * @param onFinish called when the user completes or skips onboarding.
 */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardPage(R.string.onboard_1_title, R.string.onboard_1_body, R.drawable.play, OnboardScreen.HOME, OnboardScreen.LYRICS),
            OnboardPage(R.string.onboard_2_title, R.string.onboard_2_body, R.drawable.lyrics, OnboardScreen.LYRICS, OnboardScreen.HOME),
            OnboardPage(R.string.onboard_4_title, R.string.onboard_4_body, R.drawable.gradient, OnboardScreen.THEME, OnboardScreen.LYRICS),
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    val skip: @Composable () -> Unit = {
        TextButton(onClick = onFinish) {
            Text(stringResource(R.string.onboard_skip), color = Color.White.copy(alpha = 0.7f))
        }
    }
    val dots: @Composable (Modifier) -> Unit = { modifier ->
        Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
            pages.indices.forEach { i ->
                val active = i == pagerState.currentPage
                val width by animateDpAsState(if (active) 22.dp else 7.dp, label = "dot")
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(width)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) {
                                Brush.horizontalGradient(listOf(BlazeThemeColor, BlazeGradientEnd))
                            } else {
                                Brush.horizontalGradient(
                                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.22f)),
                                )
                            },
                        ),
                )
            }
        }
    }
    val nextButton: @Composable (Modifier) -> Unit = { modifier ->
        Button(
            onClick = {
                if (isLast) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = BlazeThemeColor,
                contentColor = Color.Black,
            ),
            modifier = modifier.height(54.dp),
        ) {
            Text(
                text = stringResource(if (isLast) R.string.onboard_start else R.string.onboard_next),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // Fully opaque: an alpha stop here let the app behind show through.
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black,
                        lerp(Color.Black, BlazeThemeColor, 0.14f),
                        Color.Black,
                    ),
                ),
            )
            // It is drawn over the live app, which is already composed beneath
            // it; without this a tap on any empty part of it went straight
            // through to Home — on the emulators a stray one opened the account
            // panel on top of the onboarding. Listening is enough to stop a touch
            // here. Nothing may be consumed: a button takes a consumed move as its
            // tap being cancelled, and a real finger always moves a little, so
            // Next, Skip and Start listening lit up and then did nothing.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            }
            // Inside the system bars. Edge to edge, the Skip button sat half under
            // the status bar, and the status bar takes every touch in its own
            // strip: on Android 13 to 15 a tap on Skip opened nothing, and on the
            // emulators six of them in a row left the screen where it was.
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Held sideways, or on a tablet, there is width to spare and no height: the phones go on
        // one side and the words and buttons on the other, instead of everything squeezing into a
        // column too short for it.
        val sideBySide = maxWidth > maxHeight && maxHeight < 600.dp || maxWidth >= 840.dp

        if (sideBySide) {
            Row(
                // On a wide tablet the two halves would drift to opposite edges; keep them together
                // in the middle.
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxHeight()
                    .width(min(maxWidth, 1100.dp))
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) { page ->
                    OnboardPhones(page = pages[page], modifier = Modifier.fillMaxSize())
                }

                Spacer(Modifier.width(24.dp))

                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { skip() }
                    Spacer(Modifier.weight(1f))
                    // The words follow the phones, which are the thing being swiped.
                    AnimatedContent(
                        targetState = pagerState.currentPage,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "onboardText",
                    ) { page ->
                        OnboardWords(page = pages[page])
                    }
                    Spacer(Modifier.weight(1f))
                    dots(Modifier.fillMaxWidth().padding(vertical = 16.dp))
                    nextButton(Modifier.fillMaxWidth())
                }
            }
            return@BoxWithConstraints
        }

        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            // Skip
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { skip() }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                OnboardPageContent(page = pages[page], index = page)
            }

            dots(Modifier.fillMaxWidth().padding(vertical = 20.dp))

            nextButton(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OnboardPageContent(page: OnboardPage, index: Int) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OnboardPhones(page = page, modifier = Modifier.fillMaxWidth().weight(1f))

        Spacer(Modifier.height(28.dp))

        OnboardWords(page = page)
    }
}

/**
 * A pair of phone frames — the back one tilted behind, the front one holding a simple mock of the
 * feature being described.
 */
/** The size a mock-up is drawn at before it is scaled to fit; a real phone's proportions. */
private val OnboardPhoneWidth = MockPhoneWidth
private val OnboardPhoneHeight = MockPhoneHeight

@Composable
private fun OnboardPhones(page: OnboardPage, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        // The mock-ups are laid out at a full phone's size and the whole thing scaled down, so
        // their text and rows keep their proportions instead of being squeezed.
        val scale = minOf(
            maxHeight / OnboardPhoneHeight,
            maxWidth / (OnboardPhoneWidth * 1.25f),
        ).coerceIn(0.2f, 1f)

        Box(
            modifier = Modifier.size(OnboardPhoneWidth * scale * 1.25f, OnboardPhoneHeight * scale),
            contentAlignment = Alignment.Center,
        ) {
            // Back frame: a second, different screen, tilted away behind.
            PhoneMock(
                scale = scale * 0.84f,
                modifier = Modifier.graphicsLayer {
                    rotationZ = -9f
                    translationX = -70f * scale
                    alpha = 0.55f
                },
            ) {
                OnboardInterior(screen = page.back)
            }
            // Front frame: the screen this page is about.
            PhoneMock(scale = scale) {
                OnboardInterior(screen = page.front)
            }
        }
    }
}

/** One phone mock-up at a share of a real phone's size. */
@Composable
private fun PhoneMock(scale: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // No requiredSize+graphicsLayer scaling: the interiors size themselves
    // from the frame they are given (see ThemePhonePreview), and a scaled
    // layer is what left the preview nav stranded at the top on-device.
    ThemePhoneMock(
        height = OnboardPhoneHeight * scale,
        modifier = modifier,
        content = content,
    )
}

/** The page's heading and its sentence. */
@Composable
private fun OnboardWords(page: OnboardPage) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(page.titleRes),
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 31.sp,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(page.bodyRes),
            color = Color.White.copy(alpha = 0.68f),
            fontSize = 14.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

/**
 * Picks the mock shown inside a phone frame. HOME and LYRICS reuse the same
 * previews the Look & Feel hub renders; THEME is drawn after the real
 * Look & Feel screen, card for card.
 */
@Composable
private fun OnboardInterior(screen: OnboardScreen) {
    // A fresh install opens in Blaze amber on pure black, so that's what the
    // phones show; a different tint per page made them look like another app.
    val accent = BlazeThemeColor
    val pureBlack = true
    when (screen) {
        OnboardScreen.HOME ->
            ThemePhonePreview(darkMode = DarkMode.ON, pureBlack = pureBlack, themeColor = accent)
        OnboardScreen.LYRICS ->
            LyricsSampleInterior(
                darkMode = DarkMode.ON,
                pureBlack = pureBlack,
                themeColor = accent,
                position = LyricsPosition.CENTER,
            )
        OnboardScreen.THEME -> LookAndFeelSampleInterior(accent, pureBlack)
    }
}

/** A small button shape from the room screen, optionally with a leading icon. */
/** One avatar from the connected users row: initial in a circle, name, and Host under the host. */
/**
 * The Look & Feel hub as it really is: the live phone preview on top, the
 * Theme / Player / Mini-player / Lyrics tabs, and the Theme tab's mode circles
 * and colour palette underneath.
 */
@Composable
private fun LookAndFeelSampleInterior(accent: Color, pureBlack: Boolean) {
    BlazifyTheme(darkTheme = true, pureBlack = pureBlack, themeColor = accent) {
        val cs = MaterialTheme.colorScheme
        BoxWithConstraints(Modifier.fillMaxSize().background(cs.background)) {
            // The hub's own preview, laid out at its real size and shrunk to fit,
            // so it is the same home mock the hub shows rather than a sketch of it.
            val previewHeight = maxHeight * 0.44f
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top bar: back · Look & Feel.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                ) {
                    Icon(painterResource(R.drawable.arrow_back), null, tint = cs.onSurface, modifier = Modifier.size(10.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(stringResource(R.string.look_and_feel), color = cs.onSurface, fontSize = 10.sp, lineHeight = 11.sp)
                }
                Spacer(Modifier.height(8.dp))
                // Drawn at its real size (the preview scales from frame width);
                // the old requiredSize+graphicsLayer shrink is gone for the
                // same reason as in PhoneMock above.
                ThemePhoneFrame(modifier = Modifier.height(previewHeight)) {
                    ThemePhonePreview(darkMode = DarkMode.ON, pureBlack = pureBlack, themeColor = accent)
                }
                Spacer(Modifier.height(9.dp))

                // Tab strip, Theme selected; it runs off the edge like the real one.
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), enabled = false),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(R.string.theme, R.string.player, R.string.mini_player, R.string.lyrics).forEachIndexed { i, label ->
                        val active = i == 0
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) cs.primary else cs.surfaceContainerHighest)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                stringResource(label),
                                color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                fontSize = 6.sp, lineHeight = 7.sp, maxLines = 1,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

                // Theme tab controls.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.surfaceContainerHigh)
                        .padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(stringResource(R.string.theme_mode), color = cs.onSurface, fontSize = 7.5.sp, lineHeight = 8.sp)
                    // System (selected) · divider · light · dark · pure black.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.5.dp, cs.inversePrimary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(R.drawable.sync), null, tint = Color.White, modifier = Modifier.size(9.dp))
                        }
                        Box(Modifier.width(0.6.dp).height(14.dp).background(cs.outlineVariant))
                        listOf(Color(0xFFFFF8F5), Color(0xFF221A17), Color.Black).forEach { fill ->
                            Box(Modifier.size(20.dp).clip(CircleShape).background(fill))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(stringResource(R.string.color_palette), color = cs.onSurface, fontSize = 7.5.sp, lineHeight = 8.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(), enabled = false),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        // Dynamic colours first, then the presets with Blaze picked.
                        Box(
                            modifier = Modifier.size(20.dp).clip(CircleShape).background(cs.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(R.drawable.palette), null, tint = cs.onSurfaceVariant, modifier = Modifier.size(10.dp))
                        }
                        listOf(
                            BlazeThemeColor, Color(0xFFEC5464), Color(0xFFD81B60), Color(0xFF8E24AA), Color(0xFF5E35B1),
                        ).forEach { seed ->
                            SamplePaletteSwatch(seed, selected = seed == BlazeThemeColor)
                        }
                    }
                }
            }
        }
    }
}

/** A palette swatch drawn the way the Theme tab draws it: a top half and two bottom quarters. */
@Composable
private fun SamplePaletteSwatch(seed: Color, selected: Boolean) {
    val scheme = rememberDynamicColorScheme(seedColor = seed, isDark = true, style = PaletteStyle.TonalSpot)
    val shape = if (selected) RoundedCornerShape(5.dp) else CircleShape
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(shape)
            .then(if (selected) Modifier.border(1.5.dp, MaterialTheme.colorScheme.inversePrimary, shape) else Modifier),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val half = Size(size.width / 2, size.height / 2)
            drawRect(scheme.onPrimary, size = Size(size.width, size.height / 2))
            drawRect(scheme.secondary, topLeft = Offset(0f, size.height / 2), size = half)
            drawRect(scheme.tertiary, topLeft = Offset(size.width / 2, size.height / 2), size = half)
        }
    }
}
