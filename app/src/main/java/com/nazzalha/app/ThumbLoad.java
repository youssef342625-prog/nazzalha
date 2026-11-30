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
    private static final Pattern OG = Pattern.compile("<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final Pattern OG2 = Pattern.compile("<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+property=[\"']og:image[\"']", Pattern.CASE_INSENSITIVE);

    static byte[] get(String u, int max) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");
        if (c.getResponseCode() != 200) throw new Exception("http " + c.getResponseCode());
        InputStream in = c.getInputStream();
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) > 0 && o.size() < max) o.write(b, 0, n);
        in.close();
        return o.toByteArray();
    }

    static Bitmap decode(byte[] d) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(d, 0, d.length, o);
        int s = 1;
        while (o.outWidth / (s * 2) >= 800) s *= 2;
        o = new BitmapFactory.Options();
        o.inSampleSize = s;
        return BitmapFactory.decodeByteArray(d, 0, d.length, o);
    }

    public static Bitmap load(String url) {
        try {
            Matcher y = YT.matcher(url);
            if (y.find()) {
                String id = y.group(1);
                String[] names = {"maxresdefault", "mqdefault"};
                for (String nm : names) {
                    try {
                        Bitmap bm = decode(get("https://i.ytimg.com/vi/" + id + "/" + nm + ".jpg", 3000000));
                        if (bm != null && bm.getWidth() > 200) return bm;
                    } catch (Throwable ignored) {
                    }
                }
                return null;
            }
            String html = new String(get(url, 300000), "UTF-8");
            Matcher m = OG.matcher(html);
            String img = m.find() ? m.group(1) : null;
            if (img == null) {
                m = OG2.matcher(html);
                if (m.find()) img = m.group(1);
            }
            if (img == null) return null;
            img = img.replace("&amp;", "&");
            if (img.startsWith("//")) img = "https:" + img;
            if (!img.startsWith("http")) return null;
            return decode(get(img, 3000000));
        } catch (Throwable t) {
            return null;
        }
    }
}
