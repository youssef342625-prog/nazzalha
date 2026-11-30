package com.nazzalha.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistoryPage {
    private static View overlay;
    private final Activity act;
    private final float d;
    private Typeface tf;
    private LinearLayout list;

    private HistoryPage(Activity a) {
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

    private Button btn(String s, int textColor) {
        Button b = new Button(act);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(textColor);
        b.setTypeface(tf);
        b.setStateListAnimator(null);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFF1D1E20);
        g.setStroke(dp(1), Ui.LINE);
        g.setCornerRadius(dp(8));
        b.setBackground(g);
        return b;
    }

    private void refresh() {
        list.removeAllViews();
        ArrayList<String[]> items = HistoryStore.list(act);
        if (items.isEmpty()) {
            TextView e = tv("لسه مفيش تحميلات.", 16, Ui.GRAY);
            e.setPadding(0, dp(30), 0, 0);
            e.setGravity(Gravity.CENTER);
            list.addView(e);
            return;
        }
        SimpleDateFormat f = new SimpleDateFormat("dd/MM HH:mm", Locale.ENGLISH);
        for (int i = 0; i < items.size(); i++) {
            final String time = items.get(i)[0];
            final String name = items.get(i)[1];
            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable g = new GradientDrawable();
            g.setColor(Ui.CARD);
            g.setStroke(dp(1), Ui.LINE);
            g.setCornerRadius(dp(10));
          card.setBackground(g);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            TextView n = tv(name, 15, Ui.WHITE);
            n.setMaxLines(2);
            card.addView(n);
            String when = "";
            try {
                when = f.format(new Date(Long.parseLong(time)));
            } catch (Throwable ignored) {
            }
            card.addView(tv(when, 12, Ui.GRAY));
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setPadding(0, dp(10), 0, 0);
            Button open = btn("فتح", Ui.YEL);
            Button del = btn("حذف", 0xFFFF6B6B);
            open.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Uri u = HistoryStore.find(act, name);
                    if (u == null) {
                        Toast.makeText(act, "الملف مش موجود", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                       String mm = HistoryStore.mime(name);
                        Intent in = mm.startsWith("image/") ? new Intent(Intent.ACTION_VIEW) : new Intent(act, PlayerActivity.class);
                        in.setDataAndType(u, mm);
                        in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        act.startActivity(in); ty(in);
                    } catch (Throwable t) {
                        Toast.makeText(act, "مفيش تطبيق يفتح الملف ده", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    new AlertDialog.Builder(act)
                            .setMessage("تحذف الملف ده من الموبايل؟")
                            .setPositiveButton("احذف", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dlg, int w) {
                                    HistoryStore.delete(act, name);
                                    HistoryStore.remove(act, time, name);
                                    refresh();
                                }
                            })
                            .setNegativeButton("لأ", null)
                            .show();
                }
            });
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
            lp1.setMargins(0, 0, dp(6), 0);
            row.addView(open, lp1);
            row.addView(del, new LinearLayout.LayoutParams(0, -2, 1f));
            card.addView(row, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2);
            cl.setMargins(0, dp(10), 0, 0);
            list.addView(card, cl);
        }
    }

    // Adds a "سجل التحميلات" button to the download page column and a full-screen history page.
public static void attach(Activity a, FrameLayout outer, LinearLayout col) {
        final HistoryPage h = new HistoryPage(a);
        LinearLayout page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Ui.BG);
        page.setPadding(h.dp(18), h.dp(40), h.dp(18), h.dp(14));
        page.setClickable(true);
        page.setVisibility(View.GONE);
        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = h.tv("سجل التحميلات", 26, Ui.WHITE);
        head.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        Button back = h.btn("رجوع", Ui.YEL);
        head.addView(back, new LinearLayout.LayoutParams(-2, -2));
        page.addView(head, new LinearLayout.LayoutParams(-1, -2));
        ScrollView sv = new ScrollView(a);
        h.list = new LinearLayout(a);
        h.list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(h.list, new ViewGroup.LayoutParams(-1, -2));
        page.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        outer.addView(page, new FrameLayout.LayoutParams(-1, -1));
        overlay = page;
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                overlay.setVisibility(View.GONE);
            }
        });
        Button open = h.btn("سجل التحميلات", Ui.YEL);
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                h.refresh();
                overlay.setVisibility(View.VISIBLE);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, h.dp(14), 0, 0);
        int at = col.getChildCount() - 3;
        col.addView(open, at < 0 ? col.getChildCount() : at, lp);
    }

    // Called from MainActivity.onBackPressed. true = closed the history page.
    public static boolean back() {
        if (overlay != null && overlay.getVisibility() == View.VISIBLE) {
            overlay.setVisibility(View.GONE);
            return true;
        }
        return false;
    }
}
