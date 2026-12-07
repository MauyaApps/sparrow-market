package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class StarsView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float rating;
    private int on = 0xFF99CC00;
    private int off = 0xFFCCCCCC;

    StarsView(Context c) {
        super(c);
    }

    void set(float rating, int on, int off) {
        this.rating = rating;
        this.on = on;
        this.off = off;
        invalidate();
    }

    @Override
    protected void onMeasure(int wms, int hms) {
        int h = Util.dp(getContext(), 14);
        int w = h * 5 + Util.dp(getContext(), 2) * 4;
        setMeasuredDimension(w, h);
    }

    private void star(float cx, float cy, float big) {
        path.reset();
        float small = big * 0.42f;
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float rr = (i % 2 == 0) ? big : small;
            float x = cx + (float) (Math.cos(a) * rr);
            float y = cy + (float) (Math.sin(a) * rr);
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
    }

    @Override
    protected void onDraw(Canvas c) {
        float h = getHeight();
        float gap = Util.dp(getContext(), 2);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float x = i * (h + gap);
            star(x + h / 2f, h / 2f, h / 2f);
            p.setColor(off);
            c.drawPath(path, p);
            float frac = rating - i;
            if (frac > 1f) frac = 1f;
            if (frac > 0f) {
                c.save();
                c.clipRect(x, 0, x + h * frac, h);
                p.setColor(on);
                c.drawPath(path, p);
                c.restore();
            }
        }
    }
}
