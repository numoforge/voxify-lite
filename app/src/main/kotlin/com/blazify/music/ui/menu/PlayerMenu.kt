/**
 * Blazify Project (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package com.blazify.music.ui.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.res.Configuration
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.blazify.music.ui.component.BlazeDownloadLoader
import com.blazify.music.ui.component.BlazeLoader
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.pluralStringResource
import com.blazify.music.ui.component.DefaultDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.blazify.innertube.YouTube
import com.blazify.music.LocalNavController
import com.blazify.music.LocalDatabase
import com.blazify.music.LocalDownloadUtil
import com.blazify.music.LocalPlayerConnection
import com.blazify.music.R
import com.blazify.music.extensions.currentMetadata
import com.blazify.music.ui.component.AudioOutputDialog
import com.blazify.music.utils.AudioOutput
import com.blazify.music.constants.HiddenSongIdsKey
import com.blazify.music.constants.ListItemHeight
import com.blazify.music.constants.VarispeedKey
import com.blazify.music.models.MediaMetadata
import com.blazify.music.playback.ExoDownloadService
import com.blazify.music.db.entities.Song
import com.blazify.music.db.entities.SpeedDialItem
import com.blazify.music.ui.component.BottomSheetState
import com.blazify.music.ui.component.ListDialog
import com.blazify.music.ui.component.Material3MenuGroup
import com.blazify.music.ui.component.Material3MenuItemData
import com.blazify.music.ui.component.NewAction
import com.blazify.music.ui.component.NewActionGrid
import com.blazify.music.ui.component.VolumeSlider
import com.blazify.music.utils.rememberPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import com.blazify.music.utils.LocalMusic
import com.blazify.music.extensions.toMediaItem
import com.blazify.music.ui.component.NewActionRow
import com.blazify.music.ui.theme.BlazeThemeColor

@Composable
fun PlayerMenu(
    mediaMetadata: MediaMetadata?,
    playerBottomSheetState: BottomSheetState,
    isQueueTrigger: Boolean? = false,
    onShowDetailsDialog: () -> Unit,
    onDismiss: () -> Unit,
) {
    mediaMetadata ?: return

    // Same reasoning as the song menu: a file only this phone has cannot be
    // downloaded, put on a radio, looked up, or opened on a page that does not
    // exist. Offered and then failing is what reads as the app being broken.
    val isLocal = LocalMusic.isLocal(mediaMetadata.id)
    val (hiddenSongIds, setHiddenSongIds) = rememberPreference(HiddenSongIdsKey, emptySet())
    val isHidden = mediaMetadata.id in hiddenSongIds
    val navController = LocalNavController.current
    val context = LocalContext.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val repeatTimesLeft by playerConnection.repeatTimesLeft.collectAsState()
    var showRepeatTimes by rememberSaveable { mutableStateOf(false) }

    if (showRepeatTimes) {
        RepeatTimesDialog(
            timesLeft = repeatTimesLeft,
            onChoose = { times ->
                playerConnection.repeatCurrentSong(times)
                showRepeatTimes = false
                onDismiss()
            },
            onDismiss = { showRepeatTimes = false },
        )
    }
    val liveBroadcasts by playerConnection.liveBroadcasts.collectAsStateWithLifecycle()
    val isLive = mediaMetadata.id in liveBroadcasts
    val playerVolume = playerConnection.service.playerVolume.collectAsStateWithLifecycle()

    // Cast state for volume control - safely access castConnectionHandler to prevent crashes
    val castHandler =
        remember(playerConnection) {
            try {
                playerConnection.service.castConnectionHandler
            } catch (e: Exception) {
                null
            }
        }
    val isCasting by castHandler?.isCasting?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val castVolume by castHandler?.castVolume?.collectAsStateWithLifecycle() ?: remember { mutableFloatStateOf(1f) }
    val castDeviceName by castHandler?.castDeviceName?.collectAsStateWithLifecycle() ?: remember { mutableStateOf<String?>(null) }

    val varispeedMode by rememberPreference(VarispeedKey, defaultValue = false)

    val librarySong by database.song(mediaMetadata.id).collectAsStateWithLifecycle(initialValue = null)
    val coroutineScope = rememberCoroutineScope()

    val download by LocalDownloadUtil.current
        .getDownload(mediaMetadata.id)
        .collectAsStateWithLifecycle(initialValue = null)

    val isPinned by database.speedDialDao.isPinned(mediaMetadata.id).collectAsStateWithLifecycle(initialValue = false)

    val artists =
        remember(mediaMetadata.artists) {
            mediaMetadata.artists.filter { it.id != null }
        }

    var showChoosePlaylistDialog by rememberSaveable {
        mutableStateOf(false)
    }



    val systemEqLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    // Resolved once when the sheet opens; the sheet is short-lived enough that
    // watching for device changes while it is up would not earn its keep.
    var currentOutputName by remember { mutableStateOf<String?>(null) }
    var selectedOutputId by remember { mutableStateOf<Int?>(null) }
    var showAudioOutputDialog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        currentOutputName = withContext(Dispatchers.IO) { AudioOutput.currentDeviceName(context) }
    }

    if (showAudioOutputDialog) {
        AudioOutputDialog(
            currentDeviceId = selectedOutputId,
            onSelect = { device ->
                // ExoPlayer routes to this device until it disappears, at which
                // point the platform falls back on its own.
                playerConnection.player.setPreferredAudioDevice(device)
                com.blazify.music.utils.BugReport.chosenOutput = device?.let { com.blazify.music.utils.BugReport.describe(it) }
                com.blazify.music.utils.ProblemLog.note("Sound", "output picked in Voxify: " + (device?.let { com.blazify.music.utils.BugReport.describe(it) } ?: "automatic"))
                selectedOutputId = device?.id
                currentOutputName = device?.let { AudioOutput.nameFor(context, it) }
                    ?: AudioOutput.currentDeviceName(context)
            },
            onDismiss = { showAudioOutputDialog = false },
        )
    }

    AddToPlaylistDialog(
        isVisible = showChoosePlaylistDialog,
        onGetSong = { playlist ->
            database.withTransaction {
                insert(mediaMetadata)
            }
            coroutineScope.launch(Dispatchers.IO) {
                playlist.playlist.browseId?.let { YouTube.addToPlaylist(it, mediaMetadata.id) }
            }
            listOf(mediaMetadata.id)
        },
        onGetSongIds = { listOf(mediaMetadata.id) },
        onDismiss = {
            showChoosePlaylistDialog = false
        },
    )


    var showSelectArtistDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (showSelectArtistDialog) {
        ListDialog(
            onDismiss = { showSelectArtistDialog = false },
        ) {
            items(artists) { artist ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier =
                        Modifier
                            .fillParentMaxWidth()
                            .height(ListItemHeight)
                            .clickable {
                                navController.navigate("artist/${artist.id}")
                                showSelectArtistDialog = false
                                playerBottomSheetState.collapseSoft()
                                onDismiss()
                            }.padding(horizontal = 24.dp),
                ) {
                    Text(
                        text = artist.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    // 3D sound, last in this menu: the same choice as Settings › Player, one tap away while listening.
    val (spatialSound, onSpatialSoundChange) = com.blazify.music.utils.rememberEnumPreference(
        com.blazify.music.constants.SpatialSoundKey,
        defaultValue = com.blazify.music.eq.audio.SpatialSound.OFF,
    )

    var showPitchTempoDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (showPitchTempoDialog) {
        TempoPitchDialog(
            onDismiss = { showPitchTempoDialog = false },
        )
    }

    var showSpeedDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (showSpeedDialog) {
        SpeedDialog(
            onDismiss = { showSpeedDialog = false },
        )
    }

    if (isQueueTrigger != true) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 6.dp),
        ) {
            // Show Cast indicator when casting
            if (isCasting && castDeviceName != null) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.cast),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.casting_to, castDeviceName ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilledTonalButton(
                    onClick = {
                        navController.navigate("equalizer")
                        onDismiss()
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.equalizer),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("EQ", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                VolumeSlider(
                    value = if (isCasting) castVolume else playerVolume.value,
                    onValueChange = { volume ->
                        if (isCasting) {
                            castHandler?.setVolume(volume)
                        } else {
                            playerConnection.service.playerVolume.value = volume
                        }
                    },
                    modifier = Modifier.weight(1f),
                    accentColor = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    HorizontalDivider()

    Spacer(modifier = Modifier.height(12.dp))

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    LazyColumn(
        contentPadding =
            PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
            ),
    ) {
        item {
            val startingRadioText = stringResource(R.string.starting_radio)
            // What people reach for most, first, and the rest a swipe to the side. Download
            // outranks a radio station by a long way, and three fixed tiles could only hold
            // three of them with their labels crushed.
            NewActionRow(
                actions =
                    listOfNotNull(
                        NewAction(
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.queue_music),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            text = stringResource(R.string.add_to_queue),
                            enabled = !isLive,
                            onClick = {
                                onDismiss()
                                playerConnection.addToQueue(mediaMetadata.toMediaItem())
                            },
                        ),
                        NewAction(
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.playlist_add),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            text = stringResource(R.string.add_to_playlist),
                            onClick = { showChoosePlaylistDialog = true },
                            // There is nothing of a broadcast to keep for later.
                            enabled = !isLive,
                        ),
                        if (!isLocal) {
                            when (download?.state) {
                                Download.STATE_COMPLETED ->
                                    NewAction(
                                        icon = {
                                            Icon(
                                                painter = painterResource(R.drawable.offline),
                                                contentDescription = null,
                                                modifier = Modifier.size(32.dp),
                                                tint = BlazeThemeColor,
                                            )
                                        },
                                        text = stringResource(R.string.remove_download),
                                        onClick = {
                                            DownloadService.sendRemoveDownload(
                                                context,
                                                ExoDownloadService::class.java,
                                                mediaMetadata.id,
                                                false,
                                            )
                                        },
                                    )

                                Download.STATE_QUEUED, Download.STATE_DOWNLOADING ->
                                    NewAction(
                                        icon = {
                                            BlazeDownloadLoader(
                                                modifier = Modifier.size(28.dp),
                                                strokeWidth = 2.dp,
                                            )
                                        },
                                        text = stringResource(R.string.downloading),
                                        onClick = {
                                            DownloadService.sendRemoveDownload(
                                                context,
                                                ExoDownloadService::class.java,
                                                mediaMetadata.id,
                                                false,
                                            )
                                        },
                                    )

                                else ->
                                    NewAction(
                                        icon = {
                                            Icon(
                                                painter = painterResource(R.drawable.download),
                                                contentDescription = null,
                                                modifier = Modifier.size(32.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        },
                                        text = stringResource(R.string.action_download),
                                        // A broadcast never ends, so there is no file to keep.
                                        enabled = !isLive,
                                        onClick = {
                                            database.transaction {
                                                insert(mediaMetadata)
                                            }
                                            val downloadRequest =
                                                DownloadRequest
                                                    .Builder(mediaMetadata.id, mediaMetadata.id.toUri())
                                                    .setCustomCacheKey(mediaMetadata.id)
                                                    .setData(mediaMetadata.title.toByteArray())
                                                    .build()
                                            DownloadService.sendAddDownload(
                                                context,
                                                ExoDownloadService::class.java,
                                                downloadRequest,
                                                false,
                                            )
                                        },
                                    )
                            }
                        } else {
                            null
                        },
                        if (artists.isNotEmpty() && !isLocal) {
                            NewAction(
                                icon = {
                                    Icon(
                                        painter = painterResource(R.drawable.artist),
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                text = stringResource(R.string.view_artist),
                                onClick = {
                                    if (mediaMetadata.artists.size == 1) {
                                        navController.navigate("artist/${mediaMetadata.artists[0].id}")
                                        playerBottomSheetState.collapseSoft()
                                        onDismiss()
                                    } else {
                                        showSelectArtistDialog = true
                                    }
                                },
                            )
                        } else {
                            null
                        },
                        if (!isLocal) {
                            NewAction(
                                icon = {
                                    Icon(
                                        painter = painterResource(R.drawable.radio),
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                text = stringResource(R.string.start_radio),
                                onClick = {
                                    Toast.makeText(context, startingRadioText, Toast.LENGTH_SHORT).show()
                                    playerConnection.startRadioSeamlessly()
                                    onDismiss()
                                },
                            )
                        } else {
                            null
                        },
                    ),
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }

        item {
            // Check if this is a podcast episode (album ID doesn't start with MPREb_)
            val isPodcast = mediaMetadata.album?.let { !it.id.startsWith("MPREb_") } ?: false

            Material3MenuGroup(
                items =
                    buildList {
                        add(
                            Material3MenuItemData(
                                title = {
                                    Text(
                                        text = stringResource(
                                            if (isHidden) R.string.play_this_song_again else R.string.dont_play_this_song,
                                        ),
                                    )
                                },
                                description = {
                                    Text(
                                        text = stringResource(
                                            if (isHidden) R.string.play_this_song_again_hint else R.string.dont_play_this_song_hint,
                                        ),
                                    )
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(if (isHidden) R.drawable.play else R.drawable.hide_image),
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    val hiding = !isHidden
                                    setHiddenSongIds(
                                        if (hiding) hiddenSongIds + mediaMetadata.id else hiddenSongIds - mediaMetadata.id,
                                    )
                                    Toast.makeText(
                                        context,
                                        if (hiding) R.string.song_hidden else R.string.song_unhidden,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    onDismiss()
                                    // Hiding the song that is playing moves straight on to the next one.
                                    if (hiding && playerConnection.player.hasNextMediaItem()) {
                                        playerConnection.player.seekToNext()
                                    }
                                },
                            ),
                        )
                        add(
                            Material3MenuItemData(
                                title = { Text(text = stringResource(R.string.repeat_times)) },
                                description = {
                                    Text(
                                        text =
                                            if (repeatTimesLeft > 0) {
                                                stringResource(R.string.repeat_times_left, repeatTimesLeft)
                                            } else {
                                                stringResource(R.string.repeat_times_hint)
                                            },
                                    )
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(R.drawable.repeat_one),
                                        contentDescription = null,
                                    )
                                },
                                onClick = { showRepeatTimes = true },
                            ),
                        )
                        // Copy link came down from the tiles, where View artist now is.
                        if (!isLocal) {
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(R.string.copy_link)) },
                                    description = { Text(text = stringResource(R.string.copy_link_hint)) },
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.link),
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        val clipboard =
                                            context.getSystemService(
                                                android.content.Context.CLIPBOARD_SERVICE,
                                            ) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(
                                            android.content.ClipData.newPlainText(
                                                "Song Link",
                                                "https://music.youtube.com/watch?v=${mediaMetadata.id}",
                                            ),
                                        )
                                        Toast.makeText(context, R.string.link_copied, Toast.LENGTH_SHORT).show()
                                        onDismiss()
                                    },
                                ),
                            )
                        }
                        // The artist of the song playing, so a whole artist can go from here.
                        mediaMetadata.artists.firstOrNull()?.let { artist ->
                            add(blockArtistMenuItem(artist.id, artist.name, onDismiss))
                        }
                        if (mediaMetadata.album != null && !isLocal) {
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(if (isPodcast) R.string.view_podcast else R.string.view_album)) },
                                    description = {
                                        Text(
                                            text = mediaMetadata.album.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    icon = {
                                        Icon(
                                            painter = painterResource(if (isPodcast) R.drawable.sound_wave else R.drawable.album),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        if (isPodcast) {
                                            navController.navigate("online_podcast/${mediaMetadata.album.id}")
                                        } else {
                                            navController.navigate("album/${mediaMetadata.album.id}")
                                        }
                                        playerBottomSheetState.collapseSoft()
                                        onDismiss()
                                    },
                                ),
                            )
                        }
                        // Add to Library option
                        val isInLibrary = librarySong?.song?.inLibrary != null
                        add(
                            Material3MenuItemData(
                                title = {
                                    Text(
                                        text =
                                            stringResource(
                                                if (isInLibrary) {
                                                    R.string.remove_from_library
                                                } else {
                                                    R.string.add_to_library
                                                },
                                            ),
                                    )
                                },
                                description = {
                                    Text(
                                        text =
                                            stringResource(
                                                if (isInLibrary) {
                                                    R.string.remove_from_library_hint
                                                } else {
                                                    R.string.add_to_library_hint
                                                },
                                            ),
                                    )
                                },
                                icon = {
                                    Icon(
                                        painter =
                                            painterResource(
                                                if (isInLibrary) {
                                                    R.drawable.library_add_check
                                                } else {
                                                    R.drawable.library_add
                                                },
                                            ),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                                onClick = {
                                    playerConnection.toggleLibrary()
                                    onDismiss()
                                },
                            ),
                        )
                        add(
                            Material3MenuItemData(
                                title = {
                                    Text(
                                        text = if (isPinned) stringResource(R.string.unpin_from_speed_dial) else stringResource(R.string.pin_to_speed_dial),
                                    )
                                },
                                description = {
                                    Text(stringResource(if (isPinned) R.string.speed_dial_unpin_hint else R.string.speed_dial_pin_hint))
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_push_pin),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                                onClick = {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        if (isPinned) {
                                            database.speedDialDao.delete(mediaMetadata.id)
                                        } else {
                                            database.speedDialDao.insert(SpeedDialItem.fromYTItem(mediaMetadata.toYTItem()))
                                        }
                                    }
                                    onDismiss()
                                },
                            ),
                        )
                    },
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }


        item { Spacer(modifier = Modifier.height(12.dp)) }

        item {
            Material3MenuGroup(
                items =
                    buildList {
                        if (!isLocal) add(
                            Material3MenuItemData(
                                title = { Text(text = stringResource(R.string.details)) },
                                description = { Text(text = stringResource(R.string.details_desc)) },
                                icon = {
                                    Icon(
                                        painter = painterResource(R.drawable.info),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                },
                                onClick = {
                                    onShowDetailsDialog()
                                    onDismiss()
                                },
                            ),
                        )

                        if (isQueueTrigger != true) {
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(R.string.audio_output)) },
                                    description = {
                                        // Name the current route so the row says something
                                        // useful before it is even opened.
                                        Text(
                                            text = currentOutputName
                                                ?: stringResource(R.string.audio_output_desc),
                                        )
                                    },
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.bluetooth),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = { showAudioOutputDialog = true },
                                ),
                            )
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(R.string.equalizer)) },
                                    description = { Text(text = stringResource(R.string.equalizer_desc)) },
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.equalizer),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        navController.navigate("equalizer")
                                        onDismiss()
                                    },
                                ),
                            )
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(R.string.system_equalizer)) },
                                    description = { Text(text = stringResource(R.string.system_equalizer_desc)) },
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.graphic_eq),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        val audioSessionId = playerConnection.player.audioSessionId
                                        if (audioSessionId != C.AUDIO_SESSION_ID_UNSET && audioSessionId > 0) {
                                            val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
                                                putExtra(AudioEffect.EXTRA_AUDIO_SESSION, audioSessionId)
                                                putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
                                                putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
                                            }
                                            if (intent.resolveActivity(context.packageManager) != null) {
                                                systemEqLauncher.launch(intent)
                                            }
                                        }
                                        onDismiss()
                                    },
                                ),
                            )
                            add(
                                Material3MenuItemData(
                                    title = { Text(text = stringResource(R.string.advanced)) },
                                    description = { Text(text = stringResource(R.string.advanced_desc)) },
                                    icon = {
                                        Icon(
                                            painter = painterResource(R.drawable.tune),
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        if (!varispeedMode) showPitchTempoDialog = true
                                        else showSpeedDialog = true
                                    },
                                ),
                            )
                        }
                    },
            )
        }

        // Last, as few people use it: switched right here, one tap, with no list to open.
        if (isQueueTrigger != true) {
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {
                SpatialSoundSwitch(
                    current = spatialSound,
                    onChange = onSpatialSoundChange,
                )
            }
        }
    }
}

/**
 * 3D sound's three modes side by side, each with its own picture: a speaker either side of the
 * head (off), speakers all round it (surround), the song travelling round it (8D). The line below
 * says what the chosen one does.
 */
