package com.nazzalha.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Shows the pasted video's thumbnail; the download progress is a cyan border that fills around it and closes at 100%.
public class ThumbCard extends View {
    private static ThumbCard inst;
    private static final Pattern URL = Pattern.compile("https?://\\S+");
    private Bitmap bmp;
    private String cur = "";
    private float shown = 0f;
    private float target = 0f;
    private boolean done = false;
    private int frame = 0;
    private final Runnable tick = new Runnable() {
        public void run() {
            frame++;
            shown += (target - shown) * 0.12f;
            if (Math.abs(target - shown) < 0.05f) shown = target;
            invalidate();
            if (getVisibility() == View.VISIBLE && (shown != target || done)) postDelayed(this, 33);
        }
    };

    private ThumbCard(Context c) {
        super(c);
        setVisibility(View.GONE);
    }

    public static void attach(Activity a, TextView status, final EditText input) {
        try {
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            final ThumbCard v = new ThumbCard(a);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (200 * d));
            lp.topMargin = (int) (10 * d);
            par.addView(v, idx, lp);
            inst = v;
            input.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                public void onTextChanged(CharSequence s, int a1, int b1, int c1) {
                }

                public void afterTextChanged(Editable e) {
                    final String t = e.toString();
                    v.removeCallbacks(v.look);
                    v.pending = t;
                    v.postDelayed(v.look, 700);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private String pending = "";
    private final Runnable look = new Runnable() {
        public void run() {
            Matcher m = URL.matcher(pending);
            if (!m.find()) {
                cur = "";
                bmp = null;
                setVisibility(View.GONE);
                return;
            }
            final String u = m.group();
            if (u.equals(cur)) return;
            cur = u;
            new Thread(new Runnable() {
                public void run() {
                    final Bitmap b = ThumbLoad.load(u);
                    post(new Runnable() {
                        public void run() {
                            if (!u.equals(cur)) return;
                            if (b == null) {
                                bmp = null;
                                setVisibility(View.GONE);
                                return;
                            }
                            bmp = b;
                            shown = 0f;
                            target = 0f;
                            done = false;
                            setVisibility(View.VISIBLE);
                            post(tick);
                        }
                    });
                }
            }).start();
        }
    };// Called with every status text from setStatus.
    public static void update(String s) {
        try {
            if (inst != null && s != null) inst.set(s);
        } catch (Throwable ignored) {
        }
    }

    private void set(String s) {
        if (bmp == null) return;
        if (s.startsWith("التحميل:")) {
            Matcher m = Pattern.compile("([0-9]+)%").matcher(s);
            if (m.find()) target = Integer.parseInt(m.group(1));
            done = false;
        } else if (s.startsWith("جاري التحضير")) {
            target = 0f;
            shown = 0f;
            done = false;
        } else if (s.startsWith("بنحفظ") || s.startsWith("بنشيل")) {
            target = 100f;
        } else if (s.startsWith("تم")) {
            target = 100f;
            done = true;
        } else {
            return;
        }
        removeCallbacks(tick);
        post(tick);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (bmp == null) return;
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth();
        float h = getHeight();
        ThumbDraw.draw(c, bmp, shown, done, frame, w, h, d);
    }
}
