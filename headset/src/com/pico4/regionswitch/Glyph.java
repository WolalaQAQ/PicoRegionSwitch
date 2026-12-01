package com.pico4.regionswitch;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Minimal line glyphs drawn on a 24-unit grid: cream/stone strokes with terracotta accents. */
final class Glyph extends Drawable {

    static final int GLOBE = 0;
    static final int SWITCH = 1;
    static final int LAYERS = 2;
    static final int CHECK = 3;
    static final int RESTORE = 4;
    static final int EXIT = 5;
    static final int PULSE = 6;

    private final int type;
    private final int size;
    private final int primary;
    private final int accent;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();

    Glyph(int type, int sizePx, int primary, int accent) {
        this.type = type;
        this.size = sizePx;
        this.primary = primary;
        this.accent = accent;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    private void line(Canvas c, int color, float width, float... xy) {
        stroke.setColor(color);
        stroke.setStrokeWidth(width);
        path.reset();
        path.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            path.lineTo(xy[i], xy[i + 1]);
        }
        c.drawPath(path, stroke);
    }

    private void arc(Canvas c, int color, float width, float cx, float cy, float rx, float ry, float start, float sweep) {
        stroke.setColor(color);
        stroke.setStrokeWidth(width);
        oval.set(cx - rx, cy - ry, cx + rx, cy + ry);
        c.drawArc(oval, start, sweep, false, stroke);
    }

    private void dot(Canvas c, int color, float x, float y, float r) {
        fill.setColor(color);
        c.drawCircle(x, y, r, fill);
    }

    @Override
    public void draw(Canvas canvas) {
        android.graphics.Rect b = getBounds();
        canvas.save();
        canvas.translate(b.left, b.top);
        canvas.scale(b.width() / 24f, b.height() / 24f);
        float w = 1.7f;
        switch (type) {
            case GLOBE:
                arc(canvas, primary, w, 12, 12, 8.5f, 8.5f, 0, 360);
                arc(canvas, primary, w * 0.75f, 12, 12, 3.6f, 8.5f, 0, 360);
                line(canvas, primary, w * 0.75f, 3.5f, 12, 20.5f, 12);
                arc(canvas, primary, w * 0.6f, 12, 12, 7.4f, 4.2f, 180, 180);
                dot(canvas, accent, 7.4f, 8.6f, 1.6f);
                dot(canvas, accent, 16.4f, 15.6f, 1.6f);
                break;
            case SWITCH:
                line(canvas, primary, w, 4, 8.5f, 18.5f, 8.5f);
                line(canvas, primary, w, 15, 5, 18.5f, 8.5f, 15, 12);
                line(canvas, accent, w, 20, 15.5f, 5.5f, 15.5f);
                line(canvas, accent, w, 9, 12, 5.5f, 15.5f, 9, 19);
                break;
            case LAYERS:
                line(canvas, accent, w, 12, 3.5f, 20.5f, 8, 12, 12.5f, 3.5f, 8, 12, 3.5f);
                line(canvas, primary, w, 3.5f, 12, 12, 16.5f, 20.5f, 12);
                line(canvas, primary, w, 3.5f, 16, 12, 20.5f, 20.5f, 16);
                break;
            case CHECK:
                line(canvas, primary, w, 12, 3, 19.5f, 6, 19.5f, 11.5f);
                arc(canvas, primary, w, 12, 11.5f, 7.5f, 9.5f, 0, 90);
                arc(canvas, primary, w, 12, 11.5f, 7.5f, 9.5f, 90, 90);
                line(canvas, primary, w, 4.5f, 11.5f, 4.5f, 6, 12, 3);
                line(canvas, accent, w, 8.5f, 11.8f, 11, 14.3f, 15.6f, 9.4f);
                break;
            case RESTORE:
                arc(canvas, primary, w, 12, 12.5f, 7.5f, 7.5f, -150, 300);
                line(canvas, accent, w, 3.4f, 4.6f, 5.5f, 8.8f, 9.8f, 7.2f);
                dot(canvas, accent, 12, 12.5f, 1.6f);
                break;
            case EXIT:
                line(canvas, primary, w, 13.5f, 4, 5.5f, 4, 5.5f, 20, 13.5f, 20);
                line(canvas, accent, w, 10, 12, 20, 12);
                line(canvas, accent, w, 16.5f, 8.5f, 20, 12, 16.5f, 15.5f);
                break;
            default:
                line(canvas, primary, w, 3, 12.5f, 7.5f, 12.5f, 10, 6.5f, 14, 18, 16.5f, 12.5f, 21, 12.5f);
                dot(canvas, accent, 10, 6.5f, 1.4f);
                break;
        }
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        stroke.setAlpha(alpha);
        fill.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter cf) {
        stroke.setColorFilter(cf);
        fill.setColorFilter(cf);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
