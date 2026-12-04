package com.nuvio.app

private var morpheusIntroEnabledInMemory = true

internal actual fun morpheusIntroLoadEnabled(): Boolean = morpheusIntroEnabledInMemory

internal actual fun morpheusIntroSaveEnabled(enabled: Boolean) {
    morpheusIntroEnabledInMemory = enabled
}

internal actual fun playMorpheusIntroVideo(videoUri: String, onFinished: () -> Unit): Boolean = false
