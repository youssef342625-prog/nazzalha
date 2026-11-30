package com.nazzalha.app;

import android.app.Activity;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateGate {
    static final String REPO = "youssef342625-prog/nazzalha";
    static final String APK_URL = "https://github.com/" + REPO + "/releases/download/latest/Nazzalha.apk";

    static int localCode(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionCode;
        } catch (Throwable t) {
            return Integer.MAX_VALUE;
        }
    }

    private static String get(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) Nazzalha");
        if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());
        BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line).append('\n');
        br.close();
        return sb.toString();
    }

    // Returns {versionName, versionCode} of the published release, or null if it can't be read.
    // Only uses the published release (never the source file), so the APK is always ready.
    static String[] latest() {
        String[] urls = {
                "https://api.github.com/repos/" + REPO + "/releases/tags/latest",
                "https://github.com/" + REPO + "/releases/tag/latest"
        };
        for (int i = 0; i < urls.length; i++) {
            try {
                Matcher m = Pattern.compile("Nazzalha ([0-9.]+) \\(code ([0-9]+)\\)").matcher(get(urls[i]));
                if (m.find()) return new String[]{m.group(1), m.group(2)};
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int num(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable t) {
            return -1;
        }
    }

    public static void attach(final Activity a, final FrameLayout outer) {
        final float d = a.getResources().getDisplayMetrics().density;
        Typeface tf;
        try {
          tf = Typeface.createFromAsset(a.getAssets(), "font.ttf");
        } catch (Throwable t) {
            tf = Typeface.DEFAULT_BOLD;
        }
        final LinearLayout gate = new LinearLayout(a);
        gate.setOrientation(LinearLayout.VERTICAL);
        gate.setGravity(Gravity.CENTER);
        gate.setBackgroundColor(Ui.BG);
        gate.setPadding((int) (28 * d), 0, (int) (28 * d), 0);
        gate.setClickable(true);
        gate.setVisibility(View.GONE);
        final TextView title = new TextView(a);
        title.setText("في تحديث جديد");
        title.setTextSize(30);
        title.setTextColor(Ui.WHITE);
        title.setTypeface(tf);
        title.setGravity(Gravity.CENTER);
        gate.addView(title);
        final TextView body = new TextView(a);
        body.setTextSize(17);
        body.setTextColor(Ui.GRAY);
        body.setTypeface(tf);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, (int) (14 * d), 0, (int) (24 * d));
        gate.addView(body);
        Button get = new Button(a);
        get.setText("نزّل التحديث");
        get.setAllCaps(false);
        get.setTextSize(20);
        get.setTextColor(0xFF000000);
        get.setTypeface(tf);
        get.setStateListAnimator(null);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Ui.YEL);
        bg.setCornerRadius(10 * d);
        get.setBackground(bg);
        get.setPadding((int) (30 * d), (int) (14 * d), (int) (30 * d), (int) (14 * d));
        get.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(APK_URL)));
                } catch (Throwable ignored) {
                }
            }
        });
        gate.addView(get, new LinearLayout.LayoutParams(-2, -2));
        outer.addView(gate, new FrameLayout.LayoutParams(-1, -1));

        if (Build.VERSION.SDK_INT >= 33 && a.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 77);
        }
        schedule(a);

        final int mine = localCode(a);
        new Thread(new Runnable() {
            public void run() {
                final String[] r = latest();
                if (r == null || num(r[1]) <= mine) return;
                a.runOnUiThread(new Runnable() {
                    public void run() {
                        body.setText("لازم تحدّث التطبيق عشان تكمّل. نزّل النسخة v" + r[0] + " وثبّتها فوق القديمة.");
                        gate.setVisibility(View.VISIBLE);
                    }
                });
            }
        }).start();
    }

    static void schedule(Context c) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js == null || js.getPendingJob(4401) != null) return;
          JobInfo ji = new JobInfo.Builder(4401, new ComponentName(c, UpdateJob.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(6L * 60L * 60L * 1000L)
                    .setPersisted(true)
                    .build();
            js.schedule(ji);
        } catch (Throwable ignored) {
        }
    }
}
