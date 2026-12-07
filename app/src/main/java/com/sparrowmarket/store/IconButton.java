package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Small icons drawn in code, so no image files are needed: search, theme switch, back. */
final class IconButton extends View {
    static final int SEARCH = 0;
    static final int THEME = 1;
    static final int BACK = 2;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int type;
    private final int color;

    IconButton(Context c, int type, int color) {
        super(c);
        this.type = type;
        this.color = color;
        setClickable(true);
        Util.setBg(this, Util.pressable(0x33808080));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float m = Math.min(w, h);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Util.dp(getContext(), 2));
        p.setStrokeCap(Paint.Cap.ROUND);
        if (type == SEARCH) {
            float cx = w * 0.45f;
            float cy = h * 0.45f;
            float rad = m * 0.17f;
            c.drawCircle(cx, cy, rad, p);
            c.drawLine(cx + rad * 0.72f, cy + rad * 0.72f, w * 0.68f, h * 0.68f, p);
        } else if (type == THEME) {
            float cx = w / 2f;
            float cy = h / 2f;
            float rad = m * 0.2f;
            c.drawCircle(cx, cy, rad, p);
            p.setStyle(Paint.Style.FILL);
            RectF rf = new RectF(cx - rad, cy - rad, cx + rad, cy + rad);
            c.drawArc(rf, 90, 180, true, p);
        } else {
            c.drawLine(w * 0.58f, h * 0.3f, w * 0.4f, h * 0.5f, p);
            c.drawLine(w * 0.4f, h * 0.5f, w * 0.58f, h * 0.7f, p);
        }
    }
}
