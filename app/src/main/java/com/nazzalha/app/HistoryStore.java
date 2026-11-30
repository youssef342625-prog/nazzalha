package com.nazzalha.app;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;

public class HistoryStore {
    // Links waiting for their turn (the download queue) and whether a download is running.
    static final ArrayList<String> pending = new ArrayList<String>();
    static volatile boolean downloading = false;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("hist", Context.MODE_PRIVATE);
    }

    // Each entry is "time<TAB>name", newest first, at most 100.
    static ArrayList<String[]> list(Context c) {
        ArrayList<String[]> out = new ArrayList<String[]>();
        String raw = sp(c).getString("list", "");
        String[] lines = raw.split("\n");
        for (int i = 0; i < lines.length; i++) {
            int t = lines[i].indexOf('\t');
            if (t > 0) out.add(new String[]{lines[i].substring(0, t), lines[i].substring(t + 1)});
        }
        return out;
    }

    private static void write(Context c, ArrayList<String[]> l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size() && i < 100; i++) sb.append(l.get(i)[0]).append('\t').append(l.get(i)[1]).append('\n');
        sp(c).edit().putString("list", sb.toString()).apply();
    }

    static void add(Context c, String name) {
        try {
            ArrayList<String[]> l = list(c);
            String clean = name.replace('\t', ' ').replace('\n', ' ');
            l.add(0, new String[]{String.valueOf(System.currentTimeMillis()), clean});
            write(c, l);
        } catch (Throwable ignored) {
        }
    }

    static void remove(Context c, String time, String name) {
        ArrayList<String[]> l = list(c);
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i)[0].equals(time) && l.get(i)[1].equals(name)) {
                l.remove(i);
                break;
            }
        }
        write(c, l);
    }

    static Uri base(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".opus")) return MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".gif")) return MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        return MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
    }

    static String mime(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".mp3")) return "audio/mpeg";
        if (n.endsWith(".m4a") || n.endsWith(".opus")) return "audio/*";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".webp")) return "image/webp";
        if (n.endsWith(".gif")) return "image/gif";
      if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".webm")) return "video/webm";
        return "video/mp4";
    }

    // Finds the saved file in the phone's media store by its name (newest match). null if it is gone.
    static Uri find(Context c, String name) {
        try {
            Uri b = base(name);
            Cursor cur = c.getContentResolver().query(b, new String[]{MediaStore.MediaColumns._ID},
                    MediaStore.MediaColumns.DISPLAY_NAME + "=?", new String[]{name}, MediaStore.MediaColumns.DATE_ADDED + " DESC");
            if (cur == null) return null;
            try {
                if (cur.moveToFirst()) return ContentUris.withAppendedId(b, cur.getLong(0));
            } finally {
                cur.close();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static void delete(Context c, String name) {
        try {
            Uri u = find(c, name);
            if (u != null) {
                ContentResolver r = c.getContentResolver();
                r.delete(u, null, null);
            }
        } catch (Throwable ignored) {
        }
    }
}
