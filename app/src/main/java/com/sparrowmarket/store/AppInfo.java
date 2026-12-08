package com.sparrowmarket.store;

import android.graphics.Bitmap;

final class AppInfo {
    String id = "";
    String name = "";
    String developer = "";
    String category = "apps";
    String price = "Free";
    String size = "";
    String version = "";
    String minAndroid = "";
    String tagline = "";
    String description = "";
    String license = "";
    String releaseDate = "";
    // where the files live (all names follow the rule <package>_<versionCode>...)
    String repo = "";
    String tag = "";
    String base = "";
    String apkName = "";
    String sha256 = "";
    int iconSize = 96;
    Bitmap icon;
    float rating;
    int color;
    boolean featured;

    String letter() {
        return name.length() > 0 ? name.substring(0, 1).toUpperCase() : "?";
    }
}
