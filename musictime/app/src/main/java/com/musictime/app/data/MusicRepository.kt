package com.musictime.app.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val dateAddedSec: Long,
    val uri: Uri,
    val genre: String = "نامشخص",
    val folder: String = "حافظه گوشی",
    val mimeType: String = "",
    val bitrate: Int = 0,
    val customArtworkUri: Uri? = null
) {
    val artworkUri: Uri
        get() = customArtworkUri ?: ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )

    /** e.g. "64 kbps • MP3" or just "MP3"; empty when unknown. */
    val qualityLabel: String
        get() {
            val format = when {
                mimeType.contains("mpeg") || mimeType.contains("mp3") -> "MP3"
                mimeType.contains("mp4") || mimeType.contains("m4a") -> "M4A"
                mimeType.contains("flac") -> "FLAC"
                mimeType.contains("ogg") || mimeType.contains("opus") -> "OGG"
                mimeType.contains("wav") || mimeType.contains("x-wav") -> "WAV"
                mimeType.contains("aac") -> "AAC"
                else -> mimeType.substringAfterLast('/').uppercase()
            }
            val kbps = if (bitrate > 0) "${bitrate / 1000} kbps" else ""
            return listOf(kbps, format).filter { it.isNotBlank() }.joinToString(" • ")
        }
}

object MusicRepository {

    fun loadSongs(context: Context): List<Song> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE
        )
        if (Build.VERSION.SDK_INT >= 30) {
            projection += MediaStore.Audio.Media.GENRE
            projection += MediaStore.Audio.Media.BITRATE
        }
        if (Build.VERSION.SDK_INT >= 29) {
            projection += MediaStore.Audio.Media.RELATIVE_PATH
        } else {
            @Suppress("DEPRECATION")
            projection += MediaStore.Audio.Media.DATA
        }
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val songs = mutableListOf<Song>()

        context.contentResolver.query(
            collection,
            projection.toTypedArray(),
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            fun col(name: String) = cursor.getColumnIndex(name)
            val idCol = col(MediaStore.Audio.Media._ID)
            val titleCol = col(MediaStore.Audio.Media.TITLE)
            val artistCol = col(MediaStore.Audio.Media.ARTIST)
            val albumCol = col(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = col(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = col(MediaStore.Audio.Media.DURATION)
            val dateCol = col(MediaStore.Audio.Media.DATE_ADDED)
            val mimeCol = col(MediaStore.Audio.Media.MIME_TYPE)
            val genreCol = if (Build.VERSION.SDK_INT >= 30) col(MediaStore.Audio.Media.GENRE) else -1
            val bitrateCol = if (Build.VERSION.SDK_INT >= 30) col(MediaStore.Audio.Media.BITRATE) else -1
            val pathCol = if (Build.VERSION.SDK_INT >= 29) {
                col(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                @Suppress("DEPRECATION")
                col(MediaStore.Audio.Media.DATA)
            }

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val rawArtist = cursor.getString(artistCol)?.trim().orEmpty()
                val rawAlbum = cursor.getString(albumCol)?.trim().orEmpty()
                val rawGenre = if (genreCol >= 0) cursor.getString(genreCol)?.trim().orEmpty() else ""
                val rawPath = if (pathCol >= 0) cursor.getString(pathCol)?.trim().orEmpty() else ""
                val folder = rawPath
                    .trim('/')
                    .substringAfterLast('/')
                    .ifEmpty { "حافظه گوشی" }
                songs += Song(
                    id = id,
                    title = cursor.getString(titleCol)?.trim()?.ifEmpty { "بدون نام" } ?: "بدون نام",
                    artist = if (rawArtist.isEmpty() || rawArtist == "<unknown>") "هنرمند نامشخص" else rawArtist,
                    album = if (rawAlbum.isEmpty() || rawAlbum == "<unknown>") "آلبوم نامشخص" else rawAlbum,
                    albumId = cursor.getLong(albumIdCol),
                    durationMs = cursor.getLong(durationCol),
                    dateAddedSec = cursor.getLong(dateCol),
                    uri = ContentUris.withAppendedId(collection, id),
                    genre = if (rawGenre.isEmpty() || rawGenre == "<unknown>") "نامشخص" else rawGenre,
                    folder = folder,
                    mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else "",
                    bitrate = if (bitrateCol >= 0) cursor.getInt(bitrateCol) else 0
                )
            }
        }
        return songs
    }
}
