package com.nazzalha.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AboutPage {
    // Change these two lines to change what the About page shows.
    static final String DEV_NAME = "Rn Youssef elsayed";
    static final String DEV_ROLE = "مطوّر التطبيق";

    static final String REPO = "youssef342625-prog/nazzalha";
    static final String API_URL = "https://api.github.com/repos/" + REPO + "/releases/tags/latest";
    static final String APK_URL = "https://github.com/" + REPO + "/releases/download/latest/Nazzalha.apk";
    static final String REPO_URL = "https://github.com/" + REPO;

    private final Activity act;
    private final float d;
    private Typeface tf;
    private TextView updateText;
    private Button updateBtn;
    private int localCode = 0;
    private String localName = "";

    private AboutPage(Activity a) {
        act = a;
        d = a.getResources().getDisplayMetrics().density;
        try {
            tf = Typeface.createFromAsset(a.getAssets(), "font.ttf");
        } catch (Throwable t) {
            tf = Typeface.DEFAULT_BOLD;
        }
    }

    private int dp(float v) {
        return (int) (v * d + 0.5f);
    }

    private static class Cut extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float cut;
        private final boolean hasLine;
        Cut(int color, int stroke, float cutPx, float strokePx) {
            fill.setColor(color);
            hasLine = stroke != 0;
            line.setColor(stroke);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(strokePx);
            cut = cutPx;
        }
        @Override
        public void draw(Canvas c) {
            Rect r = getBounds();
            float in = hasLine ? line.getStrokeWidth() / 2f : 0f;
            float l = r.left + in;
            float t = r.top + in;
            float rt = r.right - in;
            float b = r.bottom - in;
            path.reset();
            path.moveTo(l, t);
            path.lineTo(rt - cut, t);
            path.lineTo(rt, t + cut);
            path.lineTo(rt, b);
            path.lineTo(l + cut, b);
            path.lineTo(l, b - cut);
            path.close();
            c.drawPath(path, fill);
            if (hasLine) c.drawPath(path, line);
        }
        @Override public void setAlpha(int a) { fill.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter f) { fill.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
  private TextView tv(String s, float sp, int color) {
        TextView t = new TextView(act);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        t.setGravity(Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        return t;
    }

    private LinearLayout card(int fill, int line) {
        LinearLayout l = new LinearLayout(act);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(new Cut(fill, line, dp(22), dp(1.5f)));
        l.setPadding(dp(18), dp(16), dp(18), dp(16));
        return l;
    }

    private LinearLayout.LayoutParams gap() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(14), 0, 0);
        return lp;
    }

    private void row(LinearLayout parent, String label, String value) {
        LinearLayout r = new LinearLayout(act);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        r.setPadding(0, dp(6), 0, dp(6));
        TextView a = tv(label, 15, Ui.YEL);
        TextView b = tv(value, 15, Ui.WHITE);
        b.setGravity(Gravity.LEFT);
        r.addView(a, new LinearLayout.LayoutParams(0, -2, 1f));
        r.addView(b, new LinearLayout.LayoutParams(0, -2, 1f));
        parent.addView(r);
    }

    private View page() {
        try {
            android.content.pm.PackageInfo pi = act.getPackageManager().getPackageInfo(act.getPackageName(), 0);
            localCode = pi.versionCode;
            localName = pi.versionName == null ? "" : pi.versionName;
        } catch (Throwable t) {
            localName = "?";
        }
        ScrollView sv = new ScrollView(act);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Ui.BG);
        LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(18), dp(40), dp(18), dp(20));
        sv.addView(col, new ViewGroup.LayoutParams(-1, -2));

        col.addView(tv("عن المطوّر", 28, Ui.WHITE));

        LinearLayout c1 = card(Ui.YEL, 0);
        c1.addView(tv(DEV_NAME, 32, 0xFF000000));
        c1.addView(tv(DEV_ROLE, 15, 0xCC000000));
        TextView with = tv("شكر وتقدير", 13, 0xCC000000);
        with.setPadding(0, dp(12), 0, 0);
        c1.addView(with);
        c1.addView(tv("omar mansour", 20, 0xFF000000));
        c1.addView(tv("mohamed osama", 20, 0xFF000000));
        col.addView(c1, gap());

        LinearLayout c2 = card(Ui.CARD, Ui.LINE);
        row(c2, "التطبيق", "نزّلها");
        row(c2, "الإصدار", "v" + localName + " (" + localCode + ")");
        row(c2, "الاستخدام", "للفيديوهات اللي ملكك أو عندك حقوقها");
        col.addView(c2, gap());

        LinearLayout c3 = card(Ui.CARD, Ui.LINE);
        c3.addView(tv("التحديثات", 15, Ui.YEL));
        updateText = tv("جاري الفحص...", 16, Ui.WHITE);
        updateText.setPadding(0, dp(6), 0, dp(6));
        c3.addView(updateText);
        updateBtn = button("افحص التحديث");
        updateBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                checkUpdate();
            }
        });
        c3.addView(updateBtn, new LinearLayout.LayoutParams(-1, -2));
        col.addView(c3, gap());

        String contact = "واتساب: 01121631594";
        LinearLayout c4 = card(Ui.CARD, Ui.LINE);
        c4.addView(tv("المشاكل والشكاوي", 15, Ui.YEL));
        TextView issueText = tv("لو واجهتك أي مشكلة في التطبيق، صوّر الشاشة وابعتها لي." + (contact.length() > 0 ? "\n" + contact : ""), 16, Ui.WHITE);
        issueText.setPadding(0, dp(6), 0, 0);
        c4.addView(issueText);
        col.addView(c4, gap());
        View spacer = new View(act);
        col.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));
        TextView by = tv("Made by Youssef", 13, Ui.GRAY);
      by.setGravity(Gravity.CENTER);
        by.setPadding(0, dp(24), 0, 0);
        col.addView(by);
        TextView dua = tv("ولا تستخدمه فيما لا يرضي الله", 13, Ui.GRAY);
        dua.setGravity(Gravity.CENTER);
        col.addView(dua);
        checkUpdate();
        return sv;
    }

    private Button button(String s) {
        Button b = new Button(act);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(Ui.YEL);
        b.setTypeface(tf);
        b.setStateListAnimator(null);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(10), dp(12), dp(10), dp(12));
        b.setBackground(new Cut(0xFF1D1E20, Ui.LINE, dp(12), dp(1.5f)));
        return b;
    }

    private void open(String url) {
        try {
            act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable ignored) {
        }
    }

    private void setUpdate(final String s, final boolean canGet) {
        act.runOnUiThread(new Runnable() {
            public void run() {
                updateText.setText(s);
                updateBtn.setText(canGet ? "نزّل التحديث" : "افحص التحديث");
                updateBtn.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (canGet) open(APK_URL);
                        else checkUpdate();
                    }
                });
            }
        });
    }

    private String fetch(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) Nazzalha");
        int code = c.getResponseCode();
        if (code != 200) throw new Exception("HTTP " + code);
        BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line).append('\n');
        br.close();
        return sb.toString();
    }

    private void checkUpdate() {
        updateText.setText("جاري الفحص...");
        new Thread(new Runnable() {
            public void run() {
                String[] urls = {
                        API_URL,
                        "https://github.com/" + REPO + "/releases/tag/latest",
                        "https://raw.githubusercontent.com/" + REPO + "/main/.github/workflows/build.yml"
                };
                String err = "";
                for (int i = 0; i < urls.length; i++) {
                    try {
                        String body = fetch(urls[i]);
                        String rName = null;
                        int rCode = -1;
                        Matcher m = Pattern.compile("Nazzalha ([0-9.]+) \\(code ([0-9]+)\\)").matcher(body);
                        if (m.find()) {
                            rName = m.group(1);
                            rCode = Integer.parseInt(m.group(2));
                        } else {
                            Matcher m2 = Pattern.compile("versionCode ([0-9]+)\\s+versionName '([0-9.]+)'").matcher(body);
                            if (m2.find()) {
                                rCode = Integer.parseInt(m2.group(1));
                                rName = m2.group(2);
                            }
                        }
                        if (rName == null) {
                            err = "no version found";
                            continue;
                        }
                        if (rCode > localCode) {
                            setUpdate("في تحديث جديد: v" + rName + ". نزّله وثبّته فوق القديم.", true);
                        } else {
                            setUpdate("أنت على آخر إصدار.", false);
                        }
                        return;
                    } catch (Throwable t) {
                        err = t.getClass().getSimpleName() + " " + t.getMessage();
                    }
                }
                if (err.length() > 70) err = err.substring(0, 70);
                setUpdate("مقدرتش أفحص التحديث.\n" + err, false);
            }
        }).start();
    }
    // Puts the download page and the About page together with a bottom tab bar.
    public static View wrap(final Activity a, View download) {
        AboutPage ap = new AboutPage(a);
        final View about = ap.page();
        about.setVisibility(View.GONE);
        LinearLayout outer = new LinearLayout(a);
      outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(Ui.BG);
        FrameLayout content = new FrameLayout(a);
        content.addView(download, new FrameLayout.LayoutParams(-1, -1));
        content.addView(about, new FrameLayout.LayoutParams(-1, -1));
        outer.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setBackgroundColor(0xFF101011);
        final TextView t1 = ap.tab("تحميل");
        final TextView t2 = ap.tab("عن التطبيق");
        bar.addView(t1, new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(t2, new LinearLayout.LayoutParams(0, -2, 1f));
        outer.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        final View dl = download;
        t1.setTextColor(Ui.YEL);
        t1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dl.setVisibility(View.VISIBLE);
                about.setVisibility(View.GONE);
                t1.setTextColor(Ui.YEL);
                t2.setTextColor(Ui.GRAY);
            }
        });
        t2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dl.setVisibility(View.GONE);
                about.setVisibility(View.VISIBLE);
                t1.setTextColor(Ui.GRAY);
                t2.setTextColor(Ui.YEL);
            }
        });
        return outer;
    }

    private TextView tab(String s) {
        TextView t = tv(s, 16, Ui.GRAY);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(14), 0, dp(14));
        t.setClickable(true);
        return t;
    }
}
