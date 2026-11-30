package com.nazzalha.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;

// The cyan progress border: starts at top center, runs clockwise, closes fully at 100%.
public class ThumbRing {
    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path track = new Path();
    private static final Path seg = new Path();

    static void draw(Canvas c, RectF box, float r, float sw, float shown, boolean done, int frame) {
        track.reset();
        float hw = box.width() / 2f;
        track.moveTo(box.left + hw, box.top);
        track.lineTo(box.right - r, box.top);
        track.arcTo(new RectF(box.right - 2 * r, box.top, box.right, box.top + 2 * r), -90, 90);
        track.lineTo(box.right, box.bottom - r);
        track.arcTo(new RectF(box.right - 2 * r, box.bottom - 2 * r, box.right, box.bottom), 0, 90);
        track.lineTo(box.left + r, box.bottom);
        track.arcTo(new RectF(box.left, box.bottom - 2 * r, box.left + 2 * r, box.bottom), 90, 90);
        track.lineTo(box.left, box.top + r);
        track.arcTo(new RectF(box.left, box.top, box.left + 2 * r, box.top + 2 * r), 180, 90);
        track.lineTo(box.left + hw, box.top);
        track.close();
        PathMeasure pm = new PathMeasure(track, false);
        float len = pm.getLength();
        float frac = Math.min(shown, 100f) / 100f;
        if (frac > 0f) {
            seg.reset();
            pm.getSegment(0f, len * frac, seg, true);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setStrokeCap(Paint.Cap.ROUND);
            if (done) {
                float pulse = (float) ((Math.sin(frame * 0.15) + 1.0) / 2.0);
                p.setColor(Ui.YEL);
                p.setAlpha((int) (50 + 70 * pulse));
                p.setStrokeWidth(sw * 2f);
                c.drawPath(seg, p);
                p.setAlpha(255);
                p.setStrokeWidth(sw);
            }
            p.setColor(Ui.YEL);
            c.drawPath(seg, p);
            if (frac < 1f) {
                float[] pos = new float[2];
                pm.getPosTan(len * frac, pos, null);
                float pulse = (float) ((Math.sin(frame * 0.2) + 1.0) / 2.0);
                p.setStyle(Paint.Style.FILL);
                p.setAlpha((int) (70 + 110 * pulse));
                c.drawCircle(pos[0], pos[1], sw * (1.2f + pulse), p);
                p.setAlpha(255);
            }
        }
    }
}
