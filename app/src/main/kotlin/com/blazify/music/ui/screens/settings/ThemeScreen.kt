package com.blazify.music.ui.screens.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import coil3.compose.AsyncImage
import com.blazify.music.LocalPlayerConnection
import com.blazify.music.R
import com.blazify.music.ui.component.ColorPickerDialog
import com.blazify.music.models.MediaMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import com.blazify.music.constants.DefaultOpenTabKey
import com.blazify.music.constants.MiniPlayerBackgroundStyle
import com.blazify.music.constants.MiniPlayerBackgroundStyleKey
import com.blazify.music.ui.theme.BlazeThemeColor
import com.blazify.music.ui.theme.DefaultThemeColor
import com.blazify.music.ui.theme.BlazifyTheme
import com.blazify.music.utils.rememberEnumPreference
import com.blazify.music.utils.rememberPreference

data class ThemePalette(
    val nameRes: Int,
    val seedColor: Color
)

val PaletteColors = listOf(
    ThemePalette(R.string.palette_dynamic, Color.Transparent), // Sentinel for System/Dynamic colors
    ThemePalette(R.string.palette_blaze, BlazeThemeColor), // Blazify brand color (default)
    ThemePalette(R.string.palette_crimson, Color(0xFFEC5464)), // Slightly shifted from DefaultThemeColor (0xFFED5564) to avoid conflict
    ThemePalette(R.string.palette_rose, Color(0xFFD81B60)),
    ThemePalette(R.string.palette_purple, Color(0xFF8E24AA)),
    ThemePalette(R.string.palette_deep_purple, Color(0xFF5E35B1)),
    ThemePalette(R.string.palette_indigo, Color(0xFF3949AB)),
    ThemePalette(R.string.palette_blue, Color(0xFF1E88E5)),
    ThemePalette(R.string.palette_sky_blue, Color(0xFF039BE5)),
    ThemePalette(R.string.palette_cyan, Color(0xFF00ACC1)),
    ThemePalette(R.string.palette_teal, Color(0xFF00897B)),
    ThemePalette(R.string.palette_green, Color(0xFF43A047)),
    ThemePalette(R.string.palette_light_green, Color(0xFF7CB342)),
    ThemePalette(R.string.palette_lime, Color(0xFFC0CA33)),
    ThemePalette(R.string.palette_yellow, Color(0xFFFDD835)),
    ThemePalette(R.string.palette_amber, Color(0xFFFFB300)),
    ThemePalette(R.string.palette_orange, Color(0xFFFB8C00)),
    ThemePalette(R.string.palette_deep_orange, Color(0xFFF4511E)),
    ThemePalette(R.string.palette_brown, Color(0xFF6D4C41)),
    ThemePalette(R.string.palette_grey, Color(0xFF757575)),
    ThemePalette(R.string.palette_blue_grey, Color(0xFF546E7A)),
)

