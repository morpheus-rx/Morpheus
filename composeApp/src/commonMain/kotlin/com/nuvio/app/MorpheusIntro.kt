package com.nuvio.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal expect fun morpheusIntroLoadEnabled(): Boolean

internal expect fun morpheusIntroSaveEnabled(enabled: Boolean)

/** Plays the Morpheus launch intro (video + sound) full screen. Returns false if it could not start. */
internal expect fun playMorpheusIntroVideo(videoUri: String, onFinished: () -> Unit): Boolean

internal object MorpheusIntroSettings {
    private val _enabled = MutableStateFlow(morpheusIntroLoadEnabled())
    val enabled: StateFlow<Boolean> = _enabled

    fun setEnabled(value: Boolean) {
        morpheusIntroSaveEnabled(value)
        _enabled.value = value
    }
}
