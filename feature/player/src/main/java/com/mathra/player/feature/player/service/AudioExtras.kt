package com.mathra.player.feature.player.service

import android.content.Context
import android.media.audiofx.Equalizer
import android.os.SystemClock
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Equalizer preset and sleep timer, shared by the player menu and the playback service. */
object AudioExtras {

    const val PRESET_OFF = -1
    private const val FILE = "audio_extras"
    private const val KEY_PRESET = "equalizer_preset"

    private var equalizer: Equalizer? = null

    private val presetNamesInternal = MutableStateFlow<List<String>>(emptyList())

    /** Names of the presets this device offers; empty when it has no equalizer. */
    val presetNames: StateFlow<List<String>> = presetNamesInternal.asStateFlow()

    private val presetInternal = MutableStateFlow(PRESET_OFF)
    val preset: StateFlow<Int> = presetInternal.asStateFlow()

    private val sleepAtInternal = MutableStateFlow<Long?>(null)

    /** [SystemClock.elapsedRealtime] at which playback pauses, or null when no timer is set. */
    val sleepAt: StateFlow<Long?> = sleepAtInternal.asStateFlow()

    fun attach(context: Context, audioSessionId: Int) {
        release()
        presetInternal.value = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getInt(KEY_PRESET, PRESET_OFF)
        try {
            val created = Equalizer(0, audioSessionId)
            equalizer = created
            presetNamesInternal.value = (0 until created.numberOfPresets.toInt())
                .map { created.getPresetName(it.toShort()) }
            apply(presetInternal.value)
        } catch (e: Exception) {
            e.printStackTrace()
            release()
        }
    }

    fun selectPreset(context: Context, preset: Int) {
        presetInternal.value = preset
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit { putInt(KEY_PRESET, preset) }
        apply(preset)
    }

    fun setSleepTimer(minutes: Int?) {
        sleepAtInternal.value = minutes?.let { SystemClock.elapsedRealtime() + it * 60_000L }
    }

    fun release() {
        equalizer?.release()
        equalizer = null
    }

    private fun apply(preset: Int) {
        val current = equalizer ?: return
        try {
            if (preset in presetNamesInternal.value.indices) {
                current.usePreset(preset.toShort())
                current.enabled = true
            } else {
                current.enabled = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
