package com.voxelwall.mobile

import android.content.Context
import android.provider.MediaStore

data class LocalTrack(val title: String, val artist: String, val album: String)
object LocalMusic {
    fun scan(context: Context): List<LocalTrack> {
        val tracks = mutableListOf<LocalTrack>()
        val projection = arrayOf(MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST,MediaStore.Audio.Media.ALBUM)
        context.contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,projection,
            "${MediaStore.Audio.Media.IS_MUSIC}=1",null,MediaStore.Audio.Media.TITLE+" ASC")?.use { c ->
            val ti=c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE); val ar=c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST); val al=c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            while(c.moveToNext()) tracks.add(LocalTrack(c.getString(ti) ?: "",c.getString(ar) ?: "",c.getString(al) ?: ""))
        }
        return tracks
    }
}