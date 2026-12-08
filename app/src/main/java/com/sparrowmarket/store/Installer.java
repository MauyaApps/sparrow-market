package com.sparrowmarket.store;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/** Downloads an APK through the Worker, checks SHA-256 from the catalog card and hands it to the system installer. */
final class Installer {
    interface Progress {
        void onProgress(int percent);
    }

    private Installer() {}

    static File apkFile(Context c, AppInfo a) {
        if (a.apkName.length() == 0 || a.apkName.indexOf('/') >= 0 || a.apkName.indexOf("..") >= 0) {
            return null;
        }
        File dir = c.getExternalFilesDir(null);
        if (dir == null) {
            dir = c.getCacheDir();
        }
        return new File(dir, a.apkName);
    }

    /** Returns null when the file is downloaded and verified, otherwise a short error text. Blocking. */
    static String download(Context c, AppInfo a, File out, Progress p) {
        if (a.sha256.length() != 64) {
            return "The catalog has no checksum for this app, so it will not be installed.";
        }
        if (a.repo.length() == 0 || a.tag.length() == 0 || a.apkName.length() == 0) {
            return "The catalog entry has no file address.";
        }
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(Catalog.fileUrl(a.repo, a.tag, a.apkName)).openConnection();
            con.setConnectTimeout(15000);
            con.setReadTimeout(30000);
            int code = con.getResponseCode();
            if (code != 200) {
                return "Server answered " + code + ".";
            }
            long total = con.getContentLength();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            InputStream in = con.getInputStream();
            FileOutputStream fo = new FileOutputStream(out);
            byte[] buf = new byte[16384];
            int n;
            long got = 0;
            int last = -1;
            while ((n = in.read(buf)) > 0) {
                fo.write(buf, 0, n);
                md.update(buf, 0, n);
                got += n;
                if (total > 0) {
                    int pc = (int) (got * 100 / total);
                    if (pc != last) {
                        last = pc;
                        p.onProgress(pc);
                    }
                }
            }
            fo.close();
            in.close();
            StringBuilder sb = new StringBuilder();
            byte[] d = md.digest();
            for (int i = 0; i < d.length; i++) {
                sb.append(String.format("%02x", d[i] & 0xFF));
            }
            if (!sb.toString().equalsIgnoreCase(a.sha256)) {
                out.delete();
                return "The downloaded file does not match its checksum. It was deleted.";
            }
            return null;
        } catch (Exception e) {
            out.delete();
            return "Download failed. Check your connection.";
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    /** Android 7+ uses a PackageInstaller session (no file:// sharing), older versions open the APK directly. */
    static void install(Activity act, File apk) throws Exception {
        if (Build.VERSION.SDK_INT >= 24) {
            SessionInstall.install(act, apk);
        } else {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(Uri.fromFile(apk), "application/vnd.android.package-archive");
            act.startActivity(i);
        }
    }
}
