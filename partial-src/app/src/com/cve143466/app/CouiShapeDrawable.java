package com.cve143466.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** COUI-Kit CouiShape port: superellipse corners with corner weight 2.5. */
public final class CouiShapeDrawable extends Drawable {
    private final Path path = new Path();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private final float weight = 2.5f;
    private final int strokeColor;
    private final float strokeWidth;

    public CouiShapeDrawable(int fillColor, float radiusPx) {
        this(fillColor, radiusPx, 0, 0f);
    }

    public CouiShapeDrawable(int fillColor, float radiusPx, int strokeColor, float strokeWidthPx) {
        this.radius = radiusPx;
        this.strokeColor = strokeColor;
        this.strokeWidth = strokeWidthPx;
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(fillColor);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setColor(strokeColor);
        stroke.setStrokeWidth(strokeWidthPx);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        build(bounds);
    }

    private void build(Rect b) {
        path.reset();
        float w = b.width();
        float h = b.height();
        float r = Math.min(radius, Math.min(w, h) / 2f);
        if (r <= 0f) {
            path.addRect(b.left, b.top, b.right, b.bottom, Path.Direction.CW);
            return;
        }
        double diagonal = Math.pow(0.5, 1.0 / weight);
        int segments = (int) Math.ceil(Math.sqrt(r * (weight - 1.0) * diagonal / (4.0 * 0.05)));
        if (segments < 1) segments = 1;
        float[] halfCorner = new float[segments + 1];
        for (int i = 0; i <= segments; i++) {
            double a = diagonal * i / segments;
            halfCorner[i] = (float) Math.pow(1.0 - Math.pow(a, weight), 1.0 / weight);
        }
        float left = b.left;
        float top = b.top;
        path.moveTo(left + r, top);
        for (int corner = 0; corner < 4; corner++) {
            for (int index = 0; index <= segments * 2; index++) {
                boolean firstHalf = index <= segments;
                int hi = firstHalf ? index : segments * 2 - index;
                float a = (float) (diagonal * hi / segments);
                float bb = halfCorner[hi];
                float x = r * (firstHalf ? a : bb);
                float y = r * (firstHalf ? bb : a);
                switch (corner) {
                    case 0:
                        path.lineTo(left + w - r + x, top + r - y);
                        break;
                    case 1:
                        path.lineTo(left + w - r + y, top + h - r + x);
                        break;
                    case 2:
                        path.lineTo(left + r - x, top + h - r + y);
                        break;
                    default:
                        path.lineTo(left + r - y, top + r - x);
                        break;
                }
            }
        }
        path.close();
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawPath(path, fill);
        if (strokeWidth > 0f && (strokeColor >>> 24) != 0) {
            canvas.drawPath(path, stroke);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        fill.setAlpha(alpha);
        stroke.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter cf) {
        fill.setColorFilter(cf);
        stroke.setColorFilter(cf);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
