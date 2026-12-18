/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 *
 * Library landing Konsep 1 "Floating Dock Bento": Disukai besar gradasi
 * ungu-magenta di kiri + Top 50 charcoal di kanan, lalu grid monokrom
 * charcoal/ungu (Cache, Diunduh, Musik di perangkat ini, Diunggah), playlist
 * buatan pengguna, dan "Artists you liked". Semua klik/data sama seperti
 * sebelumnya; hanya susunan, warna, dan bentuk yang berubah.
 */

package com.blazify.music.ui.screens.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.blazify.music.LocalDatabase
import com.blazify.music.LocalPlayerAwareWindowInsets
import com.blazify.music.R
import com.blazify.music.constants.LocalMusicFoldersKey
import com.blazify.music.constants.ShowCachedPlaylistKey
import com.blazify.music.constants.ShowDownloadedPlaylistKey
import com.blazify.music.constants.ShowLikedPlaylistKey
import com.blazify.music.constants.ShowTopPlaylistKey
import com.blazify.music.constants.ShowUploadedPlaylistKey
import com.blazify.music.ui.component.BlazeMusicCard
import com.blazify.music.ui.component.BlazeSectionHeader
import com.blazify.music.utils.LocalMusic
import com.blazify.music.utils.rememberPreference
import com.blazify.music.viewmodels.YoursViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Palet Konsep 1: charcoal + ungu/lavender, magenta hanya untuk Disukai.
private val BentoCharcoal = listOf(Color(0xFF262136), Color(0xFF1C1928))
private val BentoDeepPurple = listOf(Color(0xFF312047), Color(0xFF1E1038))
private val BentoLiked = listOf(Color(0xFFC2187A), Color(0xFF7C3AED))
private val BentoLavender = Color(0xFFC4B5FD)
private val BentoMuted = Color(0xFFA79FC0)
private val BentoBorder = Color(0xFFC4B5FD).copy(alpha = 0.14f)

private data class BentoTile(
    val key: String,
    val title: String,
    val subtitle: String,
    val thumbnails: List<String>,
    val iconRes: Int?,
    val onClick: () -> Unit,
)

