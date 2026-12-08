package com.voxelwall.mobile

import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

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
        val key = "$artist|$title"
        val bitmap = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: m.getBitmap(MediaMetadata.METADATA_KEY_ART)
        if (bitmap != null) {
            try { openFileOutput("current_cover.jpg", MODE_PRIVATE).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) } } catch (_: Exception) {}
            prefs.edit().putString("cover_for", key).apply()
        } else if (artist.isNotBlank() && prefs.getString("cover_for", "") != key) {
            prefs.edit().putString("cover_for", key).apply()
            Thread { fetchArtwork(title, artist) }.start()
        }
        if (prefs.getString("lyrics_for", "") != key && artist.isNotBlank()) {
            prefs.edit().putString("lyrics_for", key).apply()
            Thread { LyricsCache.fetchAndStore(this, title, artist, duration) }.start()
        }
    }

    private fun fetchArtwork(title: String, artist: String) {
        try {
            val term = URLEncoder.encode("$artist $title", "UTF-8")
            val api = URL("https://itunes.apple.com/search?term=$term&entity=song&limit=5")
            val connection = api.openConnection() as HttpURLConnection
            connection.connectTimeout=7000; connection.readTimeout=7000
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            connection.disconnect()
            val results=json.optJSONArray("results") ?: return
            if(results.length()==0) return
            val artwork=results.optJSONObject(0)?.optString("artworkUrl100")?.replace("100x100bb","600x600bb") ?: return
            val imageConnection=URL(artwork).openConnection() as HttpURLConnection
            imageConnection.connectTimeout=7000; imageConnection.readTimeout=7000
            val bytes=imageConnection.inputStream.use { it.readBytes() }; imageConnection.disconnect()
            if(bytes.isNotEmpty()) openFileOutput("current_cover.jpg", MODE_PRIVATE).use { it.write(bytes) }
        } catch (_: Exception) { }
    }
}