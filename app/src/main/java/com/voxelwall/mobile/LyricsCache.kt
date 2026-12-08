package com.voxelwall.mobile

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object LyricsCache {
    fun fetchAndStore(context: Context, title: String, artist: String, durationMs: Long) {
        try {
            val url = "https://lrclib.net/api/search?track_name=${URLEncoder.encode(title,"UTF-8")}&artist_name=${URLEncoder.encode(artist,"UTF-8")}"
            val c = URL(url).openConnection() as HttpURLConnection
            c.connectTimeout = 7000; c.readTimeout = 7000; c.setRequestProperty("User-Agent","VoxelWallMobile/1.0")
            val array = JSONArray(c.inputStream.bufferedReader().use { it.readText() }); c.disconnect()
            var lyrics = ""; var best = Long.MAX_VALUE
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val candidate = item.optString("syncedLyrics")
                if (candidate.isBlank()) continue
                val diff = kotlin.math.abs(item.optLong("duration") * 1000L - durationMs)
                if (diff < best) { best = diff; lyrics = candidate }
            }
            if (lyrics.isNotBlank()) context.getSharedPreferences("voxelwall_music", Context.MODE_PRIVATE).edit().putString("lyrics",lyrics).putString("lyrics_title","$artist|$title").apply()
        } catch (_: Exception) { }
    }

    fun currentLine(lrc: String?, positionMs: Long): String {
        if (lrc.isNullOrBlank()) return "Lyrics not available"
        var active = ""
        val regex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?](.*)""")
        lrc.lineSequence().forEach { line ->
            val m = regex.find(line) ?: return@forEach
            val t = (m.groupValues[1].toLong()*60 + m.groupValues[2].toLong())*1000 +
                m.groupValues[3].padEnd(3,'0').take(3).toLongOrNull().let { it ?: 0L }
            if (t <= positionMs) active = m.groupValues[4].trim()
        }
        return active.ifBlank { "♪" }
    }
}