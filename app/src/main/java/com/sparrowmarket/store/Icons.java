package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileOutputStream;

/** App icons: <base>_icon-<size>.png from the release, kept in the app cache folder. */
final class Icons {
    private Icons() {}

    private static String name(AppInfo a) {
        return a.base + "_icon-" + a.iconSize + ".png";
    }

    static Bitmap disk(Context c, AppInfo a) {
        if (a.base.length() == 0) {
            return null;
        }
        File f = new File(c.getCacheDir(), name(a));
        if (!f.exists()) {
            return null;
        }
        return BitmapFactory.decodeFile(f.getAbsolutePath());
    }

    /** Downloads the icon if it is not saved yet. Call from a background thread. */
    static boolean download(Context c, AppInfo a) {
        if (a.base.length() == 0 || a.repo.length() == 0 || a.tag.length() == 0) {
            return false;
        }
        File f = new File(c.getCacheDir(), name(a));
        if (f.exists()) {
            return true;
        }
        byte[] data = Catalog.get(Catalog.fileUrl(a.repo, a.tag, name(a)));
        if (data == null || BitmapFactory.decodeByteArray(data, 0, data.length) == null) {
            return false;
        }
        try {
            FileOutputStream out = new FileOutputStream(f);
            out.write(data);
            out.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
