package com.sparrowmarket.store;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Catalog from the Sparrow Worker (GET /catalog.signed, checked with the catalog public key). The last good answer is kept in a file,
 * so the store still shows apps without a connection.
 * Files of an app follow the rule: <base>.apk, <base>.json, <base>_icon-<size>.png
 * where <base> = <package>_<versionCode>; the Worker sends "base" for every card.
 */
final class Catalog {
    static final String BASE = "http://sparrow-market.sparrownet.workers.dev";
    private static final int[] SIZES = {48, 72, 96, 144, 192};
    private static final int[] PALETTE = {0xFFD9661F, 0xFF2D7DD2, 0xFF1F8A70, 0xFF7B4FB8,
            0xFFC73E3E, 0xFF4F9A1E, 0xFFB5651D, 0xFFD18A00};
    private static final int MAX_FEATURED = 5;

    private Catalog() {}

    static String fileUrl(String repo, String tag, String name) {
        return BASE + "/f/" + repo + "/" + tag + "/" + name;
    }

    private static File cacheFile(Context c) {
        return new File(c.getFilesDir(), "catalog.json");
    }

    static byte[] get(String url) {
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(url).openConnection();
            con.setConnectTimeout(10000);
            con.setReadTimeout(20000);
            if (con.getResponseCode() != 200) {
                return null;
            }
            InputStream in = con.getInputStream();
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            in.close();
            return bo.toByteArray();
        } catch (Exception e) {
            return null;
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    private static File seqFile(Context c) {
        return new File(c.getFilesDir(), "catalog.seq");
    }

    private static long readSeq(Context c) {
        try {
            File f = seqFile(c);
            if (!f.exists()) {
                return 0;
            }
            FileInputStream in = new FileInputStream(f);
            byte[] buf = new byte[32];
            int n = in.read(buf);
            in.close();
            return n > 0 ? Long.parseLong(new String(buf, 0, n, "US-ASCII").trim()) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private static void writeFile(File f, byte[] data) throws Exception {
        FileOutputStream out = new FileOutputStream(f);
        out.write(data);
        out.close();
    }

    /**
     * Downloads the signed catalog (GET /catalog.signed), checks the signature and keeps it.
     * An unsigned, wrongly signed or older (smaller seq) catalog is rejected and the saved one stays.
     * Call from a background thread.
     */
    static boolean refresh(Context c) {
        byte[] data = get(BASE + "/catalog.signed");
        if (data == null) {
            return false;
        }
        byte[] json = CatalogSig.open(data);
        if (json == null) {
            return false;
        }
        try {
            JSONObject o = new JSONObject(new String(json, "UTF-8"));
            o.getJSONArray("apps");
            long seq = o.optLong("seq", 0);
            if (seq <= 0 || seq < readSeq(c)) {
                return false;
            }
            writeFile(cacheFile(c), json);
            writeFile(seqFile(c), String.valueOf(seq).getBytes("US-ASCII"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** The last saved catalog (empty list if there is none yet). */
    static ArrayList<AppInfo> cached(Context c) {
        ArrayList<AppInfo> out = new ArrayList<AppInfo>();
        try {
            File f = cacheFile(c);
            if (!f.exists()) {
                return out;
            }
            FileInputStream in = new FileInputStream(f);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
            }
            in.close();
            parse(c, new String(bo.toByteArray(), "UTF-8"), out);
        } catch (Exception e) {
            // empty list on error
        }
        return out;
    }

    private static int pickIconSize(Context c) {
        float px = 80f * c.getResources().getDisplayMetrics().density;
        for (int i = 0; i < SIZES.length; i++) {
            if (SIZES[i] >= px) {
                return SIZES[i];
            }
        }
        return SIZES[SIZES.length - 1];
    }

    private static String loc(JSONObject o, String key) {
        Object v = o.opt(key);
        if (v instanceof JSONObject) {
            JSONObject l = (JSONObject) v;
            String s = l.optString("en", "");
            return s.length() > 0 ? s : l.optString("ru", "");
        }
        return v instanceof String ? (String) v : "";
    }

    private static void parse(Context c, String json, ArrayList<AppInfo> out) throws Exception {
        JSONArray arr = new JSONObject(json).getJSONArray("apps");
        int iconSize = pickIconSize(c);
        int featApps = 0;
        int featGames = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject e = arr.getJSONObject(i);
            JSONObject card = e.getJSONObject("card");
            AppInfo a = new AppInfo();
            a.id = card.optString("id", "");
            if (a.id.length() == 0) {
                continue;
            }
            a.name = card.optString("name", a.id);
            a.developer = card.optString("author", "");
            a.tagline = loc(card, "summary");
            a.description = loc(card, "description");
            a.license = card.optString("license", "");
            JSONObject v = card.optJSONObject("version");
            if (v != null) {
                a.version = v.optString("name", "");
                a.releaseDate = v.optString("releaseDate", "");
            }
            JSONObject an = card.optJSONObject("android");
            if (an != null) {
                a.minAndroid = an.optString("minVersion", "");
            }
            JSONObject f = card.optJSONObject("file");
            if (f != null) {
                a.apkName = f.optString("name", "");
                a.sha256 = f.optString("sha256", "");
                long bytes = f.optLong("size", 0);
                if (bytes > 0) {
                    a.size = String.format(Locale.US, "%.1f MB", bytes / 1048576.0);
                }
            }
            a.repo = e.optString("repo", "");
            a.tag = e.optString("tag", "");
            a.base = e.optString("base", "");
            a.iconSize = iconSize;
            JSONArray cats = card.optJSONArray("categories");
            boolean game = false;
            if (cats != null) {
                for (int k = 0; k < cats.length(); k++) {
                    if (cats.optString(k, "").toLowerCase(Locale.ENGLISH).indexOf("game") >= 0) {
                        game = true;
                    }
                }
            }
            a.category = game ? "games" : "apps";
            a.color = PALETTE[(a.id.hashCode() & 0x7FFFFFFF) % PALETTE.length];
            if (game) {
                a.featured = featGames++ < MAX_FEATURED;
            } else {
                a.featured = featApps++ < MAX_FEATURED;
            }
            a.icon = Icons.disk(c, a);
            out.add(a);
        }
    }
}