@Composable
private fun SpatialSoundSwitch(
    current: com.blazify.music.eq.audio.SpatialSound,
    onChange: (com.blazify.music.eq.audio.SpatialSound) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = colors.surfaceVariant.copy(alpha = 0.3f)),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.spatial_sound),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.headphones_small),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.spatial_sound_headphones),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // The highlight slides to the chosen mode, and that mode's picture moves once: 8D
            // turns a full circle round the head, the others give a small spring. The moving
            // values are read only while laying out and drawing, so nothing recomposes per frame.
            val modes = com.blazify.music.eq.audio.SpatialSound.entries
            val chosenIndex by animateFloatAsState(
                targetValue = modes.indexOf(current).toFloat(),
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "spatialSlide",
            )
            BoxWithConstraints(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                        .padding(5.dp),
            ) {
                val gap = 6.dp
                val segment = (maxWidth - gap * (modes.size - 1)) / modes.size
                Box(
                    modifier =
                        Modifier
                            .offset { IntOffset(((segment + gap) * chosenIndex).roundToPx(), 0) }
                            .width(segment)
                            .height(64.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                            .background(colors.primary),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    modes.forEach { sound ->
                        SpatialSoundChoice(
                            sound = sound,
                            selected = sound == current,
                            onClick = { onChange(sound) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text =
                    stringResource(
                        when (current) {
                            com.blazify.music.eq.audio.SpatialSound.OFF -> R.string.spatial_sound_hint_off
                            com.blazify.music.eq.audio.SpatialSound.SURROUND -> R.string.spatial_sound_hint_surround
                            com.blazify.music.eq.audio.SpatialSound.ORBIT -> R.string.spatial_sound_hint_orbit
                        },
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

/** One mode in the 3D sound switch; its picture moves once when it becomes the chosen one. */
@Composable
private fun SpatialSoundChoice(
    sound: com.blazify.music.eq.audio.SpatialSound,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val ink by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        animationSpec = tween(220),
        label = "spatialInk",
    )
    val turn = remember { Animatable(0f) }
    val size = remember { Animatable(1f) }
    // Only a change moves it: opening the menu shows the chosen mode standing still.
    var wasSelected by remember { mutableStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected && !wasSelected) {
            if (sound == com.blazify.music.eq.audio.SpatialSound.ORBIT) {
                launch {
                    turn.snapTo(0f)
                    turn.animateTo(360f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
                    turn.snapTo(0f)
                }
            }
            size.snapTo(if (sound == com.blazify.music.eq.audio.SpatialSound.OFF) 0.85f else 0.7f)
            size.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
        }
        wasSelected = selected
    }
    Column(
        modifier =
            modifier
                .height(64.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(spatialSoundIcon(sound)),
            contentDescription = null,
            tint = ink,
            modifier =
                Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        rotationZ = turn.value
                        scaleX = size.value
                        scaleY = size.value
                    },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(spatialSoundLabel(sound)),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = ink,
            maxLines = 1,
        )
    }
}

private fun spatialSoundIcon(sound: com.blazify.music.eq.audio.SpatialSound) =
    when (sound) {
        com.blazify.music.eq.audio.SpatialSound.OFF -> R.drawable.spatial_off
        com.blazify.music.eq.audio.SpatialSound.SURROUND -> R.drawable.spatial_surround
        com.blazify.music.eq.audio.SpatialSound.ORBIT -> R.drawable.spatial_orbit
    }

private fun spatialSoundLabel(sound: com.blazify.music.eq.audio.SpatialSound) =
    when (sound) {
        com.blazify.music.eq.audio.SpatialSound.OFF -> R.string.spatial_sound_off
        com.blazify.music.eq.audio.SpatialSound.SURROUND -> R.string.spatial_sound_surround
        com.blazify.music.eq.audio.SpatialSound.ORBIT -> R.string.spatial_sound_orbit
    }

@Composable
fun TempoPitchDialog(onDismiss: () -> Unit) {
    val playerConnection = LocalPlayerConnection.current ?: return
    var tempo by remember {
        mutableFloatStateOf(playerConnection.player.playbackParameters.speed)
    }
    var transposeValue by remember {
        mutableIntStateOf(round(12 * log2(playerConnection.player.playbackParameters.pitch)).toInt())
    }
    val updatePlaybackParameters = {
        playerConnection.player.playbackParameters =
            PlaybackParameters(tempo, 2f.pow(transposeValue.toFloat() / 12))
    }

    AlertDialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.tempo_and_pitch))
        },
        dismissButton = {
            TextButton(
                onClick = {
                    tempo = 1f
                    transposeValue = 0
                    updatePlaybackParameters()
                },
            ) {
                Text(stringResource(R.string.reset))
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        text = {
            Column {
                    ValueAdjuster(
                        icon = R.drawable.speed,
                        currentValue = tempo,
                        values = (0..35).map { round((0.25f + it * 0.05f) * 100) / 100 },
                        onValueUpdate = {
                            tempo = it
                            updatePlaybackParameters()
                        },
                        valueText = { "x$it" },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                    if (playerConnection.player.currentMetadata?.isEpisode == true) {
                        Text(
                            text = stringResource(R.string.podcast_speed_remembered),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                

                ValueAdjuster(
                    icon = R.drawable.discover_tune,
                    currentValue = transposeValue,
                    values = (-12..12).toList(),
                    onValueUpdate = {
                        transposeValue = it
                        updatePlaybackParameters()
                    },
                    valueText = { "${if (it > 0) "+" else ""}$it" },
                )
            }
        },
    )
}

@Composable
fun SpeedDialog(onDismiss: () -> Unit) {
    val playerConnection = LocalPlayerConnection.current ?: return
    var speed by remember {
        mutableFloatStateOf(playerConnection.player.playbackParameters.speed)
    }
    val updatePlaybackParameters = {
        playerConnection.player.playbackParameters =
            PlaybackParameters(speed, speed)
    }

    AlertDialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.speed))
        },
        dismissButton = {
            TextButton(
                onClick = {
                    speed = 1f
                    updatePlaybackParameters()
                },
            ) {
                Text(stringResource(R.string.reset))
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        text = {
            Column {
                ValueAdjuster(
                    icon = R.drawable.speed,
                    currentValue = speed,
                    values = (0..35).map { round((0.25f + it * 0.05f) * 100) / 100 },
                    onValueUpdate = {
                        speed = it
                        updatePlaybackParameters()
                    },
                    valueText = { "x$it" },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                if (playerConnection.player.currentMetadata?.isEpisode == true) {
                    Text(
                        text = stringResource(R.string.podcast_speed_remembered),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}
@Composable
fun <T> ValueAdjuster(
    @DrawableRes icon: Int,
    currentValue: T,
    values: List<T>,
    onValueUpdate: (T) -> Unit,
    valueText: (T) -> String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
        )

        IconButton(
            enabled = currentValue != values.first(),
            onClick = {
                onValueUpdate(values[values.indexOf(currentValue) - 1])
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.remove),
                contentDescription = null,
            )
        }

        Text(
            text = valueText(currentValue),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(80.dp),
        )

        IconButton(
            enabled = currentValue != values.last(),
            onClick = {
                onValueUpdate(values[values.indexOf(currentValue) + 1])
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = null,
            )
        }
    }
}

/**
 * How many more times to hear this one.
 *
 * A handful of counts rather than a number to type: nobody sets a song to repeat forty-three
 * times, and the queue is one tap away from carrying on.
 */
@Composable
private fun RepeatTimesDialog(
    timesLeft: Int,
    onChoose: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    DefaultDialog(
        onDismiss = onDismiss,
        icon = { Icon(painterResource(R.drawable.repeat_one), contentDescription = null) },
        title = { Text(stringResource(R.string.repeat_times_choose)) },
        buttons = {
            if (timesLeft > 0) {
                TextButton(onClick = { onChoose(0) }) { Text(stringResource(R.string.repeat_times_stop)) }
            }
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    ) {
        Column(Modifier.fillMaxWidth()) {
            listOf(1, 2, 3, 5, 10).forEach { times ->
                Text(
                    text = pluralStringResource(R.plurals.repeat_times_count, times, times),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChoose(times) }
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                )
            }
        }
    }
}
