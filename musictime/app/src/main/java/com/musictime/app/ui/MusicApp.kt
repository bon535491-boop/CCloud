package com.musictime.app.ui

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.musictime.app.data.MusicRepository
import com.musictime.app.data.Prefs
import com.musictime.app.data.Song
import com.musictime.app.player.PlaybackService
import com.musictime.app.player.PlayerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor

private enum class Tab(val label: String, val icon: ImageVector) {
    SONGS("آهنگ‌ها", Icons.Filled.LibraryMusic),
    ALBUMS("آلبوم‌ها", Icons.Filled.Album),
    ARTISTS("خواننده‌ها", Icons.Filled.Person),
    FAVORITES("علاقه‌مندی‌ها", Icons.Filled.Favorite),
    SETTINGS("تنظیمات", Icons.Filled.Settings)
}

private enum class SortMode(val label: String) {
    TITLE("نام"),
    NEWEST("تازه‌ترین"),
    ARTIST("خواننده")
}

@Composable
fun MusicApp() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }
    var favorites by remember { mutableStateOf(prefs.favorites()) }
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

    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(hasPermission, reloadKey) {
        if (hasPermission) {
            loading = true
            songs = withContext(Dispatchers.IO) { MusicRepository.loadSongs(context) }
            loading = false
        }
    }

    var tab by remember { mutableStateOf(Tab.SONGS) }
    var detailTitle by remember { mutableStateOf<String?>(null) }
    var detailSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var showNowPlaying by remember { mutableStateOf(false) }

    val currentSong = songs.firstOrNull { it.id == playerState.currentSongId }

    fun toggleFavorite(song: Song) {
        favorites = if (song.id in favorites) favorites - song.id else favorites + song.id
        prefs.saveFavorites(favorites)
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
                        MainScaffold(
                            tab = tab,
                            onTabChange = {
                                tab = it
                                detailTitle = null
                            },
                            detailTitle = detailTitle,
                            onCloseDetail = { detailTitle = null },
                            songs = songs,
                            detailSongs = detailSongs,
                            loading = loading,
                            favorites = favorites,
                            currentSong = currentSong,
                            playerState = playerState,
                            themeMode = themeMode,
                            onThemeChange = {
                                themeMode = it
                                prefs.themeMode = it
                            },
                            onToggleFavorite = { toggleFavorite(it) },
                            onOpenGroup = { title, groupSongs ->
                                detailTitle = title
                                detailSongs = groupSongs
                            },
                            onReload = { reloadKey++ },
                            onOpenNowPlaying = { showNowPlaying = true }
                        )
                    }

                    if (showNowPlaying && currentSong != null) {
                        BackHandler { showNowPlaying = false }
                        NowPlayingScreen(
                            song = currentSong,
                            playerState = playerState,
                            isFavorite = currentSong.id in favorites,
                            onToggleFavorite = { toggleFavorite(currentSong) },
                            onClose = { showNowPlaying = false }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    tab: Tab,
    onTabChange: (Tab) -> Unit,
    detailTitle: String?,
    onCloseDetail: () -> Unit,
    songs: List<Song>,
    detailSongs: List<Song>,
    loading: Boolean,
    favorites: Set<Long>,
    currentSong: Song?,
    playerState: PlayerState,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onOpenGroup: (String, List<Song>) -> Unit,
    onReload: () -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    BackHandler(enabled = detailTitle != null) { onCloseDetail() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = detailTitle ?: "موزیک‌تایم",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (detailTitle == null) {
                            Text(
                                text = "${faNumber(songs.size)} آهنگ در گوشی شما",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (detailTitle != null) {
                        IconButton(onClick = onCloseDetail) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Column {
                if (currentSong != null) {
                    MiniPlayer(
                        song = currentSong,
                        playerState = playerState,
                        onClick = onOpenNowPlaying
                    )
                }
                NavigationBar {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item && detailTitle == null,
                            onClick = { onTabChange(item) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) }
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
        ) {
            when {
                loading && songs.isEmpty() -> LoadingState()
                detailTitle != null -> SongList(
                    songs = detailSongs,
                    favorites = favorites,
                    currentSongId = playerState.currentSongId,
                    isPlaying = playerState.isPlaying,
                    onSongClick = { index -> playerState.playQueue(detailSongs, index) },
                    onToggleFavorite = onToggleFavorite,
                    emptyText = "آهنگی در این بخش نیست"
                )
                tab == Tab.SONGS -> SongsTab(
                    songs = songs,
                    favorites = favorites,
                    playerState = playerState,
                    onToggleFavorite = onToggleFavorite
                )
                tab == Tab.ALBUMS -> GroupList(
                    groups = songs.groupBy { it.album }
                        .entries
                        .sortedBy { it.key.lowercase() }
                        .map { it.key to it.value },
                    icon = Icons.Filled.Album,
                    onOpenGroup = onOpenGroup
                )
                tab == Tab.ARTISTS -> GroupList(
                    groups = songs.groupBy { it.artist }
                        .entries
                        .sortedBy { it.key.lowercase() }
                        .map { it.key to it.value },
                    icon = Icons.Filled.Person,
                    onOpenGroup = onOpenGroup
                )
                tab == Tab.FAVORITES -> SongList(
                    songs = songs.filter { it.id in favorites },
                    favorites = favorites,
                    currentSongId = playerState.currentSongId,
                    isPlaying = playerState.isPlaying,
                    onSongClick = { index ->
                        playerState.playQueue(songs.filter { it.id in favorites }, index)
                    },
                    onToggleFavorite = onToggleFavorite,
                    emptyText = "هنوز آهنگی را به علاقه‌مندی‌ها اضافه نکرده‌اید.\nروی قلب کنار هر آهنگ بزنید."
                )
                tab == Tab.SETTINGS -> SettingsTab(
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                    songCount = songs.size,
                    onReload = onReload
                )
            }
        }
    }
}

@Composable
private fun SongsTab(
    songs: List<Song>,
    favorites: Set<Long>,
    playerState: PlayerState,
    onToggleFavorite: (Song) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(SortMode.TITLE) }

    val visible = remember(songs, query, sortMode) {
        val filtered = if (query.isBlank()) {
            songs
        } else {
            songs.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
            }
        }
        when (sortMode) {
            SortMode.TITLE -> filtered.sortedBy { it.title.lowercase() }
            SortMode.NEWEST -> filtered.sortedByDescending { it.dateAddedSec }
            SortMode.ARTIST -> filtered.sortedWith(
                compareBy({ it.artist.lowercase() }, { it.title.lowercase() })
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("جستجوی آهنگ، خواننده یا آلبوم…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "جستجو") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "مرتب‌سازی:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SortMode.entries.forEach { mode ->
                FilterChip(
                    selected = sortMode == mode,
                    onClick = { sortMode = mode },
                    label = { Text(mode.label) }
                )
            }
        }
        if (songs.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Headphones,
                title = "آهنگی پیدا نشد",
                message = "در حافظه گوشی شما فایل موسیقی‌ای پیدا نشد.\nچند آهنگ به گوشی اضافه کنید و برنامه را دوباره باز کنید."
            )
        } else {
            SongList(
                songs = visible,
                favorites = favorites,
                currentSongId = playerState.currentSongId,
                isPlaying = playerState.isPlaying,
                onSongClick = { index -> playerState.playQueue(visible, index) },
                onToggleFavorite = onToggleFavorite,
                emptyText = "برای «$query» چیزی پیدا نشد"
            )
        }
    }
}

@Composable
private fun SongList(
    songs: List<Song>,
    favorites: Set<Long>,
    currentSongId: Long?,
    isPlaying: Boolean,
    onSongClick: (Int) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    emptyText: String
) {
    if (songs.isEmpty()) {
        EmptyState(
            icon = Icons.Filled.MusicNote,
            title = "خالی است",
            message = emptyText
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            SongRow(
                song = song,
                isCurrent = song.id == currentSongId,
                isPlaying = isPlaying && song.id == currentSongId,
                isFavorite = song.id in favorites,
                onClick = { onSongClick(index) },
                onToggleFavorite = { onToggleFavorite(song) }
            )
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val container = if (isCurrent) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(song = song, size = 54.dp, corner = 12.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                color = if (isCurrent) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} • ${formatTime(song.durationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isCurrent) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.Pause,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "علاقه‌مندی",
                tint = if (isFavorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun GroupList(
    groups: List<Pair<String, List<Song>>>,
    icon: ImageVector,
    onOpenGroup: (String, List<Song>) -> Unit
) {
    if (groups.isEmpty()) {
        EmptyState(
            icon = icon,
            title = "خالی است",
            message = "هنوز آهنگی در گوشی پیدا نشده است."
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(groups, key = { it.first }) { (name, groupSongs) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenGroup(name, groupSongs) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon == Icons.Filled.Album && groupSongs.isNotEmpty()) {
                    Artwork(song = groupSongs.first(), size = 54.dp, corner = 12.dp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${faNumber(groupSongs.size)} آهنگ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    songCount: Int,
    onReload: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "ظاهر برنامه",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    ThemeOption(
                        label = "هماهنگ با گوشی",
                        icon = Icons.Filled.SettingsBrightness,
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { onThemeChange(ThemeMode.SYSTEM) }
                    )
                    ThemeOption(
                        label = "روشن",
                        icon = Icons.Filled.LightMode,
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { onThemeChange(ThemeMode.LIGHT) }
                    )
                    ThemeOption(
                        label = "تیره",
                        icon = Icons.Filled.DarkMode,
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { onThemeChange(ThemeMode.DARK) }
                    )
                }
            }
            Text(
                "انتخاب شما ذخیره می‌شود و دفعه بعد هم همان می‌ماند.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "درباره موزیک‌تایم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "نسخه ۱.۰.۰ • ${faNumber(songCount)} آهنگ در کتابخانه\n" +
                            "پخش آهنگ‌های ذخیره‌شده روی گوشی، بدون نیاز به اینترنت و بدون حساب کاربری.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onReload) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("به‌روزرسانی کتابخانه")
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f))
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun MiniPlayer(
    song: Song,
    playerState: PlayerState,
    onClick: () -> Unit
) {
    val progress = if (playerState.durationMs > 0) {
        (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Artwork(song = song, size = 48.dp, corner = 10.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { playerState.previous() }) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "قبلی")
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { playerState.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) {
                            Icons.Filled.Pause
                        } else {
                            Icons.Filled.PlayArrow
                        },
                        contentDescription = "پخش یا توقف",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = { playerState.next() }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "بعدی")
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun NowPlayingScreen(
    song: Song,
    playerState: PlayerState,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit
) {
    var scrubValue by remember(song.id) { mutableStateOf<Float?>(null) }
    val duration = playerState.durationMs.coerceAtLeast(1L)
    val shownPosition = scrubValue?.toLong() ?: playerState.positionMs

    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.background
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "بستن")
            }
            Text(
                "در حال پخش",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Artwork(song = song, size = 300.dp, corner = 28.dp)
        Spacer(Modifier.height(28.dp))

        Text(
            text = song.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${song.artist} • ${song.album}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(24.dp))
        Slider(
            value = shownPosition.toFloat().coerceIn(0f, duration.toFloat()),
            onValueChange = { scrubValue = it },
            onValueChangeFinished = {
                scrubValue?.let { playerState.seekTo(it.toLong()) }
                scrubValue = null
            },
            valueRange = 0f..duration.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(formatTime(shownPosition), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.weight(1f))
            Text(formatTime(duration), style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { playerState.toggleShuffle() }) {
                Icon(
                    Icons.Filled.Shuffle,
                    contentDescription = "پخش تصادفی",
                    tint = if (playerState.shuffle) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            IconButton(onClick = { playerState.previous() }, modifier = Modifier.size(56.dp)) {
                Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "قبلی",
                    modifier = Modifier.size(36.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { playerState.togglePlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) {
                        Icons.Filled.Pause
                    } else {
                        Icons.Filled.PlayArrow
                    },
                    contentDescription = "پخش یا توقف",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(42.dp)
                )
            }
            IconButton(onClick = { playerState.next() }, modifier = Modifier.size(56.dp)) {
                Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "بعدی",
                    modifier = Modifier.size(36.dp)
                )
            }
            IconButton(onClick = { playerState.cycleRepeat() }) {
                Icon(
                    imageVector = if (playerState.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Filled.RepeatOne
                    } else {
                        Icons.Filled.Repeat
                    },
                    contentDescription = "تکرار",
                    tint = if (playerState.repeatMode != Player.REPEAT_MODE_OFF) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = when {
                playerState.shuffle && playerState.repeatMode == Player.REPEAT_MODE_ONE ->
                    "پخش تصادفی روشن • تکرار همین آهنگ"
                playerState.shuffle -> "پخش تصادفی روشن"
                playerState.repeatMode == Player.REPEAT_MODE_ONE -> "تکرار همین آهنگ"
                playerState.repeatMode == Player.REPEAT_MODE_ALL -> "تکرار همه آهنگ‌ها"
                else -> ""
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun Artwork(song: Song, size: androidx.compose.ui.unit.Dp, corner: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(size * 0.45f)
        )
        AsyncImage(
            model = song.artworkUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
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
                .size(110.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Headphones,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "به موزیک‌تایم خوش آمدید",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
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
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
            Text("دادن اجازه دسترسی")
        }
        Spacer(Modifier.height(12.dp))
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
            Text("در حال خواندن آهنگ‌های گوشی…")
        }
    }
}

@Composable
private fun EmptyState(icon: ImageVector, title: String, message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private fun faNumber(value: Int): String = faDigits(value.toString())

private fun faDigits(text: String): String =
    text.map { ch -> if (ch in '0'..'9') '۰' + (ch - '0') else ch }.joinToString("")

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return faDigits("%d:%02d".format(minutes, seconds))
}