@Composable
fun ThemeControls(
    darkMode: DarkMode,
    onDarkModeChange: (DarkMode) -> Unit,
    pureBlack: Boolean,
    onPureBlackChange: (Boolean) -> Unit,
    selectedThemeColor: Color,
    onSelectedThemeColorChange: (Color) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.theme_mode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // System mode (AUTO)
                    ModeCircle(
                        darkMode = darkMode,
                        pureBlack = pureBlack,
                        targetMode = DarkMode.AUTO,
                        targetPureBlack = pureBlack,
                        onClick = {
                            onDarkModeChange(DarkMode.AUTO)
                        },
                        showIcon = true
                    )
                    
                    // Vertical divider to separate System from manual modes
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(32.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    
                    // Manual modes (Light, Dark, Pure Black)
                    ModeCircle(
                        darkMode = darkMode,
                        pureBlack = pureBlack,
                        targetMode = DarkMode.OFF,
                        targetPureBlack = false,
                        onClick = {
                            onDarkModeChange(DarkMode.OFF)
                            onPureBlackChange(false)
                        },
                        showIcon = false
                    )
                    
                    ModeCircle(
                        darkMode = darkMode,
                        pureBlack = pureBlack,
                        targetMode = DarkMode.ON,
                        targetPureBlack = false,
                        onClick = {
                            onDarkModeChange(DarkMode.ON)
                            onPureBlackChange(false)
                        },
                        showIcon = false
                    )
                    
                    ModeCircle(
                        darkMode = darkMode,
                        pureBlack = pureBlack,
                        targetMode = DarkMode.ON,
                        targetPureBlack = true,
                        onClick = {
                            onDarkModeChange(DarkMode.ON)
                            onPureBlackChange(true)
                        },
                        showIcon = false
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.color_palette),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // A colour the user mixed themselves matches no preset, so the row
                // needs its own swatch to show it as the active choice.
                val isCustomColor = selectedThemeColor != DefaultThemeColor &&
                    PaletteColors.none { it.seedColor == selectedThemeColor }
                var showColorPicker by rememberSaveable { mutableStateOf(false) }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(PaletteColors) { palette ->
                        val isDynamicPalette = palette.seedColor == Color.Transparent
                        val isSelected = if (isDynamicPalette) {
                            selectedThemeColor == DefaultThemeColor
                        } else {
                            selectedThemeColor == palette.seedColor
                        }

                        PaletteItem(
                            palette = palette,
                            isSelected = isSelected,
                            onClick = {
                                val colorToSave = if (isDynamicPalette) DefaultThemeColor else palette.seedColor
                                onSelectedThemeColorChange(colorToSave)
                            }
                        )
                    }
                    item {
                        CustomPaletteItem(
                            currentColor = selectedThemeColor,
                            isSelected = isCustomColor,
                            onClick = { showColorPicker = true },
                        )
                    }
                }

                if (showColorPicker) {
                    ColorPickerDialog(
                        initialColor = if (isCustomColor) selectedThemeColor else BlazeThemeColor,
                        onDismiss = { showColorPicker = false },
                        onConfirm = { picked ->
                            // DefaultThemeColor is the sentinel that switches theming
                            // back to dynamic, so a custom pick must never land on it.
                            val safe = if (picked == DefaultThemeColor) {
                                Color(picked.toArgb() xor 0x00000001)
                            } else {
                                picked
                            }
                            onSelectedThemeColorChange(safe)
                            showColorPicker = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ModeCircle(
    darkMode: DarkMode,
    pureBlack: Boolean,
    targetMode: DarkMode,
    targetPureBlack: Boolean,
    showIcon: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val isSystemDark = isSystemInDarkTheme()
    val isSelected = darkMode == targetMode && pureBlack == targetPureBlack
    
    val effectiveDark = when (targetMode) {
        DarkMode.AUTO -> isSystemDark
        DarkMode.ON -> true
        DarkMode.OFF -> false
    }
    
    // Use actual system colors for AUTO mode on Android 12+
    val modeColorScheme = if (targetMode == DarkMode.AUTO && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (effectiveDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        rememberDynamicColorScheme(
            seedColor = DefaultThemeColor,
            isDark = effectiveDark,
            style = PaletteStyle.TonalSpot
        )
    }
    
    val fillColor = when {
        targetPureBlack -> Color.Black
        effectiveDark -> modeColorScheme.surface
        else -> modeColorScheme.surface
    }
    
    // Animated border width
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 3.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "borderWidth"
    )
    
    // Animated scale for the entire circle
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    val interactionSource = remember { MutableInteractionSource() }
    
    val contentDesc = when {
        targetPureBlack -> stringResource(R.string.cd_pure_black_mode)
        targetMode == DarkMode.OFF -> stringResource(R.string.cd_light_mode)
        targetMode == DarkMode.ON -> stringResource(R.string.cd_dark_mode)
        else -> stringResource(R.string.cd_system_mode)
    }
    
    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(fillColor)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(
                        width = borderWidth,
                        color = MaterialTheme.colorScheme.inversePrimary,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .semantics {
                contentDescription = contentDesc
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            showIcon -> {
                Icon(
                    painter = painterResource(R.drawable.sync),
                    contentDescription = null,
                    tint = modeColorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            isSelected -> {
                AnimatedVisibility(
                    visible = isSelected,
                    enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                        initialScale = 0.3f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                    exit = fadeOut(animationSpec = tween(150)) + scaleOut(
                        targetScale = 0.3f,
                        animationSpec = tween(150)
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.inversePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PaletteItem(
    palette: ThemePalette,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    
    val colorScheme = rememberDynamicColorScheme(
        seedColor = palette.seedColor,
        isDark = isSystemDark,
        style = PaletteStyle.TonalSpot
    )
    
    val cornerRadius by animateDpAsState(
        targetValue = if (isSelected) 48.dp * 0.25f else 24.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cornerRadius"
    )
    
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 3.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "borderWidth"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    
    val paletteName = stringResource(palette.nameRes)
    val contentDesc = stringResource(R.string.cd_palette_item, paletteName)
    
    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(
                        width = borderWidth,
                        color = MaterialTheme.colorScheme.inversePrimary,
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .semantics {
                contentDescription = contentDesc
            }
    ) {
        if (palette.seedColor == Color.Transparent) {
            // Draw Dynamic/System icon using Material Design icon
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.palette),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                
                drawRect(
                    color = colorScheme.onPrimary,
                    topLeft = Offset(0f, 0f),
                    size = Size(width, height / 2)
                )
                
                drawRect(
                    color = colorScheme.secondary,
                    topLeft = Offset(0f, height / 2),
                    size = Size(width / 2, height / 2)
                )
                
                drawRect(
                    color = colorScheme.tertiary,
                    topLeft = Offset(width / 2, height / 2),
                    size = Size(width / 2, height / 2)
                )
            }
        }
    }
}

/** The size a phone mock-up is laid out at before being scaled down to fit. */
internal val MockPhoneWidth = 300.dp

/**
 * The width the home, lyrics and mini-player mock-ups are drawn for. Below this they are scaled
 * rather than squeezed, which used to clip their titles and rows.
 */
internal val SmallMockWidth = 200.dp
internal val MockPhoneHeight = MockPhoneWidth * 19.3f / 9f

/**
 * A phone mock-up of the given height.
 *
 * [baseWidth] is the width the screen inside was drawn for. Give it for a mock-up whose parts are
 * sized for a full phone (the player previews): it is then laid out at that size and the whole
 * thing scaled down, keeping its proportions. Leave it out for the mock-ups that draw themselves
 * to whatever size they are given — scaling those would only make their text smaller.
 */
@Composable
internal fun ThemePhoneMock(
    height: Dp,
    modifier: Modifier = Modifier,
    baseWidth: Dp? = null,
    content: @Composable () -> Unit,
) {
    if (baseWidth == null) {
        ThemePhoneFrame(modifier = modifier.height(height)) { content() }
        return
    }
    val baseHeight = baseWidth * 19.3f / 9f
    val scale = (height / baseHeight).coerceIn(0.15f, 1f)
    Box(
        modifier = modifier.size(baseWidth * scale, baseHeight * scale),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .requiredSize(baseWidth, baseHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        ) {
            ThemePhoneFrame(modifier = Modifier.fillMaxSize()) { content() }
        }
    }
}

/** Metallic phone bezel with a soft drop shadow — same look as the player-theme screen. */
@Composable
internal fun ThemePhoneFrame(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = modifier.aspectRatio(9f / 19.3f)) {
        // Everything about the bezel is a share of the phone's width, so a small mock-up looks
        // like the same phone shrunk rather than a rounded pill with a fixed 38dp corner.
        val width = maxWidth
        val frameShape = RoundedCornerShape(width * 0.115f)
        val bezel = width * 0.018f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = width * 0.07f,
                    shape = frameShape,
                    clip = false,
                    ambientColor = Color.White.copy(alpha = 0.30f),
                    spotColor = Color.White.copy(alpha = 0.50f),
                )
                .clip(frameShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF44454A), Color(0xFF26272B), Color(0xFF1A1B1E)),
                    ),
                )
                .border(
                    width = (width * 0.0045f).coerceAtLeast(0.7.dp),
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.28f),
                        ),
                    ),
                    shape = frameShape,
                )
                .padding(bezel)
                .clip(RoundedCornerShape(width * 0.097f)),
        ) {
            content()
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = width * 0.018f)
                    .size(width = width * 0.11f, height = width * 0.012f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
            )
        }
    }
}

