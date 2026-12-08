package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;

final class Util {
    private Util() {}

    static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static int lighten(int color, float f) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb(r + (int) ((255 - r) * f), g + (int) ((255 - g) * f), b + (int) ((255 - b) * f));
    }

    static int darken(int color, float f) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb((int) (r * (1 - f)), (int) (g * (1 - f)), (int) (b * (1 - f)));
    }

    @SuppressWarnings("deprecation")
    static void setBg(View v, Drawable d) {
        if (Build.VERSION.SDK_INT >= 16) {
            v.setBackground(d);
        } else {
            v.setBackgroundDrawable(d);
        }
    }

    static StateListDrawable pressable(int pressedColor) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(pressedColor));
        s.addState(new int[]{}, new ColorDrawable(0x00000000));
        return s;
    }

    /** Draws the real icon of the app if it is loaded, otherwise the letter tile. */
    static void drawAppIcon(Canvas c, Paint p, RectF r, AppInfo a, boolean fresh) {
        if (a.icon != null) {
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFFFFF);
            p.setFilterBitmap(true);
            c.drawBitmap(a.icon, null, r, p);
        } else {
            drawIcon(c, p, r, a.color, a.letter(), fresh);
        }
    }

    /** Draws an app icon: classic = glossy with bevel, fresh = flat. Uses the given paint. */
    static void drawIcon(Canvas c, Paint p, RectF r, int color, String letter, boolean fresh) {
        float rad = Math.min(r.width(), r.height()) * (fresh ? 0.16f : 0.2f);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        if (fresh) {
            p.setColor(color);
            c.drawRoundRect(r, rad, rad, p);
        } else {
            p.setShader(new LinearGradient(r.left, r.top, r.left, r.bottom,
                    lighten(color, 0.25f), darken(color, 0.25f), Shader.TileMode.CLAMP));
            c.drawRoundRect(r, rad, rad, p);
            p.setShader(new LinearGradient(r.left, r.top, r.left, r.centerY(),
                    0x66FFFFFF, 0x10FFFFFF, Shader.TileMode.CLAMP));
            RectF top = new RectF(r.left, r.top, r.right, r.centerY());
            c.drawRoundRect(top, rad, rad, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, r.width() * 0.02f));
            p.setColor(darken(color, 0.55f));
            c.drawRoundRect(r, rad, rad, p);
            p.setStyle(Paint.Style.FILL);
        }
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(r.height() * 0.5f);
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText(letter, r.centerX(), r.centerY() - (fm.ascent + fm.descent) / 2f, p);
    }
}
