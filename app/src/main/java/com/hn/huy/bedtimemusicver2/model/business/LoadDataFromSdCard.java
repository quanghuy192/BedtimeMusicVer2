package com.hn.huy.bedtimemusicver2.model.business;

import android.content.Context;
import android.database.Cursor;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.HashMap;

public class LoadDataFromSdCard {
    public ArrayList<HashMap<String, String>> getList(Context context) {
        ArrayList<HashMap<String, String>> songs = new ArrayList<>();
        String[] projection = {MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.ARTIST};
        try (Cursor cursor = context.getContentResolver().query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection,
                MediaStore.Audio.Media.IS_MUSIC + "=1", null,
                MediaStore.Audio.Media.TITLE + " ASC")) {
            if (cursor == null) return songs;
            int title = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
            int id = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int artist = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
            while (cursor.moveToNext()) {
                long mediaId = cursor.getLong(id);
                HashMap<String, String> song = new HashMap<>();
                song.put("songTitle", cursor.getString(title));
                song.put("songPath", MediaStore.Audio.Media.EXTERNAL_CONTENT_URI + "/" + mediaId);
                song.put("songArtist", cursor.getString(artist));
                songs.add(song);
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
        return songs;
    }
}
