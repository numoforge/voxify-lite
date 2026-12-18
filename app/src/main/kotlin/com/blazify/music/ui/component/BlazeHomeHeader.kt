/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package com.blazify.music.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.blazify.music.R
import com.blazify.music.constants.DarkModeKey
import com.blazify.music.constants.ShowHomeGreetingKey
import com.blazify.music.constants.ShowHomeSearchBarKey
import com.blazify.music.ui.screens.settings.DarkMode
import com.blazify.music.ui.theme.BlazeGradientEnd
import com.blazify.music.ui.theme.BlazeThemeColor
import com.blazify.music.utils.rememberEnumPreference
import com.blazify.music.utils.rememberPreference
import java.util.Calendar

private val SearchRowHeight = 48.dp

// Konsep 1 "Floating Dock Bento": hitam/charcoal + ungu/lavender saja.
// Gradasi statis (tanpa blur/glow/ekstraksi warna) supaya tetap ringan.
private val BentoCharcoal = Color(0xFF1C1928)
private val BentoCharcoalLight = Color(0xFF262136)
private val BentoLavender = Color(0xFFC4B5FD)
private val BentoMuted = Color(0xFFA79FC0)
private val BentoBorder = Color(0xFFC4B5FD).copy(alpha = 0.14f)
private val HeroGradient = Brush.linearGradient(
    listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFF4C1D95)),
)

/**
 * Voxify home header, Konsep 1 bento: top row (account | logo + wordmark |
 * settings), lalu bento asimetris — hero sapaan gradasi ungu besar di kiri
 * (dengan tombol "Untuk Anda") dan tiga ubin charcoal di kanan (Mix lagu /
 * Favorit / Offline) — kemudian pill pencarian membulat besar.
 */
