package com.sparrowmarket.store;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** Installing through PackageInstaller (Android 5+; used from Android 7 where file:// links are blocked). */
@TargetApi(21)
final class SessionInstall {
    static final String ACTION = "com.sparrowmarket.store.INSTALL_RESULT";

    private SessionInstall() {}

    static void install(Activity act, File apk) throws Exception {
        PackageInstaller pi = act.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams sp =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        int id = pi.createSession(sp);
        PackageInstaller.Session s = pi.openSession(id);
        try {
            OutputStream out = s.openWrite("app", 0, apk.length());
            InputStream in = new FileInputStream(apk);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            in.close();
            s.fsync(out);
            out.close();
            Intent intent = new Intent(ACTION).setPackage(act.getPackageName());
            PendingIntent pend = PendingIntent.getBroadcast(act, id, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            s.commit(pend.getIntentSender());
        } finally {
            s.close();
        }
    }

    /** Receives the installer's answer and opens the system confirmation screen. */
    static final class Result extends BroadcastReceiver {
        @Override
        public void onReceive(Context c, Intent i) {
            int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -1);
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirm = (Intent) i.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) {
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    c.startActivity(confirm);
                }
            } else if (st == PackageInstaller.STATUS_SUCCESS) {
                Toast.makeText(c, "Installed.", Toast.LENGTH_LONG).show();
            } else {
                String m = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                Toast.makeText(c, "Install did not finish" + (m != null ? ": " + m : "."), Toast.LENGTH_LONG).show();
            }
        }
    }
}
