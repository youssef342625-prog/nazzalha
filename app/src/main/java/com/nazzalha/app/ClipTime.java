package com.nazzalha.app;

// Turns the two typed times (ss, m:ss or h:mm:ss) into a yt-dlp section.
public class ClipTime {
    // "ss", "m:ss" or "h:mm:ss" to seconds; -1 if not valid.
    static long parse(String s) {
        try {
            String[] p = s.trim().split(":");
            if (p.length > 3) return -1;
            long v = 0;
            for (int i = 0; i < p.length; i++) {
                long n = Long.parseLong(p[i].trim());
                if (n < 0) return -1;
                v = v * 60 + n;
            }
            return v;
        } catch (Throwable t) {
            return -1;
        }
    }

    // null = everything; "!" = wrong times; else like "*90-165".
    static String make(String fs, String ts) {
        String f = fs.trim();
        String t = ts.trim();
        if (f.length() == 0 && t.length() == 0) return null;
        long s = f.length() == 0 ? 0 : parse(f);
        long e = t.length() == 0 ? -2 : parse(t);
        if (s < 0 || e == -1) return "!";
        if (e != -2 && e <= s) return "!";
        return "*" + s + "-" + (e == -2 ? "inf" : String.valueOf(e));
    }
}
