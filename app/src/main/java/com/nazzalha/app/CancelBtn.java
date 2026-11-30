package com.nazzalha.app;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.yausername.youtubedl_android.YoutubeDL;

// "Cancel download" button: shows while a download runs and stops it.
public class CancelBtn {
    static volatile boolean cancelled = false;
    private static Button btn;

    public static void attach(Activity a, TextView status) {
        try {
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            Button b = new Button(a);
            b.setText("إلغاء التحميل");
            b.setTextColor(0xFFF87171);
            b.setTextSize(14);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setAllCaps(false);
            GradientDrawable g = new GradientDrawable();
            g.setColor(0xFF1D1E20);
            g.setStroke((int) (1.5f * d), 0xFFF87171);
            g.setCornerRadius(8 * d);
            b.setBackground(g);
            b.setVisibility(View.GONE);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    run();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (44 * d));lp.topMargin = (int) (10 * d);
            par.addView(b, idx + 1, lp);
            btn = b;
        } catch (Throwable ignored) {
        }
    }

    private static volatile String last = "";

    static void run() {
        try {
            if (last.startsWith("بنحفظ") || last.startsWith("بنشيل")) {
                toast("التحميل خلص وبيتحفظ، مش هينفع يتلغى دلوقتي");
                return;
            }
            cancelled = true;
            HistoryStore.pending.clear();
            boolean stopped = YoutubeDL.getInstance().destroyProcessById("nazzalha");
            if (!stopped && !last.startsWith("جاري التحضير")) {
                cancelled = false;
                toast("معرفتش أوقف التحميل. جرب تاني");
            }
        } catch (Throwable t) {
            cancelled = false;
            toast("معرفتش أوقف التحميل. جرب تاني");
        }
    }

    private static void toast(final String m) {
        try {
            if (btn != null) {
                Toast.makeText(btn.getContext(), m, Toast.LENGTH_LONG).show();
            }
        } catch (Throwable ignored) {
        }
    }

    // Called with every status text from setStatus.
    public static void update(String s) {
        try {
            if (btn == null || s == null) return;
            last = s;
            if (s.startsWith("التحميل:") || s.startsWith("جاري التحضير") || s.startsWith("بنحفظ") || s.startsWith("بنشيل")) {
                btn.setVisibility(View.VISIBLE);
            } else if (s.startsWith("تم") || s.startsWith("فشل") || s.startsWith("اتلغى") || s.startsWith("خلص") || s.startsWith("مفيش")) {
                btn.setVisibility(View.GONE);
            }
        } catch (Throwable ignored) {
        }
    }
}
