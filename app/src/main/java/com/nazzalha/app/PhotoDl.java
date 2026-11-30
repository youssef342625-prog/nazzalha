package com.nazzalha.app;

import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhotoDl {
    private static volatile boolean busy = false;
    private static final String UA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";

    private static void say(final Activity a, final TextView st, final String s) {
        a.runOnUiThread(new Runnable() {
            public void run() {
                if (st != null) st.setText(s);
            }
        });
    }

    private static HttpURLConnection open(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept-Language", "ar,en;q=0.8");
        int code = c.getResponseCode();
        if (code != 200) throw new Exception("HTTP " + code);
        return c;
    }

    private static boolean isImage(HttpURLConnection c) {
        String t = c.getContentType();
        return t != null && t.toLowerCase().startsWith("image/");
    }

    private static String ext(String type) {
        String t = type.toLowerCase();
        if (t.contains("png")) return ".png";
        if (t.contains("webp")) return ".webp";
        if (t.contains("gif")) return ".gif";
        return ".jpg";
    }

    private static String meta(String html, String prop) {
        Matcher m = Pattern.compile("<meta[^>]+property=[\"']" + prop + "[\"'][^>]*content=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
        if (m.find()) return m.group(1).replace("&amp;", "&");
        m = Pattern.compile("<meta[^>]+content=[\"']([^\"']+)[\"'][^>]*property=[\"']" + prop + "[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
        if (m.find()) return m.group(1).replace("&amp;", "&");
        return null;
    }

    private static byte[] readAll(HttpURLConnection c, int max) throws Exception {
        InputStream is = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) {
            bo.write(buf, 0, n);
            if (bo.size() > max) break;
        }
        is.close();
        return bo.toByteArray();
    }

    private static String save(Activity a, byte[] data, String type) throws Exception {
String name = "photo_" + System.currentTimeMillis() + ext(type);
        String mime = name.endsWith(".png") ? "image/png" : name.endsWith(".webp") ? "image/webp" : name.endsWith(".gif") ? "image/gif" : "image/jpeg";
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
            return "الصور/Nazzalha";
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Nazzalha");
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, name);
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(data);
        fo.close();
        return f.getAbsolutePath();
    }

    public static void start(final Activity a, EditText in, final TextView st) {
        Matcher um = Pattern.compile("https?://\\S+").matcher(in.getText().toString());
        if (!um.find()) {
            say(a, st, "مفيش رابط صحيح. لازم يبدأ بـ http أو https");
            return;
        }
        final String url = um.group();
        if (busy) {
            say(a, st, "في عملية شغالة دلوقتي. استنى تخلص.");
            return;
        }
        busy = true;
        say(a, st, "جاري تحميل الصورة...");
        new Thread(new Runnable() {
            public void run() {
                try {
                    HttpURLConnection c = open(url);
                    if (!isImage(c)) {
                        String html = new String(readAll(c, 2000000), "UTF-8");
                        String img = meta(html, "og:image");
                        if (img == null) {
                            say(a, st, "مقدرتش ألاقي صورة في الرابط. لو البوست خاص أو محتاج تسجيل دخول مش هيشتغل.");
                            return;
                        }
                        if (meta(html, "og:video") != null) {
                            say(a, st, "الرابط ده فيديو. استخدم زر تحميل بدل صورة.");
                            return;
                        }
                        c = open(img);
                        if (!isImage(c)) {
                            say(a, st, "الرابط ده مش صورة.");
                            return;
                        }
                    }
                    String type = c.getContentType();
                    byte[] data = readAll(c, 40000000);
                    if (data.length == 0) {
say(a, st, "الصورة فاضية. جرّب رابط تاني.");
                        return;
                    }
                    String where = save(a, data, type);
                    say(a, st, "تم. الصورة في " + where);
                } catch (Throwable t) {
                    String m = t.getMessage();
                    if (m == null) m = t.getClass().getSimpleName();
                    if (m.length() > 120) m = m.substring(0, 120);
                    say(a, st, "فشل تحميل الصورة: " + m);
                } finally {
                    busy = false;
                }
            }
        }).start();
    }
}
