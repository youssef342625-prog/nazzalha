package com.nazzalha.app;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

// Optional "download only a part" row: start time and end time (ss, m:ss or h:mm:ss).
public class ClipRange {
    private static EditText from;
    private static EditText to;

    public static void attach(Activity a, TextView status) {
        try {
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            TextView lab = new TextView(a);
            lab.setText("قص جزء من الفيديو (اختياري)");
            lab.setTextColor(Ui.GRAY);
            lab.setTextSize(13);
            lab.setTypeface(Typeface.DEFAULT_BOLD);
            box.addView(lab, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout row = new LinearLayout(a);
            row.setOrientation(LinearLayout.HORIZONTAL);
            from = field(a, "من (مثلا 1:30)", d);
            to = field(a, "إلى (مثلا 2:45)", d);
            LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1f);
            l1.rightMargin = (int) (6 * d);
            row.addView(from, l1);
            row.addView(to, new LinearLayout.LayoutParams(0, -2, 1f));
            LinearLayout.LayoutParams lr = new LinearLayout.LayoutParams(-1, -2);
            lr.topMargin = (int) (4 * d);
            box.addView(row, lr);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = (int) (10 * d);
            par.addView(box, idx, lp);
        } catch (Throwable ignored) {
        }
    }

    private static EditText field(Activity a, String hint, float d) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setHintTextColor(Ui.GRAY);
        e.setTextColor(Ui.WHITE);
        e.setTextSize(14);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFF121314);
        g.setStroke((int) d, Ui.LINE);
        g.setCornerRadius(6 * d);
        e.setBackground(g);
        e.setPadding((int) (8 * d), (int) (8 * d), (int) (8 * d), (int) (8 * d));
        return e;
    }

    // null = download everything; "!" = times are wrong; otherwise a yt-dlp section like "*90-165".
    public static String section() {
        try {
            if (from == null || to == null) return null;
            return ClipTime.make(from.getText().toString(), to.getText().toString());
        } catch (Throwable t) {
            return null;
        }
    }
}
