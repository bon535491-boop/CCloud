package com.musictime.app.player

import android.content.Context
import android.media.audiofx.Equalizer
import com.musictime.app.data.Prefs

/**
 * Holds the platform [Equalizer] attached to the player's audio session and
 * applies the persisted settings. All calls are best-effort: some devices
 * restrict audio effects, in which case playback simply continues flat.
 */
object EqualizerManager {

    private var equalizer: Equalizer? = null

    fun attach(audioSessionId: Int, context: Context) {
        release()
        equalizer = runCatching { Equalizer(0, audioSessionId) }.getOrNull()
        apply(context)
    }

    fun apply(context: Context) {
        val eq = equalizer ?: return
        val prefs = Prefs(context)
        runCatching {
            eq.enabled = prefs.equalizerEnabled
            if (prefs.equalizerEnabled) {
                val levels = prefs.equalizerLevels()
                val range = eq.bandLevelRange
                for (band in 0 until eq.numberOfBands.toInt()) {
                    val level = levels.getOrElse(band) { 0 }
                        .coerceIn(range[0].toInt(), range[1].toInt())
                    eq.setBandLevel(band.toShort(), level.toShort())
                }
            }
        }
    }

    fun bandCount(): Int = runCatching { equalizer?.numberOfBands?.toInt() ?: 5 }.getOrDefault(5)

    fun bandRange(): IntRange {
        val range = runCatching { equalizer?.bandLevelRange }.getOrNull()
        return if (range != null && range.size == 2) {
            range[0].toInt()..range[1].toInt()
        } else {
            -1500..1500
        }
    }

    fun centerFrequencyHz(band: Int): Int =
        runCatching { (equalizer?.getCenterFreq(band.toShort()) ?: 0) / 1000 }.getOrDefault(0)

    fun release() {
        runCatching { equalizer?.release() }
        equalizer = null
    }
}
