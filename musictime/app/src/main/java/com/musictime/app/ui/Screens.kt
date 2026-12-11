package com.musictime.app.ui

import android.content.Context
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.musictime.app.data.PlayEvent
import com.musictime.app.data.Prefs
import com.musictime.app.data.Song
import com.musictime.app.player.EqualizerManager
import com.musictime.app.player.PlayerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onBack != null) {
            WhiteCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = "بازگشت",
                onClick = onBack,
                size = 48.dp
            )
        }
    }
}

/** Album / artist / genre / folder / playlist / daily-mix detail. */
@Composable
fun DetailScreen(
    title: String,
    songs: List<Song>,
    favorites: Set<Long>,
    playerState: PlayerState,
    onBack: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: ((Song) -> Unit)? = null,
    onDeleteSong: ((Song) -> Unit)? = null,
    headerSong: Song? = null,
    onDeletePlaylist: (() -> Unit)? = null,
    onRemoveFromPlaylist: ((Song) -> Unit)? = null
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (headerSong != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .background(Pastel.forName(headerSong.album))
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = Pastel.Navy.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(120.dp)
                                .align(Alignment.Center)
                        )
                        AsyncImage(
                            model = headerSong.artworkUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.background
                                        ),
                                        startY = 320f
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CollageArtwork(songs = songs, size = 190.dp)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    WhiteCircleButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        description = "بازگشت",
                        onClick = onBack,
                        size = 48.dp
                    )
                }
                if (songs.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 24.dp)
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Pastel.Yellow)
                            .clickable { playerState.playShuffled(songs) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Shuffle,
                            contentDescription = "پخش تصادفی",
                            tint = Pastel.Navy,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${faNumber(songs.size)} آهنگ • ${formatTotalDuration(songs)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                if (songs.isNotEmpty()) {
                    PlayShuffleButtons(
                        onPlay = { playerState.playQueue(songs, 0) },
                        onShuffle = { playerState.playShuffled(songs) }
                    )
                }
                if (onDeletePlaylist != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable(onClick = onDeletePlaylist)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "حذف این پلی‌لیست",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (songs.isEmpty()) {
            item {
                Text(
                    "در این بخش آهنگی نیست.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SongCard(
                    song = song,
                    isCurrent = song.id == playerState.currentSongId,
                    isPlaying = playerState.isPlaying && song.id == playerState.currentSongId,
                    isFavorite = song.id in favorites,
                    onClick = { playerState.playQueue(songs, index) },
                    onToggleFavorite = { onToggleFavorite(song) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    onEditSong = onEditSong?.let { edit -> { edit(song) } },
                    onDeleteSong = onDeleteSong?.let { delete -> { delete(song) } },
                    extraMenuLabel = if (onRemoveFromPlaylist != null) "حذف از این پلی‌لیست" else null,
                    onExtraMenu = onRemoveFromPlaylist?.let { remove -> { remove(song) } }
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    songCount: Int,
    onReloadLibrary: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenStats: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenHeader("تنظیمات") }
        item {
            SettingsGroup(title = "مدیریت موسیقی") {
                SettingsRow(
                    icon = Icons.Filled.LibraryMusic,
                    badgeColor = Pastel.Lavender,
                    title = "کتابخانه موسیقی",
                    subtitle = "${faNumber(songCount)} آهنگ روی گوشی پیدا شد",
                    onClick = onReloadLibrary
                )
                SettingsRow(
                    icon = Icons.Filled.Refresh,
                    badgeColor = Pastel.Mint,
                    title = "به‌روزرسانی کتابخانه",
                    subtitle = "خواندن دوباره آهنگ‌های گوشی",
                    onClick = onReloadLibrary
                )
            }
        }
        item {
            SettingsGroup(title = "ظاهر") {
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    badgeColor = Pastel.Pink,
                    title = "تم برنامه",
                    subtitle = when (themeMode) {
                        ThemeMode.SYSTEM -> "هماهنگ با گوشی"
                        ThemeMode.LIGHT -> "روشن"
                        ThemeMode.DARK -> "تیره"
                    },
                    onClick = null
                )
                ThemeOptionRow(
                    label = "هماهنگ با گوشی",
                    icon = Icons.Filled.SettingsBrightness,
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { onThemeChange(ThemeMode.SYSTEM) }
                )
                ThemeOptionRow(
                    label = "روشن",
                    icon = Icons.Filled.LightMode,
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeChange(ThemeMode.LIGHT) }
                )
                ThemeOptionRow(
                    label = "تیره",
                    icon = Icons.Filled.DarkMode,
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { onThemeChange(ThemeMode.DARK) }
                )
            }
        }
        item {
            SettingsGroup(title = "پخش") {
                SettingsRow(
                    icon = Icons.Filled.Equalizer,
                    badgeColor = Pastel.Yellow,
                    title = "یکسان‌ساز",
                    subtitle = "تنظیم صدا با پیش‌تنظیم‌های آماده",
                    onClick = onOpenEqualizer
                )
                SettingsRow(
                    icon = Icons.Filled.BarChart,
                    badgeColor = Pastel.Sky,
                    title = "آمار گوش دادن",
                    subtitle = "پرشنیده‌ترین آهنگ‌ها و هنرمندان شما",
                    onClick = onOpenStats
                )
            }
        }
        item {
            SettingsGroup(title = "درباره") {
                SettingsRow(
                    icon = Icons.Filled.Info,
                    badgeColor = Pastel.Peach,
                    title = "موزیک‌تایم",
                    subtitle = "نسخه ۱.۰.۰ • پخش آهنگ‌های گوشی، بدون اینترنت و بدون حساب کاربری",
                    onClick = null
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Pastel.Navy)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(66.dp))
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f))
        RadioButton(selected = selected, onClick = onClick)
    }
}

private val EqPresets: Map<String, List<Int>> = mapOf(
    "FLAT" to listOf(0, 0, 0, 0, 0),
    "ROCK" to listOf(600, 300, -100, 300, 600),
    "POP" to listOf(-100, 300, 600, 300, -100),
    "HIP HOP" to listOf(700, 400, 0, 200, 400)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var enabled by remember { mutableStateOf(prefs.equalizerEnabled) }
    var preset by remember { mutableStateOf(prefs.equalizerPreset) }
    var levels by remember { mutableStateOf(prefs.equalizerLevels()) }
    val bandCount = remember { EqualizerManager.bandCount().coerceIn(3, 10) }
    val range = remember { EqualizerManager.bandRange() }
    val fallbackFreq = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    fun applyLevels(newLevels: List<Int>, newPreset: String) {
        levels = newLevels
        preset = newPreset
        prefs.saveEqualizerLevels(newLevels)
        prefs.equalizerPreset = newPreset
        EqualizerManager.apply(context)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("یکسان‌ساز", onBack = onBack)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "یکسان‌ساز صدا",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (enabled) "روشن است و روی پخش اثر می‌گذارد" else "خاموش است",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                            prefs.equalizerEnabled = it
                            EqualizerManager.apply(context)
                        }
                    )
                }
                Spacer(Modifier.height(18.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(EqPresets.keys.toList()) { name ->
                        PillChip(
                            label = name,
                            selected = preset == name,
                            onClick = {
                                if (!enabled) {
                                    enabled = true
                                    prefs.equalizerEnabled = true
                                }
                                applyLevels(EqPresets[name] ?: List(bandCount) { 0 }, name)
                            }
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (band in 0 until bandCount) {
                        val level = levels.getOrElse(band) { 0 }
                        val freq = EqualizerManager.centerFrequencyHz(band)
                            .takeIf { it > 0 } ?: fallbackFreq.getOrElse(band) { 0 }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = faDigits(
                                        if (level >= 0) "+${level / 100}" else "${level / 100}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier.size(width = 52.dp, height = 190.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Slider(
                                    value = level.toFloat(),
                                    onValueChange = { value ->
                                        val newLevels = levels.toMutableList()
                                        while (newLevels.size <= band) newLevels.add(0)
                                        newLevels[band] = value.toInt()
                                        applyLevels(newLevels, "CUSTOM")
                                    },
                                    valueRange = range.first.toFloat()..range.last.toFloat(),
                                    enabled = enabled,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier
                                        .width(190.dp)
                                        .graphicsLayer { rotationZ = -90f }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (freq >= 1000) {
                                    faDigits("${freq / 1000}kHz")
                                } else {
                                    faDigits("${freq}Hz")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Text(
            "تغییرها ذخیره می‌شوند و روی پخش بعدی هم اعمال می‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
        )
    }
}

@Composable
fun StatsScreen(
    songs: List<Song>,
    events: List<PlayEvent>,
    onBack: () -> Unit,
    onPlaySong: (Song) -> Unit
) {
    var period by remember { mutableIntStateOf(0) } // 0 today, 1 week, 2 month
    val since = remember(period) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        when (period) {
            1 -> cal.add(Calendar.DAY_OF_YEAR, -6)
            2 -> cal.add(Calendar.DAY_OF_YEAR, -29)
        }
        cal.timeInMillis
    }
    val filtered = events.filter { it.timestampMs >= since }
    val bySong = filtered.groupingBy { it.songId }.eachCount()
    val topSongs = bySong.entries.sortedByDescending { it.value }
        .mapNotNull { entry -> songs.firstOrNull { it.id == entry.key }?.let { it to entry.value } }
        .take(10)
    val byArtist = filtered
        .mapNotNull { event -> songs.firstOrNull { it.id == event.songId }?.artist }
        .groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }
        .take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader("آمار گوش دادن", onBack = onBack) }
        item {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(listOf("امروز", "هفته تا امروز", "ماه تا امروز")) { label ->
                    val index = listOf("امروز", "هفته تا امروز", "ماه تا امروز").indexOf(label)
                    PillChip(
                        label = label,
                        selected = period == index,
                        onClick = { period = index }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.BarChart,
                    title = "هنوز آماری نیست",
                    message = "چند آهنگ گوش بدهید تا آمار شما اینجا ساخته شود."
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            DonutChart(
                                values = byArtist.map { it.value.toFloat() },
                                modifier = Modifier.size(150.dp)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    faNumber(filtered.size),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "بار پخش",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            byArtist.forEachIndexed { index, (artist, count) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Pastel.forIndex(index))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "$artist • ${faNumber(count)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "پرشنیده‌ترین آهنگ‌ها",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
            itemsIndexed(topSongs, key = { _, pair -> pair.first.id }) { _, (song, count) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onPlaySong(song) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Artwork(song = song, size = 54.dp, corner = 14.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                song.title,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                song.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Pastel.Pink)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${faNumber(count)} بار",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Pastel.Navy
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChart(values: List<Float>, modifier: Modifier = Modifier) {
    val colors = values.indices.map { Pastel.forIndex(it) }
    Canvas(modifier = modifier) {
        val total = values.sum().takeIf { it > 0 } ?: 1f
        val stroke = size.minDimension * 0.16f
        var startAngle = -90f
        values.forEachIndexed { index, value ->
            val sweep = value / total * 360f
            drawArc(
                color = colors[index],
                startAngle = startAngle,
                sweepAngle = sweep.coerceAtLeast(2f),
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
fun LyricsScreen(song: Song, onBack: () -> Unit) {
    val context = LocalContext.current
    var lyrics by remember(song.id) { mutableStateOf<String?>(null) }
    var loaded by remember(song.id) { mutableStateOf(false) }
    LaunchedEffect(song.id) {
        lyrics = withContext(Dispatchers.IO) { readEmbeddedLyrics(context, song) }
        loaded = true
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "متن آهنگ",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            WhiteCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = "بازگشت",
                onClick = onBack,
                size = 48.dp
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleArtwork(song = song, size = 52.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        song.title,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (!loaded) {
            Text(
                "در حال خواندن متن…",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                textAlign = TextAlign.Center
            )
        } else if (lyrics.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.Lyrics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "متن این آهنگ در فایل آن ذخیره نشده است.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp)
            ) {
                item {
                    Text(
                        text = lyrics.orEmpty(),
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 38.sp),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/** Best-effort ID3v2 USLT (unsynchronised lyrics) extraction. */
private fun readEmbeddedLyrics(context: Context, song: Song): String? = runCatching {
    val bytes = context.contentResolver.openInputStream(song.uri)?.use { input ->
        val buffer = ByteArray(512 * 1024)
        var total = 0
        while (total < buffer.size) {
            val read = input.read(buffer, total, buffer.size - total)
            if (read < 0) break
            total += read
        }
        buffer.copyOf(total)
    } ?: return null
    if (bytes.size < 10 || bytes[0] != 'I'.code.toByte() ||
        bytes[1] != 'D'.code.toByte() || bytes[2] != '3'.code.toByte()
    ) {
        return null
    }
    val majorVersion = bytes[3].toInt()
    var offset = 10
    while (offset + 10 <= bytes.size) {
        val frameId = String(bytes, offset, 4, Charsets.US_ASCII)
        if (frameId[0] == '\u0000') break
        val frameSize = if (majorVersion >= 4) {
            ((bytes[offset + 4].toInt() and 0x7F) shl 21) or
                ((bytes[offset + 5].toInt() and 0x7F) shl 14) or
                ((bytes[offset + 6].toInt() and 0x7F) shl 7) or
                (bytes[offset + 7].toInt() and 0x7F)
        } else {
            ((bytes[offset + 4].toInt() and 0xFF) shl 24) or
                ((bytes[offset + 5].toInt() and 0xFF) shl 16) or
                ((bytes[offset + 6].toInt() and 0xFF) shl 8) or
                (bytes[offset + 7].toInt() and 0xFF)
        }
        if (frameSize <= 0 || offset + 10 + frameSize > bytes.size) break
        if (frameId == "USLT") {
            val start = offset + 10
            val encoding = bytes[start].toInt()
            var p = start + 4 // encoding + language(3)
            // Skip descriptor (null-terminated; double-null for UTF-16).
            if (encoding == 1 || encoding == 2) {
                while (p + 1 < start + frameSize &&
                    !(bytes[p] == 0.toByte() && bytes[p + 1] == 0.toByte())
                ) {
                    p += 2
                }
                p += 2
            } else {
                while (p < start + frameSize && bytes[p] != 0.toByte()) p++
                p += 1
            }
            if (p >= start + frameSize) return null
            val textBytes = bytes.copyOfRange(p, start + frameSize)
            val charset = when (encoding) {
                1 -> Charsets.UTF_16
                2 -> Charsets.UTF_16BE
                3 -> Charsets.UTF_8
                else -> Charsets.ISO_8859_1
            }
            return String(textBytes, charset).trim().ifBlank { null }
        }
        offset += 10 + frameSize
    }
    null
}.getOrNull()

@Composable
fun QueueScreen(
    songs: List<Song>,
    playerState: PlayerState,
    favorites: Set<Long>,
    onBack: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onEditSong: ((Song) -> Unit)? = null,
    onDeleteSong: ((Song) -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("صف پخش", onBack = onBack)
        if (songs.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                title = "صف پخش خالی است",
                message = "یک آهنگ پخش کنید تا صف اینجا نمایش داده شود."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(songs, key = { index, song -> "${song.id}-$index" }) { index, song ->
                    SongCard(
                        song = song,
                        isCurrent = song.id == playerState.currentSongId,
                        isPlaying = playerState.isPlaying && song.id == playerState.currentSongId,
                        isFavorite = song.id in favorites,
                        onClick = { playerState.playQueue(songs, index) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        onEditSong = onEditSong?.let { edit -> { edit(song) } },
                        onDeleteSong = onDeleteSong?.let { delete -> { delete(song) } }
                    )
                }
            }
        }
    }
}
