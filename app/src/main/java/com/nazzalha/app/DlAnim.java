package com.nazzalha.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// An animated progress bar (moving stripes, glowing head, percent) shown above the status text while a download runs.
public class DlAnim extends View {
    private static DlAnim inst;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Path clip = new Path();
    private final Path stripe = new Path();
    private float shown = 0f;
    private float target = 0f;
    private boolean indet = true;
    private boolean done = false;
    private int frame = 0;
    private final Runnable tick = new Runnable() {
        public void run() {
            frame++;
            shown += (target - shown) * 0.12f;
            invalidate();
            if (getVisibility() == View.VISIBLE) postDelayed(this, 33);
        }
    };
    private final Runnable hide = new Runnable() {
        public void run() {
            hideNow();
        }
    };

    private DlAnim(Context c) {
        super(c);
        setVisibility(View.GONE);
    }

    public static void attach(Activity a, TextView status) {
        try {
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            DlAnim v = new DlAnim(a);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (64 * d));
            lp.topMargin = (int) (6 * d);
            par.addView(v, idx, lp);
            inst = v;
        } catch (Throwable ignored) {
        }
    }

    // Called with every status text; shows or hides the bar and sets its progress.
    public static void update(String s) {
        try {
            if (inst != null && s != null) inst.set(s);
        } catch (Throwable ignored) {
        }
    }

    private void set(String s) {
        if (s.startsWith("التحميل:")) {
            Matcher m = Pattern.compile("([0-9]+)%").matcher(s);
            if (m.find()) {
                target = Integer.parseInt(m.group(1));
                indet = false;
                done = false;
                showNow();
            }
        } else if (s.startsWith("جاري التحضير")) {
            indet = true;
            done = false;
            target = 0f;
            shown = 0f;
            showNow();
        } else if (s.startsWith("بنحفظ") || s.startsWith("بنشيل")) {
            indet = false;
            done = false;
            target = 100f;
            showNow();
          } else if (s.startsWith("تم")) {
            indet = false;
            done = true;
            target = 100f;
            showNow();
            postDelayed(hide, 3000);
        } else {
            hideNow();
        }
    }

    private void showNow() {
        removeCallbacks(hide);
        removeCallbacks(tick);
        if (getVisibility() != View.VISIBLE) setVisibility(View.VISIBLE);
        post(tick);
    }

    private void hideNow() {
        removeCallbacks(hide);
        removeCallbacks(tick);
        setVisibility(View.GONE);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(tick);
        removeCallbacks(hide);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float top = h * 0.55f;
        float bot = h * 0.92f;
        float bh = bot - top;
        float rad = bh / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        p.setColor(Ui.LINE);
        box.set(0, top, w, bot);
        c.drawRoundRect(box, rad, rad, p);
        float fw;
        float fx = 0f;
        if (indet) {
            fw = w * 0.30f;
            float t = (frame % 60) / 30f;
            if (t > 1f) t = 2f - t;
            fx = (w - fw) * t;
        } else {
            fw = w * Math.min(shown, 100f) / 100f;
            if (fw > 0 && fw < bh) fw = bh;
        }
        if (fw > 0) {
            clip.reset();
            box.set(fx, top, fx + fw, bot);
            clip.addRoundRect(box, rad, rad, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            p.setShader(new LinearGradient(fx, 0, fx + fw, 0, Theme.dark(Ui.YEL), Ui.YEL, Shader.TileMode.CLAMP));
            c.drawRect(box, p);
            p.setShader(null);
            p.setColor(0x33FFFFFF);
            float step = bh * 1.6f;
            float off = (frame * 3f) % step;
            for (float x = fx - step + off; x < fx + fw; x += step) {
                stripe.reset();
                stripe.moveTo(x, bot);
                stripe.lineTo(x + bh * 0.8f, bot);
                stripe.lineTo(x + bh * 1.6f, top);
                stripe.lineTo(x + bh * 0.8f, top);
                stripe.close();
                c.drawPath(stripe, p);
            }
            c.restore();
            if (!indet && !done) {
                float pulse = (float) ((Math.sin(frame * 0.18) + 1.0) / 2.0);
                p.setColor(Ui.YEL);
                p.setAlpha((int) (60 + 90 * pulse));
                c.drawCircle(fx + fw - rad, (top + bot) / 2f, rad * (1.1f + 0.5f * pulse), p);
                p.setAlpha(255);
            }
        }
        if (done) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(h * 0.07f);
            p.setColor(Ui.YEL);
            float cx = w / 2f;
            float cy = h * 0.27f;
            float s = h * 0.15f; 
c.drawLine(cx - s, cy, cx - s * 0.3f, cy + s * 0.8f, p);
            c.drawLine(cx - s * 0.3f, cy + s * 0.8f, cx + s, cy - s * 0.7f, p);
        } else if (!indet) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(Ui.WHITE);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(h * 0.34f);
            c.drawText(Math.round(Math.min(shown, 100f)) + "%", w / 2f, h * 0.40f, p);
        }
    }
}
