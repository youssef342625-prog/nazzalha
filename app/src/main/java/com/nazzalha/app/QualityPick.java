package com.nazzalha.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Button "الجودات المتاحة": shows the real qualities (with sizes) for the pasted link. The pick overrides the quality choice.
public class QualityPick {
    private static volatile String height = null;
    private static volatile String pickUrl = null;

    // The picked height, only for the link it was fetched for (so queued other links keep the normal choice).
    static String heightFor(String url) {
        return (height != null && url != null && url.equals(pickUrl)) ? height : null;
    }
    private static Button btn;
    private static final Pattern URL = Pattern.compile("https?://\\S+");

    public static void attach(final Activity a, TextView status, final EditText input) {
        try {
            height = null;
            pickUrl = null;
            ViewGroup par = (ViewGroup) status.getParent();
            int idx = par.indexOfChild(status);
            float d = a.getResources().getDisplayMetrics().density;
            final Button b = new Button(a);
            b.setText("الجودات المتاحة للينك");
            b.setTextColor(Ui.YEL);
            b.setTextSize(14);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setAllCaps(false);
            GradientDrawable g = new GradientDrawable();
            g.setColor(0xFF1D1E20);
            g.setStroke((int) (1.5f * d), Ui.LINE);
            g.setCornerRadius(8 * d);
            b.setBackground(g);
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    load(a, input.getText().toString());
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, (int) (44 * d));
            lp.topMargin = (int) (10 * d);
            par.addView(b, idx, lp);
            btn = b;
            input.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int x, int y, int z) {
                }

                public void onTextChanged(CharSequence s, int x, int y, int z) {
                }

                public void afterTextChanged(Editable e) {
                    height = null;
                    pickUrl = null;
                    b.setText("الجودات المتاحة للينك");
                }
            });
        } catch (Throwable ignored) {
        }
    }private static void load(final Activity a, String raw) {
        Matcher m = URL.matcher(raw == null ? "" : raw);
        if (!m.find()) {
            Toast.makeText(a, "الصق لينك الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        final String url = m.group();
        Toast.makeText(a, "بجيب الجودات...", Toast.LENGTH_SHORT).show();
        new Thread(new Runnable() {
            public void run() {
                ArrayList<String[]> r = null;
                try {
                    r = QualityInfo.fetch(url);
                } catch (Throwable ignored) {
                }
                final ArrayList<String[]> res = r;
                a.runOnUiThread(new Runnable() {
                    public void run() {
                        show(a, res, url);
                    }
                });
            }
        }).start();
    }

    private static void show(final Activity a, final ArrayList<String[]> res, final String url) {
        try {
            if (res == null) {
                Toast.makeText(a, "معرفتش أجيب الجودات. جرب بعد ما المحرك يجهز", Toast.LENGTH_LONG).show();
                return;
            }
            if (res.isEmpty()) {
                Toast.makeText(a, "مفيش جودات فيديو للينك ده", Toast.LENGTH_LONG).show();
                return;
            }
            String[] items = new String[res.size()];
            for (int i = 0; i < items.length; i++) items[i] = res.get(i)[1];
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("اختار الجودة")
                    .setItems(items, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dlg, int which) {
                            height = res.get(which)[0];
                            pickUrl = url;
                            if (btn != null) btn.setText("الجودة: " + res.get(which)[1]);
                        }
                    }).show();
        } catch (Throwable ignored) {
        }
    }
}