private fun greetingLineRes(): Int {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour in 5..11 -> R.string.home_greeting_morning
        hour in 12..16 -> R.string.home_greeting_afternoon
        hour in 17..20 -> R.string.home_greeting_evening
        else -> R.string.home_greeting_night
    }
}

/**
 * Konsep 1 "Floating Dock Bento" mini home, rendered with the chosen theme so
 * changes preview live: header, purple bento greeting + side cards, mix rows,
 * then a floating mini-player capsule and — last, at the very bottom of the
 * frame — the floating dock capsule.
 *
 * Placement is structural, not arranged: the root is a plain Column whose
 * middle content takes weight(1f) (and is clipped), with the mini capsule and
 * dock as ordinary non-weighted children after it. Column measures
 * non-weighted children at their intrinsic size first and gives the weighted
 * content only what is left, so the bottom section can never be pulled up
 * over the header — unlike Arrangement.SpaceBetween, whose gap goes negative
 * and drags the last child upward when the content outgrows the frame (the
 * on-device failure through v1.0.1–v1.1.0), and unlike a scaled
 * requiredSize+graphicsLayer mock-up, whose clipped layers could be left
 * behind at the top. Every size below is a share of the frame width, so the
 * same drawing fits the Look & Feel frame and the onboarding phones with no
 * scaling layer at all.
 */
