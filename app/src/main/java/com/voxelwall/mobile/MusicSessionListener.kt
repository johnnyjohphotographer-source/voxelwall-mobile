package com.voxelwall.mobile

import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MusicSessionListener : NotificationListenerService() {
    private val controllers = mutableMapOf<String, MediaController>()
    private val callbacks = mutableMapOf<String, MediaController.Callback>()
    override fun onListenerConnected() { super.onListenerConnected(); refreshSessions() }
    override fun onNotificationPosted(sbn: StatusBarNotification) = refreshSessions()
    override fun onNotificationRemoved(sbn: StatusBarNotification) = refreshSessions()

    private fun refreshSessions() {
        try {
            val component = ComponentName(this, MusicSessionListener::class.java)
            val active = getSystemService(android.media.session.MediaSessionManager::class.java).getActiveSessions(component)
            active.forEach { controller ->
                val key = controller.sessionToken.toString()
                if (!controllers.containsKey(key)) {
                    val cb = object : MediaController.Callback() {
                        override fun onMetadataChanged(metadata: MediaMetadata?) { publish(controller) }
                        override fun onPlaybackStateChanged(state: android.media.session.PlaybackState?) { publish(controller) }
                    }
                    controllers[key] = controller; callbacks[key] = cb; controller.registerCallback(cb)
                }
                publish(controller)
            }
        } catch (_: SecurityException) { }
    }

    private fun publish(controller: MediaController) {
        val m = controller.metadata ?: return
        val title = m.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = (m.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: m.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)).orEmpty()
        if (title.isBlank()) return
        val prefs = getSharedPreferences("voxelwall_music", MODE_PRIVATE)
        val duration = m.getLong(MediaMetadata.METADATA_KEY_DURATION)
        prefs.edit().putString("title", title).putString("artist", artist)
            .putLong("duration", duration).putLong("position", controller.playbackState?.position ?: 0L)
            .putString("package", controller.packageName).apply()
        val bitmap = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: m.getBitmap(MediaMetadata.METADATA_KEY_ART)
        if (bitmap != null) try { openFileOutput("current_cover.jpg", MODE_PRIVATE).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) } } catch (_: Exception) {}
        val key = "$artist|$title"
        if (prefs.getString("lyrics_for", "") != key && artist.isNotBlank()) {
            prefs.edit().putString("lyrics_for", key).apply()
            Thread { LyricsCache.fetchAndStore(this, title, artist, duration) }.start()
        }
    }
}