package com.sparrowmarket.store;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/** Colors and style switches. fresh = Android 5-8 look, !fresh = classic Android 2-4 look. */
final class Look {
    boolean fresh;
    boolean dark;
    int accent, bg, row, text, text2, divider;
    int barTop, barBottom, barText;
    int tabTop, tabBottom, tabText;
    int headerBg, headerText, pressed, starOn, starOff;

    static Look load(Context c) {
        SharedPreferences sp = c.getSharedPreferences("sparrow", Context.MODE_PRIVATE);
        boolean fresh = Build.VERSION.SDK_INT >= 21;
        boolean dark = sp.contains("dark") ? sp.getBoolean("dark", false) : fresh;
        return new Look(fresh, dark);
    }

    static void setDark(Context c, boolean dark) {
        c.getSharedPreferences("sparrow", Context.MODE_PRIVATE).edit().putBoolean("dark", dark).commit();
    }

    Look(boolean fresh, boolean dark) {
        this.fresh = fresh;
        this.dark = dark;
        if (!fresh) {
            // Classic Android 2.x Market: black bar, bright green accent, bevels
            accent = 0xFF99CC00;
            barTop = 0xFF4A4A4A;
            barBottom = 0xFF121212;
            barText = 0xFFFFFFFF;
            headerBg = 0xFF8DB600;
            headerText = 0xFFFFFFFF;
            pressed = 0x6699CC00;
            starOn = 0xFF99CC00;
            if (dark) {
                bg = 0xFF1C1C1C;
                row = 0xFF1C1C1C;
                text = 0xFFF0F0F0;
                text2 = 0xFFA0A0A0;
                divider = 0xFF333333;
                tabTop = 0xFF3A3A3A;
                tabBottom = 0xFF202020;
                tabText = 0xFFD0D0D0;
                starOff = 0xFF555555;
            } else {
                bg = 0xFFFFFFFF;
                row = 0xFFFFFFFF;
                text = 0xFF222222;
                text2 = 0xFF777777;
                divider = 0xFFD0D0D0;
                tabTop = 0xFFEEEEEE;
                tabBottom = 0xFFCDCDCD;
                tabText = 0xFF333333;
                starOff = 0xFFCCCCCC;
            }
        } else {
            // Android 4/5 era (Holo): flat, hard edges, blue accent
            accent = 0xFF33B5E5;
            headerBg = 0x00000000;
            headerText = 0xFF33B5E5;
            pressed = 0x4433B5E5;
            starOn = 0xFF33B5E5;
            if (dark) {
                bg = 0xFF0E0E0E;
                row = 0xFF1C1C1C;
                text = 0xFFEEEEEE;
                text2 = 0xFF999999;
                divider = 0xFF0E0E0E;
                barTop = 0xFF1A1A1A;
                barBottom = 0xFF1A1A1A;
                barText = 0xFFFFFFFF;
                tabTop = 0xFF1A1A1A;
                tabBottom = 0xFF1A1A1A;
                tabText = 0xFF999999;
                starOff = 0xFF444444;
            } else {
                bg = 0xFFE6E6E6;
                row = 0xFFFFFFFF;
                text = 0xFF222222;
                text2 = 0xFF777777;
                divider = 0xFFE6E6E6;
                barTop = 0xFFF3F3F3;
                barBottom = 0xFFF3F3F3;
                barText = 0xFF222222;
                tabTop = 0xFFF3F3F3;
                tabBottom = 0xFFF3F3F3;
                tabText = 0xFF666666;
                starOff = 0xFFCCCCCC;
            }
        }
    }
}
