package com.musictime.app.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.musictime.app.data.Song

class PlayerState {
    var player by mutableStateOf<Player?>(null)
        private set
    var currentSongId by mutableStateOf<Long?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set
    var shuffle by mutableStateOf(false)
        private set
    var repeatMode by mutableIntStateOf(Player.REPEAT_MODE_OFF)
        private set

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            refresh()
        }
    }

    fun attach(newPlayer: Player) {
        player?.removeListener(listener)
        player = newPlayer
        newPlayer.addListener(listener)
        refresh()
    }

    fun detach() {
        player?.removeListener(listener)
        player = null
    }

    fun refresh() {
        val p = player ?: return
        currentSongId = p.currentMediaItem?.mediaId?.toLongOrNull()
        isPlaying = p.isPlaying
        durationMs = if (p.duration > 0) p.duration else 0L
        positionMs = p.currentPosition.coerceAtLeast(0L)
        shuffle = p.shuffleModeEnabled
        repeatMode = p.repeatMode
    }

    fun playQueue(songs: List<Song>, startIndex: Int) {
        val p = player ?: return
        if (songs.isEmpty() || startIndex !in songs.indices) return
        val items = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(song.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(song.artworkUri)
                        .build()
                )
                .build()
        }
        queueSongIds = songs.map { it.id }
        p.setMediaItems(items, startIndex, 0L)
        p.prepare()
        p.play()
        refresh()
    }

    var queueSongIds by mutableStateOf<List<Long>>(emptyList())
        private set

    fun playShuffled(songs: List<Song>) {
        if (songs.isEmpty()) return
        val shuffled = songs.shuffled()
        playQueue(shuffled, 0)
        player?.shuffleModeEnabled = true
        refresh()
    }

    /** Remove a deleted song from the queue; playback moves to the next item. */
    fun removeSong(songId: Long) {
        val p = player ?: run {
            queueSongIds = queueSongIds - songId
            return
        }
        for (index in p.mediaItemCount - 1 downTo 0) {
            if (p.getMediaItemAt(index).mediaId == songId.toString()) {
                p.removeMediaItem(index)
            }
        }
        queueSongIds = queueSongIds - songId
        refresh()
    }

    /** Refresh title/artist/artwork of queued items after an in-app edit. */
    fun updateSongMetadata(song: Song) {
        val p = player ?: return
        for (index in 0 until p.mediaItemCount) {
            val item = p.getMediaItemAt(index)
            if (item.mediaId == song.id.toString()) {
                val updated = item.buildUpon()
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(song.title)
                            .setArtist(song.artist)
                            .setAlbumTitle(song.album)
                            .setArtworkUri(song.artworkUri)
                            .build()
                    )
                    .build()
                p.replaceMediaItem(index, updated)
            }
        }
        refresh()
    }

    fun togglePlayPause() {
        val p = player ?: return
        if (p.isPlaying) {
            p.pause()
        } else {
            if (p.playbackState == Player.STATE_ENDED) p.seekTo(0L)
            p.play()
        }
    }

    fun next() {
        player?.seekToNextMediaItem()
    }

    fun previous() {
        val p = player ?: return
        if (p.currentPosition > 3_000L) p.seekTo(0L) else p.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
        this.positionMs = positionMs
    }

    fun toggleShuffle() {
        val p = player ?: return
        p.shuffleModeEnabled = !p.shuffleModeEnabled
        refresh()
    }

    fun cycleRepeat() {
        val p = player ?: return
        p.repeatMode = when (p.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        refresh()
    }
}