@Composable
internal fun ThemePhonePreview(
    darkMode: DarkMode,
    pureBlack: Boolean,
    themeColor: Color,
) {
    val isSystemDark = isSystemInDarkTheme()
    val useDark = when (darkMode) {
        DarkMode.AUTO -> isSystemDark
        DarkMode.ON -> true
        DarkMode.OFF -> false
    }
    val (defaultTab) = rememberEnumPreference(DefaultOpenTabKey, NavigationTab.HOME)
    BlazifyTheme(darkTheme = useDark, pureBlack = pureBlack, themeColor = themeColor) {
        val cs = MaterialTheme.colorScheme
        val pc = LocalPlayerConnection.current
        val meta by (pc?.mediaMetadata ?: remember { MutableStateFlow<MediaMetadata?>(null) }).collectAsState()
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(cs.background),
        ) {
            // One unit = 1/180 of the frame width; the drawing is authored at
            // 180dp wide and shrinks/grows as a whole with the frame.
            val u = (maxWidth / 180.dp).coerceIn(0.45f, 1.6f)
            val lavender = lerp(cs.primary, Color.White, if (useDark) 0.45f else 0.15f)
            val card = cs.surfaceContainer
            val cardBorder = cs.outlineVariant.copy(alpha = 0.35f)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp * u, vertical = 12.dp * u),
            ) {
                // ── Header: account · V Voxify · settings ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.person), null, tint = lavender, modifier = Modifier.size(14.dp * u))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp * u)) {
                        Image(
                            painter = painterResource(if (useDark) R.drawable.blaze_logo_white else R.drawable.blaze_logo),
                            contentDescription = null,
                            modifier = Modifier.size(13.dp * u),
                        )
                        Text("Voxify", fontSize = (11f * u).sp, lineHeight = (12f * u).sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
                    }
                    Icon(painterResource(R.drawable.settings), null, tint = lavender, modifier = Modifier.size(14.dp * u))
                }
                Spacer(Modifier.height(8.dp * u))

                // ── Content: takes only the space the bottom section leaves ──
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp * u)),
                ) {
                    // Bento: big purple greeting card + three small charcoal cards.
                    Row(
                        modifier = Modifier.fillMaxWidth().height(96.dp * u),
                        horizontalArrangement = Arrangement.spacedBy(6.dp * u),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.55f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp * u))
                                .background(
                                    Brush.linearGradient(
                                        listOf(lerp(themeColor, Color.White, 0.10f), themeColor, lerp(themeColor, Color(0xFFD63384), 0.35f)),
                                    ),
                                )
                                .padding(9.dp * u),
                        ) {
                            Column(Modifier.align(Alignment.TopStart)) {
                                Text(
                                    stringResource(greetingLineRes()),
                                    color = Color.White,
                                    fontSize = (13f * u).sp,
                                    lineHeight = (15f * u).sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                )
                                Text(
                                    stringResource(R.string.blaze_greeting_default_name),
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = (7.5f * u).sp,
                                    lineHeight = (9f * u).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.align(Alignment.BottomStart),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White)
                                        .padding(horizontal = 7.dp * u, vertical = 3.dp * u),
                                ) {
                                    Text(
                                        stringResource(R.string.home_for_you),
                                        color = themeColor,
                                        fontSize = (6.5f * u).sp,
                                        lineHeight = (7.5f * u).sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                            Text(
                                "V",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = (26f * u).sp,
                                lineHeight = (26f * u).sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.BottomEnd),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f).fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp * u),
                        ) {
                            listOf(
                                stringResource(R.string.quick_picks) to stringResource(R.string.home_for_you),
                                stringResource(R.string.liked_songs) to stringResource(R.string.songs),
                                stringResource(R.string.offline) to stringResource(R.string.songs),
                            ).forEach { (title, sub) ->
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(11.dp * u))
                                        .background(card)
                                        .border(0.7.dp, cardBorder, RoundedCornerShape(11.dp * u))
                                        .padding(horizontal = 7.dp * u),
                                ) {
                                    Text(title, color = cs.onSurface, fontSize = (7.5f * u).sp, lineHeight = (8.5f * u).sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(sub, color = cs.onSurfaceVariant, fontSize = (6f * u).sp, lineHeight = (7f * u).sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp * u))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.quick_picks).uppercase(),
                            color = cs.onSurface,
                            fontSize = (8f * u).sp,
                            lineHeight = (9f * u).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (0.8f * u).sp,
                        )
                        Text(
                            stringResource(R.string.play_all),
                            color = lavender,
                            fontSize = (6.5f * u).sp,
                            lineHeight = (7.5f * u).sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(6.dp * u))
                    // Mix rows: coloured initial tile · title/artist · ⋯
                    val tiles = listOf(
                        Color(0xFFD63384) to "N",
                        Color(0xFF8BC34A) to "T",
                        Color(0xFFE65100) to "I",
                        Color(0xFF3D5AFE) to "S",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp * u), modifier = Modifier.fillMaxWidth()) {
                        tiles.forEach { (tileColor, initial) ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(26.dp * u)
                                        .clip(RoundedCornerShape(7.dp * u))
                                        .background(Brush.linearGradient(listOf(tileColor, lerp(tileColor, cs.primary, 0.45f)))),
                                ) {
                                    Text(initial, color = Color.White, fontSize = (11f * u).sp, lineHeight = (12f * u).sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(7.dp * u))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp * u)) {
                                    Box(Modifier.fillMaxWidth(0.62f).height(5.dp * u).clip(RoundedCornerShape(3.dp * u)).background(cs.onSurface.copy(alpha = 0.85f)))
                                    Box(Modifier.fillMaxWidth(0.4f).height(4.dp * u).clip(RoundedCornerShape(2.dp * u)).background(cs.onSurfaceVariant.copy(alpha = 0.55f)))
                                }
                                Icon(painterResource(R.drawable.more_horiz), null, tint = cs.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(11.dp * u))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp * u))

                // ── Mini-player capsule (floating, separate from the dock) ──
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(card)
                        .border(0.7.dp, cardBorder, RoundedCornerShape(50))
                        .padding(horizontal = 5.dp * u, vertical = 4.dp * u),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp * u)
                            .clip(RoundedCornerShape(8.dp * u))
                            .background(Brush.linearGradient(listOf(Color(0xFFD63384), themeColor))),
                    ) {
                        val url = meta?.thumbnailUrl
                        if (url != null) {
                            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text("N", color = Color.White, fontSize = (10f * u).sp, lineHeight = (11f * u).sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(7.dp * u))
                    Column(Modifier.weight(1f)) {
                        Text(
                            meta?.title ?: "Negoro Angin",
                            color = cs.onSurface,
                            fontSize = (8f * u).sp,
                            lineHeight = (9.5f * u).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            meta?.artists?.joinToString { it.name }?.takeIf { it.isNotBlank() } ?: "Denny Caknan",
                            color = cs.onSurfaceVariant,
                            fontSize = (6.5f * u).sp,
                            lineHeight = (7.5f * u).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp * u)
                            .clip(CircleShape)
                            .background(themeColor),
                    ) {
                        Icon(painterResource(R.drawable.pause), null, tint = Color.White, modifier = Modifier.size(12.dp * u))
                    }
                }
                Spacer(Modifier.height(7.dp * u))

                // ── Dock capsule: the last element in the frame ──
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp * u)
                        .clip(RoundedCornerShape(50))
                        .background(card)
                        .border(0.7.dp, cardBorder, RoundedCornerShape(50))
                        .padding(vertical = 5.dp * u),
                ) {
                    listOf(
                        NavigationTab.HOME to R.drawable.home_filled,
                        NavigationTab.SEARCH to R.drawable.search,
                        null to R.drawable.grid_view,
                        NavigationTab.LIBRARY to R.drawable.library_music_outlined,
                    ).forEach { (tab, iconRes) ->
                        val active = tab != null && tab == defaultTab
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp * u)
                                .clip(CircleShape)
                                .background(if (active) themeColor else Color.Transparent),
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                tint = if (active) Color.White else cs.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp * u),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Trailing swatch that opens the free colour picker. Shows the user's own colour
 * once they have one, and a hue wheel as an invitation before that.
 */
@Composable
fun CustomPaletteItem(
    currentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val cornerRadius by animateDpAsState(
        targetValue = if (isSelected) 48.dp * 0.25f else 24.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "customCorner",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 3.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "customBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "customScale",
    )
    val shape = RoundedCornerShape(cornerRadius)
    val hueWheel = remember {
        Brush.sweepGradient((0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f))) })
    }

    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(borderWidth, MaterialTheme.colorScheme.inversePrimary, shape)
                } else {
                    Modifier
                }
            )
            .background(if (isSelected) SolidColor(currentColor) else hueWheel)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.palette),
            contentDescription = stringResource(R.string.custom_color),
            tint = if (isSelected) {
                if (currentColor.luminance() > 0.5f) Color.Black else Color.White
            } else {
                Color.White
            },
            modifier = Modifier.size(22.dp),
        )
    }
}
