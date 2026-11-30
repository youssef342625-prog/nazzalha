package com.nazzalha.app;

import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.youtubedl_android.YoutubeDLResponse;

import kotlin.Unit;
import kotlin.jvm.functions.Function3;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.TreeMap;

// Asks yt-dlp for the video's real formats. Returns lines like {"720", "720p - حوالي 40 MB"}. Background thread only.
public class QualityInfo {
    static ArrayList<String[]> fetch(String url) throws Exception {
        YoutubeDLRequest req = new YoutubeDLRequest(url);
        req.addOption("--dump-single-json");
        req.addOption("--no-playlist");
        req.addOption("--skip-download");
        req.addOption("--no-warnings");
        YoutubeDLResponse r = YoutubeDL.getInstance().execute(req, "nazzalha-info", new Function3<Float, Long, String, Unit>() {
            @Override
            public Unit invoke(Float p, Long e, String l) {
                return Unit.INSTANCE;
            }
        });
        String out = r.getOut();
        JSONArray fs = new JSONObject(out).optJSONArray("formats");
        ArrayList<String[]> res = new ArrayList<String[]>();
        if (fs == null) return res;
        TreeMap<Integer, Long> vid = new TreeMap<Integer, Long>();
        TreeMap<Integer, Boolean> muxed = new TreeMap<Integer, Boolean>();
        long aud = 0;
        for (int i = 0; i < fs.length(); i++) {
            JSONObject f = fs.optJSONObject(i);
            if (f == null) continue;
            String vc = f.optString("vcodec", "none");
            long sz = f.optLong("filesize", 0);
            if (sz == 0) sz = f.optLong("filesize_approx", 0);
            if ((vc.equals("none") || vc.equals("null")) && sz > aud) aud = sz;
        }
        for (int i = 0; i < fs.length(); i++) {
            JSONObject f = fs.optJSONObject(i);
            if (f == null) continue;
            int h = f.optInt("height", 0);
            String vc = f.optString("vcodec", "none");
            String ac = f.optString("acodec", "none");
            long sz = f.optLong("filesize", 0);
            if (sz == 0) sz = f.optLong("filesize_approx", 0);
            boolean hasV = !vc.equals("none") && !vc.equals("null") && h > 0;
            boolean hasA = !ac.equals("none") && !ac.equals("null");
            if (hasV) {
                Long old = vid.get(h);
                if (old == null || sz > old) vid.put(h, sz);
                muxed.put(h, hasA || (muxed.get(h) != null && muxed.get(h)));
            }
        }
        for (Integer h : vid.descendingKeySet()) {
            long sz = vid.get(h);
            if (sz > 0 && !muxed.get(h)) sz += aud;
            String t = h + "p";
            if (sz > 0) t += " - حوالي " + (sz >= 1048576 ? (sz / 1048576) + " MB" : (sz / 1024) + " KB");
            res.add(new String[]{String.valueOf(h), t});
        }
        return res;
    }
}
