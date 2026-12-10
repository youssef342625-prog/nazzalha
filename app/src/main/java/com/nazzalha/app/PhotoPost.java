package com.nazzalha.app;

import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// A TikTok "photo post" (بوست صور) is a slideshow of pictures with a song and no video at all.
// The download engine finds no video inside it and falls back to the song, so the pictures never
// arrive. This reads the pictures from the post page itself and saves each one to the gallery.
// If the link is not a photo post it does nothing and returns false, so normal downloads are untouched.
public class PhotoPost {
    public interface Say {
        void say(String s);
    }

    private static final String UA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";
    private static final Pattern PAGE_DATA = Pattern.compile(
            "<script[^>]+id=[\"']__UNIVERSAL_DATA_FOR_REHYDRATION__[\"'][^>]*>(.*?)</script>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern POST_ID = Pattern.compile("/(?:photo|video)/([0-9]{15,25})");

    // true = the link was a photo post and it has been handled (nothing else should be downloaded).
    public static boolean download(Activity a, String url, Say say) {
        if (a == null || url == null || !url.toLowerCase().contains("tiktok.com")) return false;
        ArrayList<String> pics;
        String id;
        try {
            String[] pg = page(url);
            if (pg == null) return false;
            String post = idOf(pg[1]);
            if (post == null) post = idOf(url);
            JSONObject item = itemOf(pg[0], post);
            if (item == null) return false;
            pics = pictures(item);
            if (pics == null || pics.isEmpty()) return false;
            id = item.optString("id", "");
            if (id.length() == 0) id = String.valueOf(System.currentTimeMillis());
        } catch (Throwable t) {
            return false; // could not read it as a photo post - let the normal download run
        }
        int saved = 0;
        for (int i = 0; i < pics.size(); i++) {
            if (CancelBtn.cancelled) break;
            say.say("بنزّل الصور " + (i + 1) + " من " + pics.size());
            try {
                HttpURLConnection c = open(pics.get(i));
                byte[] data = readAll(c);
                if (data.length > 0) {
                    save(a, data, c.getContentType(), id + "_" + (i + 1));
                    saved++;
                }
            } catch (Throwable ignored) {
            }
        }
        if (CancelBtn.cancelled) {
            say.say("اتلغى التحميل");
            return true;
        }
        if (saved == 0) {
            say.say("فشل التحميل: البوست صور بس مقدرتش أنزّلهم. جرّب تاني.");
        } else if (saved == 1) {
            say.say("تم. الصورة في الصور/Nazzalha");
        } else {
            say.say("تم. " + saved + " صور في الصور/Nazzalha");
        }
        return true;
    }

    private static HttpURLConnection open(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(15000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept-Language", "ar,en;q=0.8");
        c.setRequestProperty("Referer", "https://www.tiktok.com/");
        int code = c.getResponseCode();
        if (code != 200) throw new Exception("HTTP " + code);
        return c;
    }

    private static byte[] readAll(HttpURLConnection c) throws Exception {
        InputStream is = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) {
            bo.write(buf, 0, n);
            if (bo.size() > 12000000) break;
        }
        is.close();
        return bo.toByteArray();
    }

    // {page html, final address after the short link redirects}
    private static String[] page(String url) throws Exception {
        HttpURLConnection c = open(url);
        String html = new String(readAll(c), "UTF-8");
        if (html.length() < 200) return null;
        return new String[]{html, String.valueOf(c.getURL())};
    }

    private static String idOf(String url) {
        Matcher m = POST_ID.matcher(url == null ? "" : url);
        if (m.find()) return m.group(1);
        return null;
    }

    // Finds the post itself in the page data. When we know the post id we only accept that exact
    // post, so a suggested/related post can never be downloaded by mistake.
    private static JSONObject itemOf(String html, String id) {
        Matcher m = PAGE_DATA.matcher(html);
        ArrayList<JSONObject> found = new ArrayList<JSONObject>();
        while (m.find()) {
            try {
                items(new JSONObject(m.group(1)), 0, found);
            } catch (Throwable ignored) {
            }
        }
        if (found.isEmpty()) return null;
        if (id != null) {
            for (int i = 0; i < found.size(); i++) {
                if (id.equals(found.get(i).optString("id", ""))) return found.get(i);
            }
            return null;
        }
        return found.size() == 1 ? found.get(0) : null;
    }

    private static void items(JSONObject o, int depth, ArrayList<JSONObject> out) {
        if (o == null || depth > 12) return;
        JSONObject it = o.optJSONObject("itemStruct");
        if (it != null) out.add(it);
        Iterator<String> it2 = o.keys();
        while (it2.hasNext()) {
            Object v = o.opt(it2.next());
            if (v instanceof JSONObject) items((JSONObject) v, depth + 1, out);
            else if (v instanceof JSONArray) items((JSONArray) v, depth + 1, out);
        }
    }

    private static void items(JSONArray arr, int depth, ArrayList<JSONObject> out) {
        if (arr == null || depth > 12) return;
        for (int i = 0; i < arr.length(); i++) {
            Object v = arr.opt(i);
            if (v instanceof JSONObject) items((JSONObject) v, depth + 1, out);
            else if (v instanceof JSONArray) items((JSONArray) v, depth + 1, out);
        }
    }

    private static ArrayList<String> pictures(JSONObject item) {
        JSONObject post = item.optJSONObject("imagePost");
        if (post == null) return null;
        JSONArray arr = post.optJSONArray("images");
        if (arr == null) return null;
        ArrayList<String> out = new ArrayList<String>();
        for (int i = 0; i < arr.length(); i++) {
            String u = urlOf(arr.optJSONObject(i));
            if (u != null && !out.contains(u)) out.add(u);
        }
        return out;
    }

    private static String urlOf(JSONObject pic) {
        if (pic == null) return null;
        String u = firstUrl(pic.optJSONObject("imageURL"));
        if (u != null) return u;
        return firstUrl(pic);
    }

    private static String firstUrl(JSONObject o) {
        if (o == null) return null;
        JSONArray list = o.optJSONArray("urlList");
        if (list != null) {
            for (int i = 0; i < list.length(); i++) {
                String s = list.optString(i, "");
                if (s.startsWith("http")) return s;
            }
        }
        Iterator<String> it = o.keys();
        while (it.hasNext()) {
            Object v = o.opt(it.next());
            String s = null;
            if (v instanceof JSONObject) s = firstUrl((JSONObject) v);
            else if (v instanceof JSONArray) s = firstUrl((JSONArray) v);
            if (s != null) return s;
        }
        return null;
    }

    private static String firstUrl(JSONArray a) {
        if (a == null) return null;
        for (int i = 0; i < a.length(); i++) {
            Object v = a.opt(i);
            if (v instanceof JSONObject) {
                String s = firstUrl((JSONObject) v);
                if (s != null) return s;
            } else if (v instanceof String && ((String) v).startsWith("http")) {
                return (String) v;
            }
        }
        return null;
    }

    private static String ext(String type, byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0x89 && d[1] == 'P') return ".png";
        if (d.length > 12 && d[0] == 'R' && d[1] == 'I' && d[8] == 'W') return ".webp";
        String t = type == null ? "" : type.toLowerCase();
        if (t.contains("png")) return ".png";
        if (t.contains("webp")) return ".webp";
        return ".jpg";
    }

    private static void save(Activity a, byte[] data, String type, String base) throws Exception {
        String e = ext(type, data);
        String name = "tiktok_" + base + e;
        String mime = e.equals(".png") ? "image/png" : e.equals(".webp") ? "image/webp" : "image/jpeg";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Nazzalha");
            Uri uri = a.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (uri == null) throw new Exception("مش قادر أحفظ الصورة");
            OutputStream os = a.getContentResolver().openOutputStream(uri);
            if (os == null) throw new Exception("مش قادر أحفظ الصورة");
            os.write(data);
            os.flush();
            os.close();
            HistoryStore.add(a, name);
            return;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Nazzalha");
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, name);
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(data);
        fo.close();
        HistoryStore.add(a, name);
    }
}
