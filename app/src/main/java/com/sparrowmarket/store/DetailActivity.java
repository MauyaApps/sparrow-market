package com.sparrowmarket.store;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.Handler;
import java.io.File;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class DetailActivity extends Activity {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Look look;
    private TextView installBtn;
    private String installLabel = "Install";
    private boolean busy;
    private BroadcastReceiver installReceiver;
    private final Handler ui = new Handler();

    private int dp(float v) {
        return Util.dp(this, v);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        look = Look.load(this);
        String id = getIntent().getStringExtra("id");
        ArrayList<AppInfo> list = Catalog.cached(this);
        AppInfo found = null;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(id)) {
                found = list.get(i);
            }
        }
        if (found == null) {
            finish();
            return;
        }
        final AppInfo app = found;
        getWindow().setBackgroundDrawable(new ColorDrawable(look.bg));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(look.bg);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        if (look.fresh) {
            bar.setBackgroundColor(look.barTop);
        } else {
            Util.setBg(bar, new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{look.barTop, look.barBottom}));
        }
        IconButton back = new IconButton(this, IconButton.BACK, look.barText);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                finish();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(52)));
        TextView title = new TextView(this);
        title.setText(app.name);
        title.setTextColor(look.barText);
        title.setTextSize(20);
        title.setSingleLine(true);
        if (!look.fresh) {
            title.setTypeface(Typeface.DEFAULT_BOLD);
        }
        bar.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));
        root.addView(bar, new LinearLayout.LayoutParams(MATCH, dp(52)));

        View line = new View(this);
        line.setBackgroundColor(look.fresh ? look.accent : 0xFF000000);
        root.addView(line, new LinearLayout.LayoutParams(MATCH, look.fresh ? dp(2) : 1));

        ScrollView sv = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(16), dp(16), dp(24));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        AppIconView icon = new AppIconView(this);
        icon.set(app, look.fresh);
        head.addView(icon, new LinearLayout.LayoutParams(dp(72), dp(72)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(20, true, look.text);
        name.setText(app.name);
        TextView dev = text(14, false, look.text2);
        dev.setText(app.developer);
        info.addView(name);
        info.addView(dev);
        LinearLayout rate = new LinearLayout(this);
        rate.setOrientation(LinearLayout.HORIZONTAL);
        rate.setGravity(Gravity.CENTER_VERTICAL);
        StarsView stars = new StarsView(this);
        stars.set(app.rating, look.starOn, look.starOff);
        rate.addView(stars, new LinearLayout.LayoutParams(WRAP, WRAP));
        TextView rt = text(13, false, look.text2);
        rt.setText(app.rating > 0 ? "  " + app.rating : "  No ratings yet");
        rate.addView(rt);
        LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(WRAP, WRAP);
        rl.topMargin = dp(4);
        info.addView(rate, rl);
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(0, WRAP, 1f);
        il.leftMargin = dp(14);
        head.addView(info, il);
        col.addView(head, new LinearLayout.LayoutParams(MATCH, WRAP));

        TextView btn = new TextView(this);
        installLabel = look.fresh ? "INSTALL" : "Install";
        installBtn = btn;
        btn.setText(installLabel);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(16);
        btn.setTextColor(0xFFFFFFFF);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        if (look.fresh) {
            btn.setBackgroundColor(look.accent);
        } else {
            GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xFFB5DC3A, 0xFF7EA800});
            g.setCornerRadius(dp(6));
            g.setStroke(dp(1), 0xFF5C7F00);
            Util.setBg(btn, g);
        }
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startInstall(app);
            }
        });
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(MATCH, dp(48));
        bl.topMargin = dp(18);
        col.addView(btn, bl);

        col.addView(heading("About this app"));
        TextView desc = text(15, false, look.text);
        desc.setSingleLine(false);
        desc.setText(app.description);
        col.addView(desc);

        col.addView(heading("Details"));
        col.addView(infoRow("Version", app.version));
        col.addView(infoRow("Size", app.size));
        col.addView(infoRow("Requires Android", app.minAndroid + " and up"));
        col.addView(infoRow("Price", app.price));
        if (app.releaseDate.length() > 0) {
            col.addView(infoRow("Released", app.releaseDate));
        }
        if (app.license.length() > 0) {
            col.addView(infoRow("License", app.license));
        }

        sv.addView(col);
        root.addView(sv, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        setContentView(root);

        if (Build.VERSION.SDK_INT >= 24) {
            installReceiver = new SessionInstall.Result();
            registerReceiver(installReceiver, new IntentFilter(SessionInstall.ACTION));
        }
        boolean debuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (debuggable && getIntent().getBooleanExtra("auto", false)) {
            startInstall(app);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (installReceiver != null) {
            unregisterReceiver(installReceiver);
        }
    }

    private void resetButton() {
        busy = false;
        installBtn.setText(installLabel);
    }

    private void fail(String msg) {
        resetButton();
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    /** Download through the Worker, check the checksum, then open the system installer. */
    private void startInstall(final AppInfo app) {
        if (busy) {
            return;
        }
        final File out = Installer.apkFile(this, app);
        if (out == null) {
            fail("The catalog entry has a bad file name.");
            return;
        }
        busy = true;
        installBtn.setText("Downloading 0%");
        new Thread(new Runnable() {
            public void run() {
                final String err = Installer.download(DetailActivity.this, app, out, new Installer.Progress() {
                    public void onProgress(final int pc) {
                        ui.post(new Runnable() {
                            public void run() {
                                installBtn.setText("Downloading " + pc + "%");
                            }
                        });
                    }
                });
                ui.post(new Runnable() {
                    public void run() {
                        if (isFinishing()) {
                            return;
                        }
                        if (err != null) {
                            fail(err);
                            return;
                        }
                        installBtn.setText("Opening installer...");
                        try {
                            Installer.install(DetailActivity.this, out);
                            ui.postDelayed(new Runnable() {
                                public void run() {
                                    resetButton();
                                }
                            }, 3000);
                        } catch (Exception e) {
                            fail("Could not start the installer.");
                        }
                    }
                });
            }
        }).start();
    }

    private TextView text(float sp, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return t;
    }

    private View heading(String s) {
        TextView t = text(look.fresh ? 12 : 15, true, look.fresh ? look.accent : look.text);
        t.setText(look.fresh ? s.toUpperCase(Locale.ENGLISH) : s);
        t.setPadding(0, dp(22), 0, dp(6));
        return t;
    }

    private View infoRow(String label, String value) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setPadding(0, dp(4), 0, dp(4));
        TextView a = text(14, false, look.text2);
        a.setText(label);
        TextView b = text(14, false, look.text);
        b.setText(value);
        b.setGravity(Gravity.RIGHT);
        r.addView(a, new LinearLayout.LayoutParams(0, WRAP, 1f));
        r.addView(b, new LinearLayout.LayoutParams(0, WRAP, 1f));
        return r;
    }
}
