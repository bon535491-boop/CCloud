package com.musictime.app.ui

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.IntentSender
import android.database.ContentObserver
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.widget.Toast
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.musictime.app.data.MusicRepository
import com.musictime.app.data.Playlist
import com.musictime.app.data.SongOverride
import com.musictime.app.data.Prefs
import com.musictime.app.data.Song
import com.musictime.app.player.PlaybackService
import com.musictime.app.player.PlayerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.concurrent.Executor
import kotlin.random.Random

private enum class Section(val label: String, val icon: ImageVector) {
    HOME("خانه", Icons.Filled.Home),
    LIBRARY("کتابخانه", Icons.Filled.LibraryMusic),
    SETTINGS("تنظیمات", Icons.Filled.Settings)
}

private enum class LibraryTab(val label: String) {
    SONGS("آهنگ‌ها"),
    ALBUMS("آلبوم‌ها"),
    ARTISTS("هنرمندان"),
    PLAYLISTS("پلی‌لیست‌ها"),
    GENRES("ژانرها"),
    FOLDERS("پوشه‌ها"),
    FAVORITES("علاقه‌مندی‌ها")
}

private enum class Overlay { NONE, EQUALIZER, STATS, LYRICS, QUEUE }

private data class DetailState(
    val title: String,
    val songs: List<Song>,
    val headerSong: Song? = null,
    val playlistName: String? = null
)

