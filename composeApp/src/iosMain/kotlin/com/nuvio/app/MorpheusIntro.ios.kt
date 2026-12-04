package com.nuvio.app

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSSelectorFromString
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.QuartzCore.CATransaction
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UITapGestureRecognizer
import platform.UIKit.UIView
import platform.UIKit.UIViewAutoresizingFlexibleHeight
import platform.UIKit.UIViewAutoresizingFlexibleWidth
import platform.UIKit.UIWindow
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSObject
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

private const val IntroEnabledKey = "morpheus_intro_enabled"

internal actual fun morpheusIntroLoadEnabled(): Boolean {
    val defaults = NSUserDefaults.standardUserDefaults
    return if (defaults.objectForKey(IntroEnabledKey) != null) defaults.boolForKey(IntroEnabledKey) else true
}

internal actual fun morpheusIntroSaveEnabled(enabled: Boolean) {
    NSUserDefaults.standardUserDefaults.setBool(enabled, forKey = IntroEnabledKey)
}

private class IntroTapTarget(private val onTap: () -> Unit) : NSObject() {
    @ObjCAction
    fun tapped() {
        onTap()
    }
}

private var activeIntroTarget: IntroTapTarget? = null
private var activeIntroPlayer: AVPlayer? = null

@OptIn(ExperimentalForeignApi::class)
internal actual fun playMorpheusIntroVideo(videoUri: String, onFinished: () -> Unit): Boolean {
    val url = NSURL.URLWithString(videoUri) ?: return false
    val window = UIApplication.sharedApplication.windows.firstOrNull() as? UIWindow ?: return false

    val item = AVPlayerItem(uRL = url)
    val player = AVPlayer(playerItem = item)
    val overlay = UIView(frame = window.bounds)
    overlay.backgroundColor = UIColor.blackColor
    overlay.autoresizingMask = UIViewAutoresizingFlexibleWidth or UIViewAutoresizingFlexibleHeight
    val layer = AVPlayerLayer.playerLayerWithPlayer(player)
    layer.frame = window.bounds
    layer.videoGravity = AVLayerVideoGravityResizeAspectFill
    overlay.layer.addSublayer(layer)
    window.addSubview(overlay)

    var finished = false
    fun finish() {
        if (finished) return
        finished = true
        UIView.animateWithDuration(
            duration = 0.25,
            animations = { overlay.alpha = 0.0 },
            completion = {
                player.pause()
                overlay.removeFromSuperview()
                activeIntroTarget = null
                activeIntroPlayer = null
            },
        )
        onFinished()
    }

    val target = IntroTapTarget { finish() }
    activeIntroTarget = target
    activeIntroPlayer = player
    overlay.addGestureRecognizer(
        UITapGestureRecognizer(target = target, action = NSSelectorFromString("tapped")),
    )
    NSNotificationCenter.defaultCenter.addObserverForName(
        name = AVPlayerItemDidPlayToEndTimeNotification,
        `object` = item,
        queue = NSOperationQueue.mainQueue,
        usingBlock = { _ -> finish() },
    )
    // Safety net: never hold the launch screen longer than the intro length plus a margin.
    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, 6_000_000_000L),
        dispatch_get_main_queue(),
    ) { finish() }
    player.play()
    return true
}
