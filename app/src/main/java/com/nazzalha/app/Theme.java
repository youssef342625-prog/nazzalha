package com.nazzalha.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

// Accent color themes. The chosen color is saved and replaces Ui.YEL everywhere.
public class Theme {
    static final int[] COLORS = {0xFF22D3EE, 0xFF34D399, 0xFFFB923C, 0xFFF472B6, 0xFFA78BFA, 0xFFFACC15, 0xFFF87171};
    private static String keep = null;

    static void load(Context c) {
        try {
            Ui.YEL = c.getSharedPreferences("nazzalha_theme", 0).getInt("accent", COLORS[0]);
        } catch (Throwable ignored) {
        }
    }

    static int dark(int c) {
        int r = (int) (((c >> 16) & 255) * 0.6f);
        int g = (int) (((c >> 8) & 255) * 0.6f);
        int b = (int) ((c & 255) * 0.6f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }public static void attach(final Activity a, TextView status, final EditText input) {
        try {
            if (keep != null) {
                input.setText(keep);
                keep = null;
            }
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            TextView lab = new TextView(a);
            lab.setText("لون التطبيق");
            lab.setTextColor(Ui.GRAY);
            lab.setTextSize(13);
            box.addView(lab, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout row = new LinearLayout(a);
            for (final int col : COLORS) {
                final float dd = d;
                View v = new View(a) {
                    @Override
                    protected void onMeasure(int w, int h) {
                        int sz = Math.min(MeasureSpec.getSize(w), (int) (38 * dd));
                        setMeasuredDimension(sz, sz);
                    }
                };
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(col);
                if (col == Ui.YEL) g.setStroke((int) (3 * d), Ui.WHITE);
                v.setBackground(g);
                v.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View x) {
                        if (col == Ui.YEL) return;
                        if (HistoryStore.downloading) {
                            Toast.makeText(a, "استنى التحميل يخلص الأول", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        a.getSharedPreferences("nazzalha_theme", 0).edit().putInt("accent", col).apply();
                        keep = input.getText().toString();
                        a.recreate();
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.rightMargin = (int) (4 * d);

                row.addView(v, lp);
            }
            LinearLayout.LayoutParams lr = new LinearLayout.LayoutParams(-1, -2);
            lr.topMargin = (int) (6 * d);
            box.addView(row, lr);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = (int) (12 * d);
            par.addView(box, idx + 1, lp);
        } catch (Throwable ignored) {
        }
    }
}
