package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

final class AppIconView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private int color = 0xFF3F8F3F;
    private String letter = "?";
    private boolean fresh;

    AppIconView(Context c) {
        super(c);
    }

    void set(AppInfo a, boolean fresh) {
        this.color = a.color;
        this.letter = a.letter();
        this.fresh = fresh;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        r.set(1, 1, getWidth() - 1, getHeight() - 1);
        Util.drawIcon(c, p, r, color, letter, fresh);
    }
}