@Composable
fun MusicApp(
    openNowPlayingRequest: Boolean = false,
    onOpenNowPlayingConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }
    var favorites by remember { mutableStateOf(prefs.favorites()) }
    var playlists by remember { mutableStateOf(prefs.playlists()) }
    var playEvents by remember { mutableStateOf(prefs.playEvents()) }
    val playerState = remember { PlayerState() }

    val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result[audioPermission] == true ||
            ContextCompat.checkSelfPermission(context, audioPermission) ==
            PackageManager.PERMISSION_GRANTED
    }
    fun requestPermissions() {
        val permissions = mutableListOf(audioPermission)
        if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        if (Build.VERSION.SDK_INT <= 28) {
            permissions += Manifest.permission.WRITE_EXTERNAL_STORAGE
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }
    LaunchedEffect(Unit) {
        if (!hasPermission) requestPermissions()
    }

    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                runCatching { future.get() }.getOrNull()?.let { playerState.attach(it) }
            },
            Executor { command -> command.run() }
        )
        onDispose {
            playerState.detach()
            MediaController.releaseFuture(future)
        }
    }

    LaunchedEffect(playerState.player) {
        while (true) {
            playerState.refresh()
            delay(500)
        }
    }

    var rawSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var overrides by remember { mutableStateOf(prefs.overrides()) }
    var loading by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(hasPermission, reloadKey) {
        if (hasPermission) {
            loading = true
            rawSongs = withContext(Dispatchers.IO) { MusicRepository.loadSongs(context) }
            loading = false
        }
    }
    // Apply in-app edits (custom name/artist/cover) everywhere.
    val songs = remember(rawSongs, overrides) {
        rawSongs.map { song ->
            val override = overrides[song.id] ?: return@map song
            song.copy(
                title = override.title ?: song.title,
                artist = override.artist ?: song.artist,
                customArtworkUri = override.coverPath?.let { Uri.fromFile(File(it)) }
            )
        }
    }

    // New downloads appear automatically: watch MediaStore + refresh on resume.
    var lastScanMs by remember { mutableStateOf(0L) }
    fun scanDownloadFolders() {
        val now = System.currentTimeMillis()
        if (now - lastScanMs < 30_000L) return
        lastScanMs = now
        val audioExtensions = setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "amr")
        Thread {
            val paths = mutableListOf<String>()
            listOf(
                Environment.DIRECTORY_DOWNLOADS,
                Environment.DIRECTORY_MUSIC
            ).forEach { dirName ->
                runCatching {
                    Environment.getExternalStoragePublicDirectory(dirName)
                        ?.walkTopDown()
                        ?.maxDepth(3)
                        ?.filter { it.isFile && it.extension.lowercase() in audioExtensions }
                        ?.take(500)
                        ?.forEach { paths += it.absolutePath }
                }
            }
            if (paths.isNotEmpty()) {
                MediaScannerConnection.scanFile(
                    context,
                    paths.toTypedArray(),
                    null
                ) { _, _ -> }
            }
        }.start()
    }
    DisposableEffect(hasPermission) {
        if (!hasPermission) {
            onDispose { }
        } else {
            val handler = Handler(Looper.getMainLooper())
            val reloadRunnable = Runnable { reloadKey++ }
            val observer = object : ContentObserver(handler) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    handler.removeCallbacks(reloadRunnable)
                    handler.postDelayed(reloadRunnable, 800L)
                }
            }
            context.contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                true,
                observer
            )
            onDispose {
                handler.removeCallbacks(reloadRunnable)
                context.contentResolver.unregisterContentObserver(observer)
            }
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, hasPermission) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && hasPermission) {
                scanDownloadFolders()
                reloadKey++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var section by remember { mutableStateOf(Section.HOME) }
    var libraryTab by remember { mutableStateOf(LibraryTab.SONGS) }
    var detail by remember { mutableStateOf<DetailState?>(null) }
    var overlay by remember { mutableStateOf(Overlay.NONE) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var addToPlaylistSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var lastRecordedId by remember { mutableStateOf<Long?>(null) }
    var editSong by remember { mutableStateOf<Song?>(null) }
    var deleteSong by remember { mutableStateOf<Song?>(null) }
    var pendingDeleteSong by remember { mutableStateOf<Song?>(null) }

    val currentSong = songs.firstOrNull { it.id == playerState.currentSongId }

    LaunchedEffect(playerState.currentSongId, playerState.isPlaying) {
        val id = playerState.currentSongId
        if (playerState.isPlaying && id != null && id != lastRecordedId) {
            lastRecordedId = id
            prefs.recordPlay(id)
            playEvents = prefs.playEvents()
        }
        if (!playerState.isPlaying && id == null) lastRecordedId = null
    }

    // Notification tap: open Now Playing once a song is loaded.
    LaunchedEffect(openNowPlayingRequest, currentSong?.id) {
        if (openNowPlayingRequest && currentSong != null) {
            showNowPlaying = true
            onOpenNowPlayingConsumed()
        }
    }
    LaunchedEffect(openNowPlayingRequest) {
        if (openNowPlayingRequest) {
            delay(2_000L)
            if (playerState.currentSongId == null) onOpenNowPlayingConsumed()
        }
    }

    fun afterSongDeleted(song: Song) {
        rawSongs = rawSongs.filter { it.id != song.id }
        if (song.id in favorites) {
            favorites = favorites - song.id
            prefs.saveFavorites(favorites)
        }
        if (playlists.any { song.id in it.songIds }) {
            val updated = playlists.map { it.copy(songIds = it.songIds - song.id) }
            playlists = updated
            prefs.savePlaylists(updated)
        }
        overrides[song.id]?.coverPath?.let { path ->
            runCatching { File(path).delete() }
        }
        prefs.saveOverride(song.id, null)
        overrides = prefs.overrides()
        playerState.removeSong(song.id)
        Toast.makeText(context, "آهنگ حذف شد", Toast.LENGTH_SHORT).show()
    }

    val deleteConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val song = pendingDeleteSong
        pendingDeleteSong = null
        if (song != null && result.resultCode == Activity.RESULT_OK) {
            afterSongDeleted(song)
        }
    }

    fun performDelete(song: Song) {
        when {
            Build.VERSION.SDK_INT >= 30 -> {
                val pendingIntent = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    listOf(song.uri)
                )
                pendingDeleteSong = song
                deleteConsentLauncher.launch(
                    IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                )
            }
            Build.VERSION.SDK_INT == 29 -> {
                try {
                    val deleted = context.contentResolver.delete(song.uri, null, null)
                    if (deleted > 0) afterSongDeleted(song)
                } catch (e: android.app.RecoverableSecurityException) {
                    pendingDeleteSong = song
                    deleteConsentLauncher.launch(
                        IntentSenderRequest.Builder(
                            e.userAction.actionIntent.intentSender
                        ).build()
                    )
                }
            }
            else -> {
                runCatching {
                    context.contentResolver.delete(song.uri, null, null)
                }.onSuccess { deleted ->
                    if (deleted > 0) afterSongDeleted(song)
                }
            }
        }
    }

    fun toggleFavorite(song: Song) {
        favorites = if (song.id in favorites) favorites - song.id else favorites + song.id
        prefs.saveFavorites(favorites)
    }

    fun savePlaylists(updated: List<Playlist>) {
        playlists = updated
        prefs.savePlaylists(updated)
    }

    val dailyMix = remember(songs) {
        if (songs.isEmpty()) {
            emptyList()
        } else {
            val cal = Calendar.getInstance()
            val seed = cal.get(Calendar.YEAR) * 1000L + cal.get(Calendar.DAY_OF_YEAR)
            songs.shuffled(Random(seed)).take(30)
        }
    }

    MusicTimeTheme(mode = themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!hasPermission) {
                        PermissionScreen(onRequest = { requestPermissions() })
                    } else {
                        Scaffold(
                            bottomBar = {
                                Column {
                                    if (currentSong != null && !showNowPlaying) {
                                        MiniPlayer(
                                            song = currentSong,
                                            playerState = playerState,
                                            onClick = { showNowPlaying = true }
                                        )
                                    }
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        Section.entries.forEach { item ->
                                            NavigationBarItem(
                                                selected = section == item && detail == null,
                                                onClick = {
                                                    section = item
                                                    detail = null
                                                    overlay = Overlay.NONE
                                                },
                                                icon = {
                                                    Icon(item.icon, contentDescription = item.label)
                                                },
                                                label = {
                                                    Text(item.label, fontWeight = FontWeight.Bold)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        ) { padding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                                    .statusBarsPadding()
                            ) {
                                when {
                                    overlay == Overlay.EQUALIZER -> {
                                        BackHandler { overlay = Overlay.NONE }
                                        EqualizerScreen(onBack = { overlay = Overlay.NONE })
                                    }
                                    overlay == Overlay.STATS -> {
                                        BackHandler { overlay = Overlay.NONE }
                                        StatsScreen(
                                            songs = songs,
                                            events = playEvents,
                                            onBack = { overlay = Overlay.NONE },
                                            onPlaySong = { song ->
                                                playerState.playQueue(listOf(song), 0)
                                            }
                                        )
                                    }
                                    overlay == Overlay.QUEUE -> {
                                        BackHandler { overlay = Overlay.NONE }
                                        QueueScreen(
                                            songs = playerState.queueSongIds.mapNotNull { id ->
                                                songs.firstOrNull { it.id == id }
                                            },
                                            playerState = playerState,
                                            favorites = favorites,
                                            onBack = { overlay = Overlay.NONE },
                                            onToggleFavorite = { toggleFavorite(it) },
                                            onAddToPlaylist = { addToPlaylistSong = it },
                                            onEditSong = { editSong = it },
                                            onDeleteSong = { deleteSong = it }
                                        )
                                    }
                                    detail != null -> {
                                        val currentDetail = detail!!
                                        BackHandler { detail = null }
                                        val detailSongs = if (currentDetail.playlistName != null) {
                                            val ids = playlists
                                                .firstOrNull { it.name == currentDetail.playlistName }
                                                ?.songIds ?: emptyList()
                                            ids.mapNotNull { id ->
                                                songs.firstOrNull { it.id == id }
                                            }
                                        } else {
                                            currentDetail.songs.mapNotNull { detailSong ->
                                                songs.firstOrNull { it.id == detailSong.id }
                                            }
                                        }
                                        DetailScreen(
                                            title = currentDetail.title,
                                            songs = detailSongs,
                                            favorites = favorites,
                                            playerState = playerState,
                                            onBack = { detail = null },
                                            onToggleFavorite = { toggleFavorite(it) },
                                            onAddToPlaylist = { addToPlaylistSong = it },
                                            onEditSong = { editSong = it },
                                            onDeleteSong = { deleteSong = it },
                                            headerSong = currentDetail.headerSong?.let { header ->
                                                songs.firstOrNull { it.id == header.id } ?: header
                                            },
                                            onDeletePlaylist = currentDetail.playlistName?.let { name ->
                                                {
                                                    savePlaylists(
                                                        playlists.filter { it.name != name }
                                                    )
                                                    detail = null
                                                }
                                            },
                                            onRemoveFromPlaylist = currentDetail.playlistName?.let { name ->
                                                { song: Song ->
                                                    savePlaylists(
                                                        playlists.map { playlist ->
                                                            if (playlist.name == name) {
                                                                playlist.copy(
                                                                    songIds = playlist.songIds - song.id
                                                                )
                                                            } else {
                                                                playlist
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    loading && songs.isEmpty() -> LoadingState()
                                    section == Section.HOME -> HomeScreen(
                                        songs = songs,
                                        dailyMix = dailyMix,
                                        favorites = favorites,
                                        playerState = playerState,
                                        onToggleFavorite = { toggleFavorite(it) },
                                        onAddToPlaylist = { addToPlaylistSong = it },
                                        onEditSong = { editSong = it },
                                        onDeleteSong = { deleteSong = it },
                                        onOpenDailyMix = {
                                            detail = DetailState("میکس روزانه", dailyMix)
                                        },
                                        onOpenLibrary = { section = Section.LIBRARY }
                                    )
                                    section == Section.LIBRARY -> LibraryScreen(
                                        songs = songs,
                                        tab = libraryTab,
                                        onTabChange = { libraryTab = it },
                                        favorites = favorites,
                                        playlists = playlists,
                                        playerState = playerState,
                                        onToggleFavorite = { toggleFavorite(it) },
                                        onAddToPlaylist = { addToPlaylistSong = it },
                                        onEditSong = { editSong = it },
                                        onDeleteSong = { deleteSong = it },
                                        onOpenDetail = { detail = it },
                                        onCreatePlaylist = { showCreatePlaylist = true },
                                        onOpenSettings = { section = Section.SETTINGS }
                                    )
                                    section == Section.SETTINGS -> SettingsScreen(
                                        themeMode = themeMode,
                                        onThemeChange = {
                                            themeMode = it
                                            prefs.themeMode = it
                                        },
                                        songCount = songs.size,
                                        onReloadLibrary = { reloadKey++ },
                                        onOpenEqualizer = { overlay = Overlay.EQUALIZER },
                                        onOpenStats = { overlay = Overlay.STATS }
                                    )
                                }
                            }
                        }
                    }

                    if (showNowPlaying && currentSong != null) {
                        BackHandler { showNowPlaying = false }
                        NowPlayingScreen(
                            song = currentSong,
                            playerState = playerState,
                            isFavorite = currentSong.id in favorites,
                            onToggleFavorite = { toggleFavorite(currentSong) },
                            onClose = { showNowPlaying = false },
                            onOpenLyrics = { overlay = Overlay.LYRICS },
                            onOpenQueue = {
                                showNowPlaying = false
                                overlay = Overlay.QUEUE
                            }
                        )
                    }
                    if (overlay == Overlay.LYRICS && currentSong != null) {
                        BackHandler { overlay = Overlay.NONE }
                        Box(modifier = Modifier.statusBarsPadding()) {
                            LyricsScreen(
                                song = currentSong,
                                onBack = { overlay = Overlay.NONE }
                            )
                        }
                    }
                }

                editSong?.let { song ->
                    EditSongDialog(
                        song = song,
                        original = rawSongs.firstOrNull { it.id == song.id } ?: song,
                        existingOverride = overrides[song.id],
                        onDismiss = { editSong = null },
                        onSave = { override ->
                            prefs.saveOverride(song.id, override)
                            overrides = prefs.overrides()
                            val originalSong =
                                rawSongs.firstOrNull { it.id == song.id } ?: song
                            val updated = originalSong
                                .copy(
                                    title = override?.title ?: originalSong.title,
                                    artist = override?.artist ?: originalSong.artist,
                                    customArtworkUri = override?.coverPath
                                        ?.let { Uri.fromFile(File(it)) }
                                )
                            playerState.updateSongMetadata(updated)
                            editSong = null
                            Toast.makeText(
                                context,
                                "تغییرات آهنگ ذخیره شد",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
                deleteSong?.let { song ->
                    AlertDialog(
                        onDismissRequest = { deleteSong = null },
                        title = { Text("حذف آهنگ", fontWeight = FontWeight.Bold) },
                        text = {
                            Text(
                                "«${song.title}» از گوشی حذف شود؟\nاین کار قابل برگشت نیست."
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    deleteSong = null
                                    performDelete(song)
                                },
                                colors = androidx.compose.material3.ButtonDefaults
                                    .buttonColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.error
                                    )
                            ) { Text("حذف کن") }
                        },
                        dismissButton = {
                            TextButton(onClick = { deleteSong = null }) {
                                Text("لغو")
                            }
                        }
                    )
                }

                addToPlaylistSong?.let { song ->
                    AddToPlaylistDialog(
                        song = song,
                        playlists = playlists,
                        onDismiss = { addToPlaylistSong = null },
                        onToggleInPlaylist = { playlist ->
                            savePlaylists(
                                playlists.map { item ->
                                    if (item.name == playlist.name) {
                                        item.copy(
                                            songIds = if (song.id in item.songIds) {
                                                item.songIds - song.id
                                            } else {
                                                item.songIds + song.id
                                            }
                                        )
                                    } else {
                                        item
                                    }
                                }
                            )
                        },
                        onCreatePlaylist = { name ->
                            if (name.isNotBlank() && playlists.none { it.name == name }) {
                                savePlaylists(playlists + Playlist(name, listOf(song.id)))
                            }
                            addToPlaylistSong = null
                        }
                    )
                }
                if (showCreatePlaylist) {
                    CreatePlaylistDialog(
                        onDismiss = { showCreatePlaylist = false },
                        onCreate = { name ->
                            if (name.isNotBlank() && playlists.none { it.name == name }) {
                                savePlaylists(playlists + Playlist(name, emptyList()))
                            }
                            showCreatePlaylist = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    songs: List<Song>,
    dailyMix: List<Song>,
    favorites: Set<Long>,
    playerState: PlayerState,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onOpenDailyMix: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    if (songs.isEmpty()) {
        EmptyState(
            icon = Icons.Filled.Headphones,
            title = "آهنگی پیدا نشد",
            message = "در حافظه گوشی شما فایل موسیقی‌ای پیدا نشد.\nچند آهنگ به گوشی اضافه کنید و برنامه را دوباره باز کنید."
        )
        return
    }
    val collage = remember(songs) { songs.shuffled(Random(42)).take(6) }
    val newest = remember(songs) { songs.sortedByDescending { it.dateAddedSec }.take(5) }
    val favoriteSongs = songs.filter { it.id in favorites }.take(3)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "میکس\nشما",
                    style = MaterialTheme.typography.displayMedium.copy(lineHeight = 52.sp),
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Pastel.Pink)
                        .clickable { playerState.playShuffled(songs) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Shuffle,
                        contentDescription = "پخش تصادفی همه آهنگ‌ها",
                        tint = Pastel.Navy,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
        item {
            // Tilted masonry-style artwork collage.
            val heights = listOf(190, 130, 150, 210, 140, 170)
            val rotations = listOf(-3f, 2f, 2.5f, -2f, -2.5f, 3f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (column in 0..2) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (row in 0..1) {
                            val index = column * 2 + row
                            val song = collage.getOrNull(index)
                            if (song != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(heights[index].dp)
                                        .graphicsLayer { rotationZ = rotations[index] }
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Pastel.forIndex(index))
                                        .clickable {
                                            playerState.playQueue(
                                                songs,
                                                songs.indexOf(song).coerceAtLeast(0)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = Pastel.Navy.copy(alpha = 0.45f),
                                        modifier = Modifier.size(44.dp)
                                    )
                                    AsyncImage(
                                        model = song.artworkUri,
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenDailyMix),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CollageArtwork(songs = dailyMix, size = 96.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "میکس روزانه",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "${faNumber(dailyMix.size)} آهنگ • ${formatTotalDuration(dailyMix)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "هر روز یک ترکیب تازه از آهنگ‌های شما",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    PlayShuffleButtons(
                        onPlay = { playerState.playQueue(dailyMix, 0) },
                        onShuffle = { playerState.playShuffled(dailyMix) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "تازه‌ترین آهنگ‌ها",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "همه کتابخانه",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenLibrary)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        itemsIndexed(newest, key = { _, song -> song.id }) { _, song ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SongCard(
                    song = song,
                    isCurrent = song.id == playerState.currentSongId,
                    isPlaying = playerState.isPlaying && song.id == playerState.currentSongId,
                    isFavorite = song.id in favorites,
                    onClick = {
                        playerState.playQueue(songs, songs.indexOf(song).coerceAtLeast(0))
                    },
                    onToggleFavorite = { onToggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onEditSong = { onEditSong(song) },
                    onDeleteSong = { onDeleteSong(song) }
                )
            }
        }
        if (favoriteSongs.isNotEmpty()) {
            item {
                Text(
                    "علاقه‌مندی‌های شما",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            itemsIndexed(favoriteSongs, key = { _, song -> "fav-${song.id}" }) { _, song ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SongCard(
                        song = song,
                        isCurrent = song.id == playerState.currentSongId,
                        isPlaying = playerState.isPlaying && song.id == playerState.currentSongId,
                        isFavorite = true,
                        onClick = {
                            playerState.playQueue(
                                songs.filter { it.id in favorites },
                                songs.filter { it.id in favorites }.indexOf(song)
                                    .coerceAtLeast(0)
                            )
                        },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        onEditSong = { onEditSong(song) },
                        onDeleteSong = { onDeleteSong(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    songs: List<Song>,
    tab: LibraryTab,
    onTabChange: (LibraryTab) -> Unit,
    favorites: Set<Long>,
    playlists: List<Playlist>,
    playerState: PlayerState,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: (Song) -> Unit,
    onDeleteSong: (Song) -> Unit,
    onOpenDetail: (DetailState) -> Unit,
    onCreatePlaylist: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var sortMode by remember { mutableIntStateOf(0) } // 0 title, 1 newest, 2 artist
    val sortLabels = listOf("نام", "تازه‌ترین", "هنرمند")

    val filteredSongs = remember(songs, query) {
        if (query.isBlank()) {
            songs
        } else {
            songs.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
            }
        }
    }
    val sortedSongs = remember(filteredSongs, sortMode) {
        when (sortMode) {
            1 -> filteredSongs.sortedByDescending { it.dateAddedSec }
            2 -> filteredSongs.sortedWith(
                compareBy({ it.artist.lowercase() }, { it.title.lowercase() })
            )
            else -> filteredSongs.sortedBy { it.title.lowercase() }
        }
    }

    // One single scrolling list: header, search, chips and content scroll together.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "library-header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "کتابخانه",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "تنظیمات",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        item(key = "library-search") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 18.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("جستجو در کتابخانه…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
        item(key = "library-chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(LibraryTab.entries) { item ->
                    PillChip(
                        label = item.label,
                        selected = tab == item,
                        onClick = { onTabChange(item) }
                    )
                }
            }
        }

        when (tab) {
            LibraryTab.SONGS -> {
                item(key = "songs-controls") {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Pastel.Pink)
                                .clickable { playerState.playShuffled(sortedSongs) }
                                .padding(horizontal = 22.dp, vertical = 13.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Shuffle,
                                    contentDescription = null,
                                    tint = Pastel.Navy
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "تصادفی",
                                    fontWeight = FontWeight.Bold,
                                    color = Pastel.Navy
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { sortMode = (sortMode + 1) % 3 }
                                .padding(horizontal = 18.dp, vertical = 13.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Sort,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(sortLabels[sortMode], fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${faNumber(sortedSongs.size)} آهنگ",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (sortedSongs.isEmpty()) {
                    item(key = "songs-empty") {
                        LibraryEmpty(
                            Icons.Filled.MusicNote,
                            if (songs.isEmpty()) {
                                "آهنگی روی گوشی پیدا نشد."
                            } else {
                                "برای «$query» چیزی پیدا نشد."
                            }
                        )
                    }
                } else {
                    itemsIndexed(sortedSongs, key = { _, song -> "song-${song.id}" }) { index, song ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SongCard(
                                song = song,
                                isCurrent = song.id == playerState.currentSongId,
                                isPlaying = playerState.isPlaying &&
                                    song.id == playerState.currentSongId,
                                isFavorite = song.id in favorites,
                                onClick = { playerState.playQueue(sortedSongs, index) },
                                onToggleFavorite = { onToggleFavorite(song) },
                                onAddToPlaylist = { onAddToPlaylist(song) },
                                onEditSong = { onEditSong(song) },
                                onDeleteSong = { onDeleteSong(song) }
                            )
                        }
                    }
                }
            }
            LibraryTab.FAVORITES -> {
                val favoriteSongs = sortedSongs.filter { it.id in favorites }
                if (favoriteSongs.isEmpty()) {
                    item(key = "favorites-empty") {
                        LibraryEmpty(
                            Icons.Filled.Favorite,
                            "هنوز آهنگی را به علاقه‌مندی‌ها اضافه نکرده‌اید.\n" +
                                "از منوی ⋮ کنار هر آهنگ آن را اضافه کنید."
                        )
                    }
                } else {
                    itemsIndexed(
                        favoriteSongs,
                        key = { _, song -> "fav-${song.id}" }
                    ) { index, song ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SongCard(
                                song = song,
                                isCurrent = song.id == playerState.currentSongId,
                                isPlaying = playerState.isPlaying &&
                                    song.id == playerState.currentSongId,
                                isFavorite = true,
                                onClick = { playerState.playQueue(favoriteSongs, index) },
                                onToggleFavorite = { onToggleFavorite(song) },
                                onAddToPlaylist = { onAddToPlaylist(song) },
                                onEditSong = { onEditSong(song) },
                                onDeleteSong = { onDeleteSong(song) }
                            )
                        }
                    }
                }
            }
            LibraryTab.ALBUMS -> {
                val albums = groupSongs(filteredSongs) { it.album }
                if (albums.isEmpty()) {
                    item(key = "albums-empty") {
                        LibraryEmpty(Icons.Filled.Album, "آهنگی روی گوشی پیدا نشد.")
                    }
                } else {
                    items(
                        albums.chunked(2),
                        key = { row -> "album-row-" + row.joinToString("-") { it.first } }
                    ) { row ->
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            row.forEach { (album, albumSongs) ->
                                Box(modifier = Modifier.weight(1f)) {
                                    AlbumCard(album, albumSongs) {
                                        onOpenDetail(
                                            DetailState(
                                                album,
                                                albumSongs,
                                                headerSong = albumSongs.firstOrNull()
                                            )
                                        )
                                    }
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            LibraryTab.GENRES -> {
                val genres = groupSongs(filteredSongs) { it.genre }
                if (genres.isEmpty()) {
                    item(key = "genres-empty") {
                        LibraryEmpty(Icons.Filled.MusicNote, "آهنگی روی گوشی پیدا نشد.")
                    }
                } else {
                    items(
                        genres.chunked(2),
                        key = { row -> "genre-row-" + row.joinToString("-") { it.first } }
                    ) { row ->
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            row.forEach { (genre, genreSongs) ->
                                Box(modifier = Modifier.weight(1f)) {
                                    GenreCard(genre, genreSongs) {
                                        onOpenDetail(DetailState(genre, genreSongs))
                                    }
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            LibraryTab.ARTISTS, LibraryTab.FOLDERS -> {
                val isArtists = tab == LibraryTab.ARTISTS
                val groups = if (isArtists) {
                    groupSongs(filteredSongs) { it.artist }
                } else {
                    groupSongs(filteredSongs) { it.folder }
                }
                if (groups.isEmpty()) {
                    item(key = "groups-empty") {
                        LibraryEmpty(
                            if (isArtists) Icons.Filled.Person else Icons.Filled.Folder,
                            "آهنگی روی گوشی پیدا نشد."
                        )
                    }
                } else {
                    items(groups, key = { "group-${it.first}" }) { (name, groupSongs) ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            GroupCard(
                                name = name,
                                songs = groupSongs,
                                icon = if (isArtists) {
                                    Icons.Filled.Person
                                } else {
                                    Icons.Filled.Folder
                                },
                                onClick = {
                                    onOpenDetail(
                                        DetailState(
                                            name,
                                            groupSongs,
                                            headerSong = if (isArtists) {
                                                null
                                            } else {
                                                groupSongs.firstOrNull()
                                            }
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
            LibraryTab.PLAYLISTS -> {
                item(key = "playlists-controls") {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Pastel.Pink)
                                .clickable(onClick = onCreatePlaylist)
                                .padding(horizontal = 22.dp, vertical = 13.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = Pastel.Navy
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("جدید", fontWeight = FontWeight.Bold, color = Pastel.Navy)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 22.dp, vertical = 13.dp)
                        ) {
                            Text(
                                "${faNumber(playlists.size)} پلی‌لیست",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                if (playlists.isEmpty()) {
                    item(key = "playlists-empty") {
                        LibraryEmpty(
                            Icons.Filled.PlaylistPlay,
                            "با دکمه «جدید» اولین پلی‌لیست خود را بسازید،\n" +
                                "یا از منوی ⋮ کنار هر آهنگ آن را به پلی‌لیست اضافه کنید."
                        )
                    }
                } else {
                    items(playlists, key = { "playlist-${it.name}" }) { playlist ->
                        val playlistSongs = playlist.songIds.mapNotNull { id ->
                            songs.firstOrNull { it.id == id }
                        }
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PlaylistCard(playlist.name, playlistSongs) {
                                onOpenDetail(
                                    DetailState(
                                        title = playlist.name,
                                        songs = playlistSongs,
                                        playlistName = playlist.name
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmpty(icon: ImageVector, message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
    ) {
        EmptyState(icon = icon, title = "خالی است", message = message)
    }
}

private fun groupSongs(
    songs: List<Song>,
    key: (Song) -> String
): List<Pair<String, List<Song>>> =
    songs.groupBy(key).entries
        .sortedBy { it.key.lowercase() }
        .map { it.key to it.value }

@Composable
private fun AlbumCard(album: String, albumSongs: List<Song>, onClick: () -> Unit) {
    val tint = Pastel.forName(album)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = tint),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Album,
                    contentDescription = null,
                    tint = Pastel.Navy.copy(alpha = 0.45f),
                    modifier = Modifier.size(52.dp)
                )
                AsyncImage(
                    model = albumSongs.firstOrNull()?.artworkUri,
                    contentDescription = album,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, tint),
                                startY = 140f
                            )
                        )
                )
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    album,
                    fontWeight = FontWeight.ExtraBold,
                    color = Pastel.Navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${albumSongs.firstOrNull()?.artist.orEmpty()} • " +
                        "${faNumber(albumSongs.size)} آهنگ",
                    style = MaterialTheme.typography.bodySmall,
                    color = Pastel.Navy.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GenreCard(genre: String, genreSongs: List<Song>, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Pastel.forName(genre)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                Icons.Filled.MusicNote,
                contentDescription = null,
                tint = Pastel.Navy.copy(alpha = 0.7f),
                modifier = Modifier.size(44.dp)
            )
            Column {
                Text(
                    genre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Pastel.Navy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${faNumber(genreSongs.size)} آهنگ",
                    style = MaterialTheme.typography.bodySmall,
                    color = Pastel.Navy.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun GroupCard(
    name: String,
    songs: List<Song>,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Pastel.forName(name)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Pastel.Navy,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${faNumber(songs.size)} آهنگ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PlaylistCard(name: String, playlistSongs: List<Song>, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CollageArtwork(songs = playlistSongs, size = 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${faNumber(playlistSongs.size)} آهنگ • " +
                        formatTotalDuration(playlistSongs),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditSongDialog(
    song: Song,
    original: Song,
    existingOverride: SongOverride?,
    onDismiss: () -> Unit,
    onSave: (SongOverride?) -> Unit
) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var title by remember(song.id) { mutableStateOf(song.title) }
    var artist by remember(song.id) { mutableStateOf(song.artist) }
    var coverPath by remember(song.id) { mutableStateOf(existingOverride?.coverPath) }
    var coverUri by remember(song.id) { mutableStateOf(song.customArtworkUri) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    runCatching {
                        val dir = File(context.filesDir, "covers").apply { mkdirs() }
                        val file = File(
                            dir,
                            "cover_${song.id}_${System.currentTimeMillis()}.jpg"
                        )
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            file.outputStream().use { output -> input.copyTo(output) }
                        } ?: error("no input")
                        file.absolutePath
                    }.getOrNull()
                }
                if (savedPath != null) {
                    coverPath = savedPath
                    coverUri = Uri.fromFile(File(savedPath))
                } else {
                    Toast.makeText(
                        context,
                        "عکس انتخابی خوانده نشد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش آهنگ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "جلد آلبوم",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Artwork(
                    song = song.copy(customArtworkUri = coverUri),
                    size = 190.dp,
                    corner = 28.dp
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                        .padding(horizontal = 24.dp, vertical = 13.dp)
                ) {
                    Text(
                        "تغییر جلد آلبوم",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                if (coverUri != null) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Pastel.Pink)
                            .clickable {
                                coverPath = null
                                coverUri = null
                            }
                            .padding(horizontal = 24.dp, vertical = 13.dp)
                    ) {
                        Text(
                            "حذف عکس سفارشی",
                            fontWeight = FontWeight.Bold,
                            color = Pastel.Navy
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان آهنگ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("نام هنرمند") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "تغییرات داخل برنامه ذخیره می‌شود و در همه بخش‌ها نمایش داده می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (existingOverride != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("بازگردانی به حالت اول")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val override = SongOverride(
                        title = title.trim().takeIf {
                            it.isNotBlank() && it != original.title
                        },
                        artist = artist.trim().takeIf {
                            it.isNotBlank() && it != original.artist
                        },
                        coverPath = coverPath
                    )
                    onSave(
                        if (override.title == null &&
                            override.artist == null &&
                            override.coverPath == null
                        ) {
                            null
                        } else {
                            override
                        }
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("ذخیره") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو") }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    song: Song,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onToggleInPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن به پلی‌لیست", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(12.dp))
                if (playlists.isEmpty()) {
                    Text("هنوز پلی‌لیستی ندارید؛ یکی بسازید:")
                } else {
                    playlists.forEach { playlist ->
                        val contains = song.id in playlist.songIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (contains) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .clickable { onToggleInPlaylist(playlist) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.PlaylistPlay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                playlist.name,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (contains) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "در این پلی‌لیست هست",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("نام پلی‌لیست جدید") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreatePlaylist(newName.trim()) },
                enabled = newName.isNotBlank()
            ) {
                Text("ساختن و افزودن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        }
    )
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پلی‌لیست جدید", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("نام پلی‌لیست") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        },
        confirmButton = {
            Button(onClick = { onCreate(name.trim()) }, enabled = name.isNotBlank()) {
                Text("ساختن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو") }
        }
    )
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Pastel.Pink),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Headphones,
                contentDescription = null,
                tint = Pastel.Navy,
                modifier = Modifier.size(60.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "به موزیک‌تایم\nخوش آمدید",
            style = MaterialTheme.typography.displaySmall.copy(lineHeight = 44.sp),
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "برای نمایش و پخش آهنگ‌های ذخیره‌شده روی گوشی، اجازه دسترسی به موسیقی لازم است. هیچ فایلی از گوشی شما خارج نمی‌شود.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onRequest)
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "دادن اجازه دسترسی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "اگر اجازه را رد کردید، از تنظیمات گوشی ← برنامه‌ها ← موزیک‌تایم ← مجوزها آن را روشن کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(16.dp))
            Text("در حال خواندن آهنگ‌های گوشی…", fontWeight = FontWeight.Bold)
        }
    }
}