@Composable
fun BlazeLibraryHome(
    navController: NavController,
    viewModel: YoursViewModel = hiltViewModel(),
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val artists by viewModel.favoriteArtists.collectAsStateWithLifecycle()
    val likedSongCount by viewModel.likedSongCount.collectAsStateWithLifecycle()
    val likedThumbs by viewModel.likedThumbnails.collectAsStateWithLifecycle()
    val downloadedThumbs by viewModel.downloadedThumbnails.collectAsStateWithLifecycle()
    val uploadedThumbs by viewModel.uploadedThumbnails.collectAsStateWithLifecycle()
    val localThumbs by viewModel.localThumbnails.collectAsStateWithLifecycle()
    val localCount by viewModel.localSongCount.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val database = LocalDatabase.current
    val scope = rememberCoroutineScope()
    // Scans started from here honour the folders picked in Storage settings.
    val (localMusicFolders) = rememberPreference(LocalMusicFoldersKey, emptySet())
    var localGranted by remember { mutableStateOf(LocalMusic.hasPermission(context)) }
    val audioPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            localGranted = granted
            if (granted) {
                scope.launch(Dispatchers.IO) {
                    runCatching { LocalMusic(context, database).scan(localMusicFolders) }
                }
            }
        }
    val topThumbs by viewModel.topThumbnails.collectAsStateWithLifecycle()
    val cachedThumbs by viewModel.cachedThumbnails.collectAsStateWithLifecycle()
    // Appearance > Auto playlists decides which of these cards show up here.
    val (showLiked) = rememberPreference(ShowLikedPlaylistKey, defaultValue = true)
    val (showTop) = rememberPreference(ShowTopPlaylistKey, defaultValue = true)
    val (showCached) = rememberPreference(ShowCachedPlaylistKey, defaultValue = true)
    val (showDownloaded) = rememberPreference(ShowDownloadedPlaylistKey, defaultValue = true)
    val (showUploaded) = rememberPreference(ShowUploadedPlaylistKey, defaultValue = true)
    // "1 song", "2 songs": a plain word after the number said "1 songs".
    val resources = LocalContext.current.resources
    fun songs(count: Int) = resources.getQuantityString(R.plurals.n_song, count, count)

    // Featured user playlists surfaced as system-style cards (by name).
    val weeklyMost = playlists.firstOrNull { it.title.contains("weekly most", ignoreCase = true) }
    val monthlyMost = playlists.firstOrNull { it.title.contains("monthly most", ignoreCase = true) }
    val userPlaylists = playlists.filter { it !== weeklyMost && it !== monthlyMost }

    // Grid monokrom di bawah hero: Cache, Diunduh, lokal, Diunggah.
    // Urutan dan syarat tampil sama seperti sebelumnya.
    val cachedTitle = stringResource(R.string.cached_playlist)
    val downloadedTitle = stringResource(R.string.offline)
    val localTitle = stringResource(R.string.local_music)
    val localScanSubtitle = stringResource(R.string.local_music_scan)
    val uploadedTitle = stringResource(R.string.uploaded_playlist)
    val systemTiles = buildList {
        if (showCached) {
            add(
                BentoTile(
                    key = "cached",
                    title = cachedTitle,
                    subtitle = "",
                    thumbnails = cachedThumbs,
                    iconRes = R.drawable.cached,
                    onClick = { navController.navigate("cache_playlist/cached") },
                ),
            )
        }
        if (showDownloaded) {
            add(
                BentoTile(
                    key = "downloaded",
                    title = downloadedTitle,
                    subtitle = "",
                    thumbnails = downloadedThumbs,
                    iconRes = R.drawable.download,
                    onClick = { navController.navigate("auto_playlist/downloaded") },
                ),
            )
        }
        // Asked here rather than at launch. Local music is not something the app
        // needs to start, so the permission belongs at the moment somebody
        // reaches for the feature, which is also where they will look for it.
        // Shown whenever there is nothing scanned yet, whether or not the
        // permission has already been given. Keying it on the permission left a
        // state with no way out: granted but never scanned meant this card was
        // hidden for having permission and the one below was hidden for having
        // no songs, so local music could not be reached at all. That is where
        // anybody lands who granted it in the system settings, or cleared the
        // app's data, or ran a scan that found nothing.
        if (localCount == 0) {
            add(
                BentoTile(
                    key = "local-invite",
                    title = localTitle,
                    subtitle = localScanSubtitle,
                    thumbnails = emptyList(),
                    iconRes = R.drawable.library_music,
                    onClick = {
                        if (localGranted) {
                            scope.launch(Dispatchers.IO) {
                                runCatching { LocalMusic(context, database).scan(localMusicFolders) }
                            }
                        } else {
                            audioPermission.launch(LocalMusic.permission)
                        }
                    },
                ),
            )
        } else {
            add(
                BentoTile(
                    key = "local",
                    title = localTitle,
                    subtitle = songs(localCount),
                    thumbnails = localThumbs,
                    iconRes = R.drawable.library_music,
                    onClick = { navController.navigate("auto_playlist/local") },
                ),
            )
        }
        if (showUploaded) {
            add(
                BentoTile(
                    key = "uploaded",
                    title = uploadedTitle,
                    subtitle = "",
                    thumbnails = uploadedThumbs,
                    iconRes = R.drawable.upload,
                    onClick = { navController.navigate("auto_playlist/uploaded") },
                ),
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
    ) {
        item("top_gap") {
            Spacer(Modifier.height(8.dp))
        }

        // ---- Hero bento: Disukai besar (ungu-magenta) + Top 50 charcoal ----
        if (showLiked || showTop) {
            item("liked_top") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (showLiked) {
                        BentoPlaylistCard(
                            title = stringResource(R.string.liked),
                            subtitle = songs(likedSongCount),
                            thumbnails = likedThumbs,
                            gradient = BentoLiked,
                            iconRes = R.drawable.favorite,
                            titleSize = 22,
                            iconSize = 38.dp,
                            bordered = false,
                            onClick = { navController.navigate("auto_playlist/liked") },
                            modifier = Modifier
                                .weight(if (showTop) 1.55f else 1f)
                                .fillMaxHeight(),
                        )
                    }
                    if (showTop) {
                        BentoPlaylistCard(
                            title = stringResource(R.string.your_top_50),
                            subtitle = "",
                            thumbnails = topThumbs,
                            gradient = BentoCharcoal,
                            iconRes = R.drawable.trending_up,
                            titleSize = 17,
                            iconSize = 30.dp,
                            bordered = true,
                            onClick = { navController.navigate("top_playlist/50") },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }
        if (weeklyMost != null || monthlyMost != null) {
            item("weekly_monthly") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(184.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (weeklyMost != null) {
                        BentoPlaylistCard(
                            title = weeklyMost.title,
                            subtitle = songs(weeklyMost.songCount),
                            thumbnails = weeklyMost.thumbnails.take(4),
                            gradient = BentoDeepPurple,
                            iconRes = null,
                            bordered = true,
                            onClick = { navController.navigate("local_playlist/${weeklyMost.id}") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (monthlyMost != null) {
                        BentoPlaylistCard(
                            title = monthlyMost.title,
                            subtitle = songs(monthlyMost.songCount),
                            thumbnails = monthlyMost.thumbnails.take(4),
                            gradient = BentoCharcoal,
                            iconRes = null,
                            bordered = true,
                            onClick = { navController.navigate("local_playlist/${monthlyMost.id}") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // ---- Grid sistem monokrom charcoal/ungu, dua kolom ----
        itemsIndexed(
            systemTiles.chunked(2),
            key = { _, row -> "sys_${row.first().key}" },
        ) { rowIndex, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEachIndexed { index, tile ->
                    BentoPlaylistCard(
                        title = tile.title,
                        subtitle = tile.subtitle,
                        thumbnails = tile.thumbnails,
                        gradient = if ((rowIndex + index) % 2 == 0) BentoCharcoal else BentoDeepPurple,
                        iconRes = tile.iconRes,
                        bordered = true,
                        onClick = tile.onClick,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // ---- Created by you ----
        if (userPlaylists.isNotEmpty()) {
            item("cby_head") {
                Spacer(Modifier.height(8.dp))
                // With a handful of playlists the grid is enough; past that,
                // See More opens the full list with sort and search.
                BlazeSectionHeader(
                    title = stringResource(R.string.created_by_you),
                    onSeeMore = if (userPlaylists.size >= 4) {
                        { navController.navigate("library/playlists") }
                    } else {
                        null
                    },
                )
            }
            itemsIndexed(userPlaylists.chunked(2), key = { _, row -> "cby_${row.first().id}" }) { rowIndex, rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(184.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEachIndexed { j, pl ->
                        BentoPlaylistCard(
                            title = pl.title,
                            subtitle = songs(pl.songCount),
                            thumbnails = pl.thumbnails.take(4),
                            gradient = if ((rowIndex + j) % 2 == 0) BentoCharcoal else BentoDeepPurple,
                            iconRes = null,
                            bordered = true,
                            onClick = { navController.navigate("local_playlist/${pl.id}") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // ---- Artists you liked ----
        if (artists.isNotEmpty()) {
            item("art_head") {
                Spacer(Modifier.height(8.dp))
                BlazeSectionHeader(stringResource(R.string.artists_you_liked))
            }
            item("art_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(artists, key = { it.id }) { artist ->
                        BlazeMusicCard(
                            title = artist.title,
                            subtitle = if (artist.songCount > 0) songs(artist.songCount) else "",
                            thumbnailUrl = artist.thumbnailUrl,
                            isCircular = true,
                            fallbackIcon = R.drawable.artist,
                            onClick = { navController.navigate("artist/${artist.id}") },
                        )
                    }
                }
            }
        }

        item("bottom") { Spacer(Modifier.height(12.dp)) }
    }
}

/**
 * Kartu bento Library: gradasi statis, radius 24, judul + subjudul di kiri
 * atas, sampul (kolase kecil) atau ikon lavender di kanan bawah.
 */
@Composable
internal fun BentoPlaylistCard(
    title: String,
    subtitle: String,
    thumbnails: List<String>,
    gradient: List<Color>,
    iconRes: Int?,
    bordered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleSize: Int = 15,
    iconSize: Dp = 26.dp,
) {
    val shape = RoundedCornerShape(24.dp)
    val art = thumbnails.filter { it.isNotEmpty() }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .then(if (bordered) Modifier.border(1.dp, BentoBorder, shape) else Modifier)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = titleSize.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (titleSize + 4).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    // Ruang kanan dicadangkan untuk ikon/kolase BottomEnd
                    // supaya baris terakhir deskripsi tidak tertimpa ikon.
                    modifier = Modifier.padding(end = 36.dp),
                    text = subtitle,
                    color = if (bordered) BentoMuted else Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (art.isNotEmpty()) {
            // Kolase sampul kecil di pojok kanan bawah.
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                if (art.size >= 4) {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            BentoArtCell(art[0], Modifier.weight(1f).fillMaxHeight())
                            BentoArtCell(art[1], Modifier.weight(1f).fillMaxHeight())
                        }
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            BentoArtCell(art[2], Modifier.weight(1f).fillMaxHeight())
                            BentoArtCell(art[3], Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                } else {
                    BentoArtCell(art[0], Modifier.fillMaxSize())
                }
            }
        } else if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (bordered) BentoLavender else Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .size(iconSize),
            )
        }
    }
}

@Composable
private fun BentoArtCell(url: String, modifier: Modifier) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}
