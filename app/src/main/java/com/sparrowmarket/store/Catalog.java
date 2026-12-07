package com.sparrowmarket.store;

import android.content.Context;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

/** Reads the app catalog. For now it is a sample file inside the app (assets/catalog.json). */
final class Catalog {
    private Catalog() {}

    static ArrayList<AppInfo> load(Context c) {
        ArrayList<AppInfo> out = new ArrayList<AppInfo>();
        try {
            InputStream in = c.getAssets().open("catalog.json");
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            in.close();
            JSONObject root = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
            JSONArray arr = root.getJSONArray("apps");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                AppInfo a = new AppInfo();
                a.id = o.optString("id", "");
                a.name = o.optString("name", "");
                a.developer = o.optString("developer", "");
                a.category = o.optString("category", "apps");
                a.price = o.optString("price", "Free");
                a.size = o.optString("size", "");
                a.version = o.optString("version", "");
                a.minAndroid = o.optString("minAndroid", "");
                a.tagline = o.optString("tagline", "");
                a.description = o.optString("description", "");
                a.rating = (float) o.optDouble("rating", 0);
                a.color = Color.parseColor(o.optString("color", "#3F8F3F"));
                a.featured = o.optBoolean("featured", false);
                out.add(a);
            }
        } catch (Exception e) {
            // empty catalog on error
        }
        return out;
    }
}
