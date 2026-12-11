package com.musictime.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.musictime.app.data.Song
import com.musictime.app.player.PlayerState
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun NowPlayingScreen(
    song: Song,
    playerState: PlayerState,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit
) {
    var scrubFraction by remember(song.id) { mutableStateOf<Float?>(null) }
    val duration = playerState.durationMs.coerceAtLeast(1L)
    val fraction = scrubFraction
        ?: (playerState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val shownPosition = (fraction * duration).toLong()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WhiteCircleButton(
                icon = Icons.Filled.KeyboardArrowDown,
                description = "بستن",
                onClick = onClose,
                size = 52.dp
            )
            Text(
                "در حال پخش",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenQueue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "صف پخش"
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Filled.FavoriteBorder
                        },
                        contentDescription = "علاقه‌مندی",
                        tint = if (isFavorite) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Artwork(
            song = song,
            corner = 32.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${song.artist} • ${song.album}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            WhiteCircleButton(
                icon = Icons.Filled.Lyrics,
                description = "متن آهنگ",
                onClick = onOpenLyrics,
                size = 56.dp
            )
        }

        Spacer(Modifier.height(20.dp))
        WavySeekBar(
            fraction = fraction,
            isPlaying = playerState.isPlaying,
            onScrub = { scrubFraction = it },
            onScrubFinished = { value ->
                playerState.seekTo((value * duration).toLong())
                scrubFraction = null
            }
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                formatTime(shownPosition),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            if (song.qualityLabel.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        song.qualityLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                formatTime(duration),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // In RTL the first item sits on the right: "previous" belongs there.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { playerState.previous() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "قبلی",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Pastel.Pink)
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
                    tint = Pastel.Navy,
                    modifier = Modifier.size(48.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { playerState.next() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "بعدی",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TogglePill(
                icon = Icons.Filled.Shuffle,
                label = "تصادفی",
                active = playerState.shuffle,
                onClick = { playerState.toggleShuffle() }
            )
            TogglePill(
                icon = if (playerState.repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Filled.RepeatOne
                } else {
                    Icons.Filled.Repeat
                },
                label = when (playerState.repeatMode) {
                    Player.REPEAT_MODE_ONE -> "تکرار یکی"
                    Player.REPEAT_MODE_ALL -> "تکرار همه"
                    else -> "تکرار"
                },
                active = playerState.repeatMode != Player.REPEAT_MODE_OFF,
                onClick = { playerState.cycleRepeat() }
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun TogglePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (active) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            fontWeight = FontWeight.Bold,
            color = if (active) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

/**
 * Material-expressive style wavy progress: the played portion is a sine
 * squiggle, the rest a straight track, with a round thumb. RTL-aware:
 * progress grows from the right edge.
 */
@Composable
private fun WavySeekBar(
    fraction: Float,
    isPlaying: Boolean,
    onScrub: (Float) -> Unit,
    onScrubFinished: (Float) -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val shown = dragFraction ?: fraction

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val value = 1f - (offset.x / size.width).coerceIn(0f, 1f)
                    onScrub(value)
                    onScrubFinished(value)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val value = 1f - (offset.x / size.width).coerceIn(0f, 1f)
                        dragFraction = value
                        onScrub(value)
                    },
                    onDragEnd = {
                        dragFraction?.let { onScrubFinished(it) }
                        dragFraction = null
                    },
                    onDragCancel = {
                        dragFraction?.let { onScrubFinished(it) }
                        dragFraction = null
                    }
                ) { change, _ ->
                    val value = 1f - (change.position.x / size.width).coerceIn(0f, 1f)
                    dragFraction = value
                    onScrub(value)
                }
            }
    ) {
        val centerY = size.height / 2f
        val progressX = size.width * (1f - shown.coerceIn(0f, 1f))
        // Remaining track (left of thumb in RTL).
        drawLine(
            color = trackColor,
            start = Offset(0f, centerY),
            end = Offset(progressX, centerY),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        // Played wavy portion (right of thumb in RTL).
        if (progressX < size.width) {
            val amplitude = if (isPlaying) 7f else 3f
            val wavelength = 46f
            val path = Path()
            var x = progressX
            path.moveTo(x, centerY)
            while (x < size.width) {
                val phase = (size.width - x) / wavelength * 2f * PI.toFloat()
                val y = centerY + sin(phase) * amplitude
                path.lineTo(x, y)
                x += 4f
            }
            path.lineTo(size.width, centerY)
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }
        // Thumb.
        drawCircle(
            color = activeColor,
            radius = 11f,
            center = Offset(progressX, centerY)
        )
        drawCircle(
            color = Color.White,
            radius = 4.5f,
            center = Offset(progressX, centerY)
        )
    }
}
