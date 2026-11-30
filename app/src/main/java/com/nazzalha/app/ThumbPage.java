package com.nazzalha.app;

import com.yausername.youtubedl_android.YoutubeDL;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Ways to find a thumbnail link: page tags and JSON, oEmbed, and the download engine's own info.
public class ThumbPage {
    private static final int F = Pattern.CASE_INSENSITIVE;
    private static final Pattern[] PS = {
        Pattern.compile("<meta[^>]+(?:property|name)=[\"']og:image(?::secure_url)?[\"'][^>]+content=[\"']([^\"']+)[\"']", F),
        Pattern.compile("<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+(?:property|name)=[\"']og:image[\"']", F),
        Pattern.compile("<meta[^>]+(?:property|name)=[\"']twitter:image[\"'][^>]+content=[\"']([^\"']+)[\"']", F),
        Pattern.compile("\"(?:cover|originCover|thumbnailUrl|thumbnail_url)\"\\s*:\\s*\"(https?:[^\"]+)\"", F)
    };

    static String clean(String s) {
        return s.replace("\\u002F", "/").replace("\\u0026", "&").replace("\\/", "/").replace("&amp;", "&");
    }

    public static String find(String html) {
        for (Pattern p : PS) {
            Matcher m = p.matcher(html);
            if (m.find()) {
                String u = clean(m.group(1));
                if (u.startsWith("//")) u = "https:" + u;
                if (u.startsWith("http")) return u;
            }
        }
        return null;
    }

    public static String oembed(String url) {
        try {
            if (!url.contains("tiktok.com")) return null;
            String q = "https://www.tiktok.com/oembed?url=" + java.net.URLEncoder.encode(url, "UTF-8");
            String js = new String(ThumbLoad.get(q, 200000), "UTF-8");
            Matcher m = Pattern.compile("\"thumbnail_url\"\\s*:\\s*\"([^\"]+)\"").matcher(js);
            return m.find() ? clean(m.group(1)) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    // Asks yt-dlp for the video's info. Reflection keeps this safe if the engine API differs.
    public static String engine(String url) {
        try {
            Object yd = YoutubeDL.getInstance();
            Object info = yd.getClass().getMethod("getInfo", String.class).invoke(yd, url);
            Object t = info.getClass().getMethod("getThumbnail").invoke(info);
            return t == null ? null : t.toString();
        } catch (Throwable t) {
            return null;
        }
    }
}
