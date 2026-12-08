package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

final class AppIconView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private AppInfo app;
    private boolean fresh;

    AppIconView(Context c) {
        super(c);
    }

    void set(AppInfo a, boolean fresh) {
        this.app = a;
        this.fresh = fresh;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (app == null) {
            return;
        }
        r.set(1, 1, getWidth() - 1, getHeight() - 1);
        Util.drawAppIcon(c, p, r, app, fresh);
    }
}
