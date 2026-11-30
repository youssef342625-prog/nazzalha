package com.nazzalha.app;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Finds and downloads a video's thumbnail. Call from a background thread only.
public class ThumbLoad {
    private static final Pattern YT = Pattern.compile("(?:youtu\\.be/|[?&]v=|shorts/|embed/)([A-Za-z0-9_-]{11})");
    private static final String UA = "Mozilla/5.0 (Linux; Android 12; Pixel 6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";

    static byte[] get(String u, int max) throws Exception {
        for (int hop = 0; hop < 6; hop++) {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(8000);
            c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept-Language", "en-US,en;q=0.8");
            int rc = c.getResponseCode();
            if (rc >= 300 && rc < 400) {
                String loc = c.getHeaderField("Location");
                if (loc == null) throw new Exception("no location");
                u = new URL(new URL(u), loc).toString();
                continue;
            }
            if (rc != 200) throw new Exception("http " + rc);
            InputStream in = c.getInputStream();
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[16384];
            int n;
            while ((n = in.read(b)) > 0 && o.size() < max) o.write(b, 0, n);
            in.close();
            return o.toByteArray();
        }
        throw new Exception("too many redirects");
    }static Bitmap decode(byte[] d) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(d, 0, d.length, o);
        int s = 1;
        while (o.outWidth / (s * 2) >= 800) s *= 2;
        o = new BitmapFactory.Options();
        o.inSampleSize = s;
        return BitmapFactory.decodeByteArray(d, 0, d.length, o);
    }

    static Bitmap fetch(String img) {
        try {
            if (img == null) return null;
            Bitmap b = decode(get(img, 4000000));
            return b != null && b.getWidth() > 100 ? b : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static Bitmap load(String url) {
        try {
            Matcher y = YT.matcher(url);
            if (y.find()) {
                String id = y.group(1);
                Bitmap b = fetch("https://i.ytimg.com/vi/" + id + "/maxresdefault.jpg");
                if (b == null) b = fetch("https://i.ytimg.com/vi/" + id + "/mqdefault.jpg");
                if (b != null) return b;
            }
            Bitmap b = null;
            try {
                b = fetch(ThumbPage.find(new String(get(url, 900000), "UTF-8")));
            } catch (Throwable ignored) {
            }
            if (b == null) b = fetch(ThumbPage.oembed(url));
            if (b == null) b = fetch(ThumbPage.engine(url));
            return b;
        } catch (Throwable t) {
            return null;
        }
    }
}
