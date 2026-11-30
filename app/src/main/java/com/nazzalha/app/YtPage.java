package com.nazzalha.app;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class YtPage {
    static final String HOME = "https://m.youtube.com/";

    private static WebView web;
    private static boolean ytVisible = false;
    private static View switchToDownload;

    private static class Cut extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float cut;
        Cut(int color, float cutPx) {
            fill.setColor(color);
            cut = cutPx;
        }
        @Override
        public void draw(Canvas c) {
            Rect r = getBounds();
            path.reset();
            path.moveTo(r.left, r.top);
            path.lineTo(r.right - cut, r.top);
            path.lineTo(r.right, r.top + cut);
            path.lineTo(r.right, r.bottom);
            path.lineTo(r.left + cut, r.bottom);
            path.lineTo(r.left, r.bottom - cut);
            path.close();
            c.drawPath(path, fill);
        }
        @Override public void setAlpha(int a) { fill.setAlpha(a); }
      @Override public void setColorFilter(ColorFilter f) { fill.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // Adds a YouTube tab to the tab bar built by AboutPage.wrap.
    // tabs = the vertical layout returned by AboutPage.wrap: [content, tab bar].
    public static void attach(final Activity a, LinearLayout tabs, final EditText input) {
        final float d = a.getResources().getDisplayMetrics().density;
        final FrameLayout content = (FrameLayout) tabs.getChildAt(0);
        LinearLayout bar = (LinearLayout) tabs.getChildAt(1);
        final View download = content.getChildAt(0);
        final View about = content.getChildAt(1);
        final TextView t1 = (TextView) bar.getChildAt(0);
        final TextView t2 = (TextView) bar.getChildAt(1);

        final FrameLayout yt = new FrameLayout(a);
        yt.setBackgroundColor(Ui.BG);
        yt.setVisibility(View.GONE);
        content.addView(yt, new FrameLayout.LayoutParams(-1, -1));

        final TextView t3 = new TextView(a);
        t3.setText("يوتيوب");
        t3.setTextSize(16);
        t3.setTextColor(Ui.GRAY);
        t3.setTypeface(t1.getTypeface());
        t3.setGravity(Gravity.CENTER);
        t3.setTextDirection(View.TEXT_DIRECTION_RTL);
        t3.setPadding(0, (int) (14 * d + 0.5f), 0, (int) (14 * d + 0.5f));
        t3.setClickable(true);
        bar.addView(t3, 1, new LinearLayout.LayoutParams(0, -2, 1f));

        final Button grab = new Button(a);
        grab.setText("نزّل ده");
        grab.setAllCaps(false);
        grab.setTextSize(17);
        grab.setTextColor(0xFF000000);
        grab.setTypeface(t1.getTypeface());
      grab.setStateListAnimator(null);
        grab.setMinHeight(0);
        grab.setMinimumHeight(0);
        grab.setPadding((int) (26 * d), (int) (12 * d), (int) (26 * d), (int) (12 * d));
        grab.setBackground(new Cut(Ui.YEL, 12 * d));

        switchToDownload = t1;

        final Runnable show = new Runnable() {
            public void run() {
                if (web == null) {
                    web = new WebView(a);
                    web.setBackgroundColor(Ui.BG);
                    WebSettings s = web.getSettings();
                    s.setJavaScriptEnabled(true);
                    s.setDomStorageEnabled(true);
                    web.setWebViewClient(new WebViewClient());
                    yt.addView(web, 0, new FrameLayout.LayoutParams(-1, -1));
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    lp.bottomMargin = (int) (16 * d);
                    yt.addView(grab, lp);
                    web.loadUrl(HOME);
                }
            }
        };

        t1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                download.setVisibility(View.VISIBLE);
                about.setVisibility(View.GONE);
                yt.setVisibility(View.GONE);
                ytVisible = false;
                t1.setTextColor(Ui.YEL);
                t2.setTextColor(Ui.GRAY);
                t3.setTextColor(Ui.GRAY);
            }
        });
        t2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                download.setVisibility(View.GONE);
              about.setVisibility(View.VISIBLE);
                yt.setVisibility(View.GONE);
                ytVisible = false;
                t1.setTextColor(Ui.GRAY);
                t2.setTextColor(Ui.YEL);
                t3.setTextColor(Ui.GRAY);
            }
        });
        t3.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                show.run();
                download.setVisibility(View.GONE);
                about.setVisibility(View.GONE);
                yt.setVisibility(View.VISIBLE);
                ytVisible = true;
                t1.setTextColor(Ui.GRAY);
                t2.setTextColor(Ui.GRAY);
                t3.setTextColor(Ui.YEL);
            }
        });
        grab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String u = web == null ? null : web.getUrl();
                if (u == null || !(u.contains("youtube.com/watch") || u.contains("youtu.be/") || u.contains("youtube.com/shorts"))) {
                    Toast.makeText(a, "افتح فيديو الأول وبعدين دوس نزّل ده", Toast.LENGTH_SHORT).show();
                    return;
                }
                input.setText(u);
                t1.performClick();
            }
        });
    }

    // Called when a link is shared into the app: show the download page.
    public static void showDownload() {
        if (switchToDownload != null) switchToDownload.performClick();
    }

    // Called from MainActivity.onBackPressed. true = handled here.
    public static boolean goBack() {
        if (!ytVisible) return false;
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else if (switchToDownload != null) {
            switchToDownload.performClick();
        }
        return true;
    }
}