@Composable
fun BlazeHomeHeader(
    userName: String = stringResource(R.string.blaze_greeting_default_name),
    onAccountClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    // Two ways to start music from the card itself, each showing the cover of the
    // song it starts with. Null hides the button; with neither, the card keeps its
    // old "Enjoy the music" line instead.
    onForYouClick: (() -> Unit)? = null,
    forYouArt: String? = null,
    onSpeedDialClick: (() -> Unit)? = null,
    speedDialArt: String? = null,
    // Ubin kanan bento: jalan pintas ke Favorit dan Offline (Diunduh).
    onFavoritesClick: (() -> Unit)? = null,
    onOfflineClick: (() -> Unit)? = null,
    speedDialCount: Int = 0,
) {
    val darkMode by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val isDark = if (darkMode == DarkMode.AUTO) isSystemInDarkTheme() else darkMode == DarkMode.ON
    // Both blocks are optional — some people want a compact home (Look & Feel → Home).
    val showGreeting by rememberPreference(ShowHomeGreetingKey, defaultValue = true)
    val showSearchBar by rememberPreference(ShowHomeSearchBarKey, defaultValue = true)
    val iconTint = MaterialTheme.colorScheme.primary
    // The logo and name are smaller where the full size would run into the two icons: a narrow
    // screen, or an ordinary one with very large text.
    val compactHeader =
        LocalConfiguration.current.screenWidthDp / LocalDensity.current.fontScale < 330f

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header row: account | logo + "Voxify" | settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
        ) {
            IconButton(onClick = onAccountClick) {
                Icon(
                    painter = painterResource(R.drawable.person),
                    contentDescription = stringResource(R.string.account),
                    tint = iconTint,
                    modifier = Modifier.size(28.dp),
                )
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                // The launch logo lands here: this one reports where it is, keeps out of sight
                // while that one is on its way, and fades in as it arrives.
                val logoShown by com.blazify.music.utils.LaunchSignal.headerLogoShown.collectAsState()
                val logoAlpha by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (logoShown) 1f else 0f,
                    animationSpec = androidx.compose.animation.core.tween(160),
                    label = "headerLogo",
                )
                val logoSize = if (compactHeader) 30.dp else 42.dp
                val logoModifier = Modifier
                    .size(logoSize)
                    .graphicsLayer { alpha = logoAlpha }
                Image(
                    painter = painterResource(
                        if (isDark) R.drawable.blaze_logo_white else R.drawable.blaze_logo,
                    ),
                    contentDescription = null,
                    modifier = logoModifier,
                )
                Spacer(Modifier.width(if (compactHeader) 6.dp else 10.dp))
                Text(
                    text = "Voxify",
                    fontSize = if (compactHeader) 18.sp else 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (compactHeader) 1.sp else 3.sp,
                    maxLines = 1,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = if (isDark) {
                            Brush.linearGradient(listOf(Color.White, Color.White))
                        } else {
                            Brush.linearGradient(listOf(BlazeThemeColor, BlazeGradientEnd))
                        },
                    ),
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    painter = painterResource(R.drawable.settings),
                    contentDescription = stringResource(R.string.settings),
                    tint = iconTint,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Bento asimetris: hero sapaan (kiri, lebih lebar) + ubin pintasan (kanan).
        if (showGreeting) {
            val greeting = stringResource(greetingRes())
            // Tinggi baris mengikuti isi (ubin horizontal), bukan dikunci:
            // kunci 208dp lama membuat ubin 61dp padahal isinya butuh 84dp.
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(IntrinsicSize.Min),
            ) {
                // Hero sapaan gradasi ungu.
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(HeroGradient),
                ) {
                    // Watermark V besar transparan di belakang teks/tombol.
                    Image(
                        painter = painterResource(R.drawable.blaze_logo_white),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp)
                            .size(112.dp)
                            .alpha(0.16f),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                    ) {
                        Text(
                            text = greeting,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = userName,
                            color = BentoLavender,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.weight(1f).heightIn(min = 14.dp))
                        if (onForYouClick != null) {
                            // Pill putih "Untuk Anda" dengan sampul lagu pertamanya.
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable(
                                        onClickLabel = stringResource(R.string.home_for_you),
                                        role = Role.Button,
                                        onClick = onForYouClick,
                                    )
                                    .padding(start = 6.dp, end = 14.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6D28D9)),
                                ) {
                                    if (forYouArt != null) {
                                        AsyncImage(
                                            model = forYouArt,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(R.drawable.play),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.home_for_you),
                                    color = Color(0xFF4C1D95),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.home_enjoy_music),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Tiga ubin charcoal: Mix lagu / Favorit / Offline.
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    BentoShortcutTile(
                        title = stringResource(R.string.speed_dial),
                        subtitle = if (speedDialCount > 0) {
                            pluralStringResource(R.plurals.n_song, speedDialCount, speedDialCount)
                        } else {
                            ""
                        },
                        iconRes = R.drawable.grid_view,
                        art = speedDialArt,
                        onClick = onSpeedDialClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    BentoShortcutTile(
                        title = stringResource(R.string.favorites),
                        subtitle = stringResource(R.string.liked),
                        iconRes = R.drawable.favorite,
                        art = null,
                        onClick = onFavoritesClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    BentoShortcutTile(
                        title = stringResource(R.string.downloads),
                        subtitle = stringResource(R.string.offline),
                        iconRes = R.drawable.download,
                        art = null,
                        onClick = onOfflineClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Pill pencarian membulat besar, charcoal dengan garis lavender tipis.
        if (showSearchBar) Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            val pillShape = RoundedCornerShape(24.dp)
            val hintColor = if (isDark) BentoMuted else Color(0x8A000000)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = SearchRowHeight)
                    .clip(pillShape)
                    .background(if (isDark) BentoCharcoal else Color.White)
                    .border(1.dp, if (isDark) BentoBorder else Color.Black.copy(alpha = 0.08f), pillShape)
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = null,
                    tint = hintColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.home_search_hint),
                    color = hintColor,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Satu ubin pintasan charcoal: ikon kiri, judul + subjudul kanan, tinggi dari isi. */
@Composable
private fun BentoShortcutTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    art: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 52.dp)
            .alpha(if (onClick == null) 0.55f else 1f)
            .clip(shape)
            .background(Brush.linearGradient(listOf(BentoCharcoalLight, BentoCharcoal)))
            .border(1.dp, BentoBorder, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClickLabel = title, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF6D28D9).copy(alpha = 0.35f)),
        ) {
            if (art != null) {
                AsyncImage(
                    model = art,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = BentoLavender,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    color = BentoMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun greetingRes(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour in 5..11 -> R.string.home_greeting_morning
        hour in 12..16 -> R.string.home_greeting_afternoon
        hour in 17..20 -> R.string.home_greeting_evening
        else -> R.string.home_greeting_night
    }
}
