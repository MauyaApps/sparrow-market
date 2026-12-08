package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

/**
 * Featured banner drawn in code (same idea as the 1024x500 "featured image" of the old market):
 * saturated background, big icon, app name and a few words. Classic = bevel and gloss, fresh = flat with accent bar.
 */
final class BannerView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final AppInfo app;
    private final Look look;

    BannerView(Context c, AppInfo app, Look look) {
        super(c);
        this.app = app;
        this.look = look;
        setClickable(true);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        int base = app.color;
        boolean fresh = look.fresh;

        p.setStyle(Paint.Style.FILL);
        if (fresh) {
            p.setShader(null);
            p.setColor(base);
            c.drawRect(0, 0, w, h, p);
            p.setColor(look.accent);
            c.drawRect(0, h - h * 0.035f, w, h, p);
        } else {
            p.setShader(new LinearGradient(0, 0, 0, h, Util.lighten(base, 0.22f), Util.darken(base, 0.3f), Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            p.setShader(new LinearGradient(0, 0, 0, h * 0.5f, 0x55FFFFFF, 0x08FFFFFF, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h * 0.5f, p);
            p.setShader(null);
            float sw = Math.max(2f, h * 0.015f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor(0x90FFFFFF);
            c.drawLine(sw / 2, sw / 2, w - sw / 2, sw / 2, p);
            c.drawLine(sw / 2, sw / 2, sw / 2, h - sw / 2, p);
            p.setColor(0x90000000);
            c.drawLine(sw / 2, h - sw / 2, w - sw / 2, h - sw / 2, p);
            c.drawLine(w - sw / 2, sw / 2, w - sw / 2, h - sw / 2, p);
            p.setStyle(Paint.Style.FILL);
        }

        float size = h * 0.56f;
        float left = w * 0.06f;
        float top = (h - size) / 2f;
        if (!fresh && app.icon == null) {
            p.setColor(0x55000000);
            r.set(left + size * 0.04f, top + size * 0.06f, left + size * 1.04f, top + size * 1.06f);
            c.drawRoundRect(r, size * 0.2f, size * 0.2f, p);
        }
        r.set(left, top, left + size, top + size);
        if (app.icon != null) {
            Util.drawAppIcon(c, p, r, app, fresh);
        } else {
            Util.drawIcon(c, p, r, Util.lighten(base, fresh ? 0.45f : 0.3f), app.letter(), fresh);
        }

        float x0 = left + size + w * 0.05f;
        float avail = w - x0 - w * 0.05f;
        tp.setColor(0xFFFFFFFF);
        tp.setTypeface(Typeface.DEFAULT_BOLD);
        float ns = h * 0.17f;
        tp.setTextSize(ns);
        while (tp.measureText(app.name) > avail && ns > h * 0.08f) {
            ns -= 1f;
            tp.setTextSize(ns);
        }
        if (!fresh) {
            tp.setShadowLayer(h * 0.02f, h * 0.01f, h * 0.015f, 0x99000000);
        } else {
            tp.clearShadowLayer();
        }
        c.drawText(app.name, x0, h * 0.48f, tp);

        tp.setTypeface(Typeface.DEFAULT);
        tp.setColor(0xE6FFFFFF);
        tp.setTextSize(h * 0.10f);
        CharSequence tag = TextUtils.ellipsize(app.tagline, tp, avail, TextUtils.TruncateAt.END);
        c.drawText(tag, 0, tag.length(), x0, h * 0.64f, tp);
    }
}
