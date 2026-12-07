package com.sparrowmarket.store;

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
    float rating;
    int color;
    boolean featured;

    String letter() {
        return name.length() > 0 ? name.substring(0, 1).toUpperCase() : "?";
    }
}
