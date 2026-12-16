package com.glassmusic.app.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.view.KeyEvent

/**
 * Forwards media button events (Bluetooth/headset) to [GlassMusicService], which extends
 * MediaSessionService and handles ACTION_MEDIA_BUTTON intents in its onStartCommand.
 */
class MediaButtonReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MEDIA_BUTTON) return
        val keyEvent = intent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT) ?: return
        if (keyEvent.action != KeyEvent.ACTION_DOWN) return
        val serviceIntent = Intent(context, GlassMusicService::class.java).apply {
            action = Intent.ACTION_MEDIA_BUTTON
            putExtra(Intent.EXTRA_KEY_EVENT, keyEvent)
        }
        runCatching { context.startForegroundService(serviceIntent) }
            .onFailure { runCatching { context.startService(serviceIntent) } }
    }
}
