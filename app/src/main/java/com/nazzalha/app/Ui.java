package com.nazzalha.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

public class Ui {
    static final int BG = 0xFF0B0B0C;
    static int YEL = 0xFF22D3EE;
    static final int CARD = 0xFF151617;
    static final int LINE = 0xFF2E2F31;
    static final int WHITE = 0xFFF4F0E6;
    static final int GRAY = 0xFF8C8C8C;

    public View root;
    public EditText input;
    public TextView status;
    public RadioGroup typeGroup;
    public RadioGroup qualityGroup;
    public Button go;
    public Button update;

    private Activity act;
    private Typeface tf;
    private float d;

    public static Ui build(Activity a) {
        Theme.load(a);
        Ui u = new Ui();
        u.make(a);
        return u;
    }

    private int dp(float v) {
        return (int) (v * d + 0.5f);
    }

    private static class CutDrawable extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float cut;
        private final boolean hasLine;
        CutDrawable(int color, int stroke, float cutPx, float strokePx) {
            fill.setColor(color);
            fill.setStyle(Paint.Style.FILL);
            hasLine = stroke != 0;
            line.setColor(stroke);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(strokePx);
            cut = cutPx;
        }
        @Override
        public void draw(Canvas c) {
            Rect r = getBounds();
            float inset = hasLine ? line.getStrokeWidth() / 2f : 0f;
            float l = r.left + inset;
            float t = r.top + inset;
            float rt = r.right - inset;
            float b = r.bottom - inset;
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

    private static class DownView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean animated;
        private int frame = 14;
        private final Runnable tick = new Runnable() {
            public void run() {
                frame = (frame + 1) % 50;
                invalidate();
                postDelayed(this, 40);
            }
        };
      DownView(Context c, int color, boolean animated) {
            super(c);
            this.animated = animated;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animated) postDelayed(tick, 40);
        }
        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(tick);
            super.onDetachedFromWindow();
        }
        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            p.setStrokeWidth(w * 0.085f);
            Path box = new Path();
            box.moveTo(w * 0.14f, h * 0.52f);
            box.lineTo(w * 0.14f, h * 0.88f);
            box.lineTo(w * 0.86f, h * 0.88f);
            box.lineTo(w * 0.86f, h * 0.52f);
            c.drawPath(box, p);
            float t = frame / 50f;
            float y = h * 0.04f + t * h * 0.46f;
            int a = t > 0.8f ? (int) (255 * (1f - (t - 0.8f) / 0.2f)) : 255;
            p.setAlpha(a);
            float cx = w / 2f;
            float len = h * 0.26f;
            c.drawLine(cx, y, cx, y + len, p);
            c.drawLine(cx - w * 0.15f, y + len - h * 0.14f, cx, y + len, p);
            c.drawLine(cx + w * 0.15f, y + len - h * 0.14f, cx, y + len, p);
            p.setAlpha(255);
        }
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

    private LinearLayout card(int fillColor, int lineColor, float cutDp) {
        LinearLayout l = new LinearLayout(act);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(new CutDrawable(fillColor, lineColor, dp(cutDp), dp(1.5f)));
        l.setPadding(dp(18), dp(16), dp(18), dp(16));
        return l;
    }

    private Button btn(String s, int fill, int lineColor, int textColor, float sp) {
        Button b = new Button(act);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(sp);
        b.setTextColor(textColor);
        b.setTypeface(tf);
        b.setStateListAnimator(null);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(10), dp(12), dp(10), dp(12));
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_pressed}, new CutDrawable(0xFF0E6F80, lineColor, dp(12), dp(1.5f)));
        sl.addState(new int[]{-android.R.attr.state_enabled}, new CutDrawable(0xFF3A3A3A, lineColor, dp(12), dp(1.5f)));
        sl.addState(new int[]{}, new CutDrawable(fill, lineColor, dp(12), dp(1.5f)));
        b.setBackground(sl);
        return b;
    }

    private RadioButton chip(String s, int id) {
        RadioButton r = new RadioButton(act);
        r.setId(id);
        r.setText(s);
        r.setTextSize(15);
        r.setTypeface(tf);
        r.setButtonDrawable((Drawable) null);
        r.setGravity(Gravity.CENTER);
        r.setPadding(dp(6), dp(11), dp(6), dp(11));
        r.setTextColor(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.BLACK, WHITE}));
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_checked}, new CutDrawable(YEL, YEL, dp(8), dp(1.5f)));
      sl.addState(new int[]{}, new CutDrawable(0xFF1D1E20, LINE, dp(8), dp(1.5f)));
        r.setBackground(sl);
        RadioGroup.LayoutParams lp = new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        r.setLayoutParams(lp);
        return r;
    }

    private void make(Activity a) {
        act = a;
        d = a.getResources().getDisplayMetrics().density;
        try {
            tf = Typeface.createFromAsset(a.getAssets(), "font.ttf");
        } catch (Throwable t) {
            tf = Typeface.DEFAULT_BOLD;
        }
        a.getWindow().setStatusBarColor(BG);
        a.getWindow().setNavigationBarColor(BG);
        a.getWindow().getDecorView().setSystemUiVisibility(0);

        FrameLayout top = new FrameLayout(a);
        top.setBackgroundColor(BG);
        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.setBackgroundColor(BG);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(18), dp(40), dp(18), dp(20));
        sv.addView(col, new ViewGroup.LayoutParams(-1, -2));
        top.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout head = new LinearLayout(a);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout badge = new FrameLayout(a);
        badge.setBackground(new CutDrawable(YEL, 0, dp(8), 0));
        badge.addView(new DownView(a, Color.BLACK, true), new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER));

    
        head.addView(badge, new LinearLayout.LayoutParams(dp(46), dp(46)));
        TextView name = tv("نزّلها", 28, WHITE);
        name.setPadding(dp(12), 0, dp(12), 0);
        head.addView(name);
        col.addView(head, new LinearLayout.LayoutParams(-1, -2));

        TextView q = tv("وش تحب تنزّل النهارده؟", 18, WHITE);
        q.setPadding(0, dp(22), 0, 0);
        col.addView(q);
        TextView rights = tv("الصق رابط من يوتيوب أو تيك توك أو انستجرام أو أي موقع، لفيديو ملكك أو عندك حقوقه.", 13, GRAY);
        rights.setPadding(0, dp(4), 0, dp(14));
        col.addView(rights);

        LinearLayout c1 = card(YEL, 0, 22);
        c1.addView(tv("نزّل", 32, Color.BLACK));
        TextView sub = tv("الصق الرابط أو شاركه للتطبيق", 14, 0xCC000000);
        sub.setPadding(0, 0, 0, dp(10));
        c1.addView(sub);
        input = new EditText(a);
        input.setHint("https://...");
        input.setHintTextColor(GRAY);
        input.setTextColor(WHITE);
        input.setTypeface(tf);
        input.setTextSize(15);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_VARIATION_URI);
        input.setSingleLine(false);
        input.setMinLines(2);
        input.setGravity(Gravity.TOP | Gravity.LEFT);
        input.setBackground(new CutDrawable(0xFF121314, 0, dp(10), 0));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        c1.addView(input, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setPadding(0, dp(12), 0, 0);
        go = btn("تحميل", Color.BLACK, 0, YEL, 20);
        final EditText in = input;
        Button paste = btn("لصق", 0x33000000, 0, Color.BLACK, 16);
        paste.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
              ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData cd = cm.getPrimaryClip();
                    if (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) {
                        in.setText(cd.getItemAt(0).getText().toString());
                    }
                }
            }
        });
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, -2, 2f);
        gp.setMargins(dp(5), 0, 0, 0);
        row.addView(go, gp);
        row.addView(paste, new LinearLayout.LayoutParams(0, -2, 1f));
        Button photo = btn("صورة", 0x33000000, 0, Color.BLACK, 16);
        photo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                PhotoDl.start(act, input, status);
            }
        });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, -2, 1f);
        pp.setMargins(0, 0, dp(5), 0);
        row.addView(photo, pp);
        c1.addView(row, new LinearLayout.LayoutParams(-1, -2));
        col.addView(c1, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout c2 = card(CARD, LINE, 22);
        c2.addView(tv("نوع الملف", 15, YEL));
        typeGroup = new RadioGroup(a);
        typeGroup.setOrientation(LinearLayout.HORIZONTAL);
        typeGroup.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        typeGroup.setPadding(0, dp(8), 0, dp(14));
        typeGroup.addView(chip("فيديو + صوت", 1));
        typeGroup.addView(chip("صوت MP3", 2));
        typeGroup.addView(chip("فيديو بس", 3));
        typeGroup.check(1);
        c2.addView(typeGroup, new LinearLayout.LayoutParams(-1, -2));
        c2.addView(tv("الجودة (للفيديو)", 15, YEL));
        qualityGroup = new RadioGroup(a);
        qualityGroup.setOrientation(LinearLayout.HORIZONTAL);
        qualityGroup.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        qualityGroup.setPadding(0, dp(8), 0, 0);
        qualityGroup.addView(chip("360", 4));
        qualityGroup.addView(chip("720", 5));
        qualityGroup.addView(chip("1080", 6));
        qualityGroup.check(5);
        c2.addView(qualityGroup, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(-1, -2);
        l2.setMargins(0, dp(14), 0, 0);
        col.addView(c2, l2);

        LinearLayout c3 = card(CARD, LINE, 22);
        c3.addView(tv("الحالة", 15, YEL));
        status = tv("", 16, WHITE);
        status.setPadding(0, dp(6), 0, 0);
        c3.addView(status);
        LinearLayout.LayoutParams l3 = new LinearLayout.LayoutParams(-1, -2);
        l3.setMargins(0, dp(14), 0, 0);
        col.addView(c3, l3);

        update = btn("تحديث المحرك (لو يوتيوب وقف)", 0xFF1D1E20, LINE, YEL, 14);
        LinearLayout.LayoutParams l4 = new LinearLayout.LayoutParams(-1, -2);
        l4.setMargins(0, dp(14), 0, 0);
        col.addView(update, l4);

        View spacer = new View(a);
        col.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));
        TextView by = tv("Made by Youssef", 13, GRAY);
        by.setGravity(Gravity.CENTER);
        by.setPadding(0, dp(24), 0, 0);
        col.addView(by);
        TextView dua = tv("ولا تستخدمه فيما لا يرضي الله", 13, GRAY);
        dua.setGravity(Gravity.CENTER);
        col.addView(dua);

        final FrameLayout splash = new FrameLayout(a);
        splash.setBackgroundColor(BG);
        splash.setClickable(true);
        LinearLayout sc = new LinearLayout(a);
        sc.setOrientation(LinearLayout.VERTICAL);
        sc.setGravity(Gravity.CENTER);
        final DownView big = new DownView(a, YEL, true);
        sc.addView(big, new LinearLayout.LayoutParams(dp(150), dp(150)));
        TextView st = tv("نزّلها", 46, WHITE);
        st.setGravity(Gravity.CENTER);
        st.setPadding(0, dp(18), 0, 0);
        sc.addView(st);
        TextView tag = tv("حمّل أي فيديو بضغطة", 17, YEL);
        tag.setGravity(Gravity.CENTER);
        tag.setPadding(0, dp(6), 0, 0);
      sc.addView(tag);
        splash.addView(sc, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        top.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        big.setScaleX(0.4f);
        big.setScaleY(0.4f);
        big.setAlpha(0f);
        big.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(600).setInterpolator(new OvershootInterpolator()).start();
        top.postDelayed(new Runnable() {
            public void run() {
                splash.animate().alpha(0f).setDuration(350).withEndAction(new Runnable() {
                    public void run() {
                        splash.setVisibility(View.GONE);
                    }
                }).start();
            }
        }, 1900);
        top.removeView(splash);
        FrameLayout outer = new FrameLayout(a);
        LinearLayout tabs = (LinearLayout) AboutPage.wrap(a, top);
        YtPage.attach(a, tabs, input);
        outer.addView(tabs, new FrameLayout.LayoutParams(-1, -1));

            
        outer.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        HistoryPage.attach(a, outer, col);
        ThumbCard.attach(a, status, input);
        ClipRange.attach(a, status);
        QualityPick.attach(a, status, input);
        Theme.attach(a, status, input);
        CancelBtn.attach(a, status);
        DlAnim.attach(a, status);
        AutoPaste.attach(input);
        UpdateGate.attach(a, outer);
        root = outer;
    }
}
