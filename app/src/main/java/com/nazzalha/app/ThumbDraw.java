package com.nazzalha.app;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

// Draws the thumbnail in a rounded frame, then the progress ring (ThumbRing) and the percent badge.
public class ThumbDraw {
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF box = new RectF();

    static void draw(Canvas c, Bitmap bmp, float shown, boolean done, int frame, float w, float h, float d) {
        float sw = 5 * d;
        float r = 14 * d;
        float in = sw / 2f + 1;
        box.set(in, in, w - in, h - in);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        p.setShader(null);
        p.setColor(Ui.LINE);
        c.drawRoundRect(box, r, r, p);
        float pad = sw + 3 * d;
        RectF img = new RectF(pad, pad, w - pad, h - pad);
        float sc = Math.max(img.width() / bmp.getWidth(), img.height() / bmp.getHeight());
        Matrix mx = new Matrix();
        mx.setScale(sc, sc);
        mx.postTranslate(img.left + (img.width() - bmp.getWidth() * sc) / 2f, img.top + (img.height() - bmp.getHeight() * sc) / 2f);
        BitmapShader sh = new BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        sh.setLocalMatrix(mx);
        p.setStyle(Paint.Style.FILL);
        p.setShader(sh);
        c.drawRoundRect(img, r - 4 * d, r - 4 * d, p);
        p.setShader(null);
        ThumbRing.draw(c, box, r, sw, shown, done, frame);
        if (shown > 0f && !done) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x99000000);
            c.drawRoundRect(new RectF(w / 2f - 34 * d, h - 40 * d, w / 2f + 34 * d, h - 14 * d), 12 * d, 12 * d, p);
            p.setColor(Ui.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(15 * d);
            c.drawText(Math.round(Math.min(shown, 100f)) + "%", w / 2f, h - 21 * d, p);
        }
    }
}
