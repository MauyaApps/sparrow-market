package com.sparrowmarket.store;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private Look look;
    private ArrayList<AppInfo> all = new ArrayList<AppInfo>();
    private final ArrayList<AppInfo> shown = new ArrayList<AppInfo>();
    private int tab = 0; // 0 = Apps, 1 = Games, 2 = Downloads
    private String query = "";
    private EditText searchBox;
    private AppAdapter adapter;
    private String status = "Loading catalog...";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        all = Catalog.cached(this);
        build();
        refreshAsync();
    }

    private void refreshAsync() {
        new Thread(new Runnable() {
            public void run() {
                boolean ok = Catalog.refresh(MainActivity.this);
                final ArrayList<AppInfo> fresh = Catalog.cached(MainActivity.this);
                for (int i = 0; i < fresh.size(); i++) {
                    AppInfo a = fresh.get(i);
                    if (a.icon == null && Icons.download(MainActivity.this, a)) {
                        a.icon = Icons.disk(MainActivity.this, a);
                    }
                }
                if (!ok && fresh.isEmpty()) {
                    status = "Could not load the catalog. Check your connection.";
                }
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (isFinishing()) {
                            return;
                        }
                        all = fresh;
                        build();
                    }
                });
            }
        }).start();
    }

    private int dp(float v) {
        return Util.dp(this, v);
    }

    private void build() {
        look = Look.load(this);
        getWindow().setBackgroundDrawable(new ColorDrawable(look.bg));
        query = "";
        setContentView(buildRoot());
    }

    private void filter() {
        shown.clear();
        if (tab == 2) {
            return;
        }
        String cat = tab == 0 ? "apps" : "games";
        String q = query.toLowerCase(Locale.ENGLISH);
        for (int i = 0; i < all.size(); i++) {
            AppInfo a = all.get(i);
            if (!a.category.equals(cat)) {
                continue;
            }
            if (q.length() > 0 && a.name.toLowerCase(Locale.ENGLISH).indexOf(q) < 0) {
                continue;
            }
            shown.add(a);
        }
    }

    private View buildRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(look.bg);

        root.addView(buildTopBar(), new LinearLayout.LayoutParams(MATCH, dp(52)));

        View line = new View(this);
        line.setBackgroundColor(look.fresh ? look.accent : 0xFF000000);
        root.addView(line, new LinearLayout.LayoutParams(MATCH, look.fresh ? dp(2) : 1));

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setHint("Search");
        searchBox.setTextColor(look.text);
        searchBox.setHintTextColor(look.text2);
        searchBox.setBackgroundColor(look.dark ? 0xFF2A2A2A : 0xFFF0F0F0);
        searchBox.setPadding(dp(12), dp(8), dp(12), dp(8));
        searchBox.setVisibility(View.GONE);
        searchBox.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable s) {
                query = s.toString();
                filter();
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            }
        });
        root.addView(searchBox, new LinearLayout.LayoutParams(MATCH, WRAP));

        root.addView(buildTabs(), new LinearLayout.LayoutParams(MATCH, dp(44)));
        root.addView(buildList(), new LinearLayout.LayoutParams(MATCH, 0, 1f));
        return root;
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        if (look.fresh) {
            bar.setBackgroundColor(look.barTop);
        } else {
            Util.setBg(bar, new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{look.barTop, look.barBottom}));
        }
        bar.setPadding(dp(10), 0, dp(4), 0);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        bar.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(34)));

        TextView title = new TextView(this);
        title.setText("Sparrow Market");
        title.setTextColor(look.barText);
        title.setTextSize(20);
        title.setSingleLine(true);
        if (!look.fresh) {
            title.setTypeface(Typeface.DEFAULT_BOLD);
        }
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, WRAP, 1f);
        tl.leftMargin = dp(10);
        bar.addView(title, tl);

        IconButton search = new IconButton(this, IconButton.SEARCH, look.barText);
        search.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                toggleSearch();
            }
        });
        bar.addView(search, new LinearLayout.LayoutParams(dp(44), dp(44)));

        IconButton theme = new IconButton(this, IconButton.THEME, look.barText);
        theme.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Look.setDark(MainActivity.this, !look.dark);
                build();
            }
        });
        bar.addView(theme, new LinearLayout.LayoutParams(dp(44), dp(44)));
        return bar;
    }

    private void toggleSearch() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (searchBox.getVisibility() == View.VISIBLE) {
            searchBox.setText("");
            searchBox.setVisibility(View.GONE);
            imm.hideSoftInputFromWindow(searchBox.getWindowToken(), 0);
        } else {
            searchBox.setVisibility(View.VISIBLE);
            searchBox.requestFocus();
            imm.showSoftInput(searchBox, 0);
        }
    }

    private View buildTabs() {
        String[] names = {"Apps", "Games", "Downloads"};
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            if (i > 0 && !look.fresh) {
                View sep = new View(this);
                sep.setBackgroundColor(look.divider);
                row.addView(sep, new LinearLayout.LayoutParams(1, MATCH));
            }
            TextView t = new TextView(this);
            t.setText(look.fresh ? names[i].toUpperCase(Locale.ENGLISH) : names[i]);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(14);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            boolean sel = (i == tab);
            t.setTextColor(sel && look.fresh ? look.accent : look.tabText);
            Drawable base = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{look.tabTop, look.tabBottom});
            if (sel) {
                LayerDrawable ld = new LayerDrawable(new Drawable[]{base, new ColorDrawable(look.accent)});
                ld.setLayerInset(1, 0, dp(44) - dp(3), 0, 0);
                Util.setBg(t, ld);
            } else {
                Util.setBg(t, base);
            }
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    tab = idx;
                    build();
                }
            });
            row.addView(t, new LinearLayout.LayoutParams(0, MATCH, 1f));
        }
        return row;
    }

    private View buildList() {
        filter();
        ListView lv = new ListView(this);
        lv.setBackgroundColor(look.bg);
        lv.setCacheColorHint(look.bg);
        lv.setDivider(new ColorDrawable(look.fresh ? look.bg : look.divider));
        lv.setDividerHeight(look.fresh ? dp(2) : 1);
        lv.setSelector(Util.pressable(look.pressed));
        lv.setDrawSelectorOnTop(true);
        lv.addHeaderView(buildHeader(), null, false);
        adapter = new AppAdapter();
        lv.setAdapter(adapter);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Object o = parent.getItemAtPosition(position);
                if (o instanceof AppInfo) {
                    openDetail((AppInfo) o);
                }
            }
        });
        return lv;
    }

    private View section(String text) {
        TextView t = new TextView(this);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        if (look.fresh) {
            t.setText(text.toUpperCase(Locale.ENGLISH));
            t.setTextColor(look.accent);
            t.setTextSize(12);
            t.setPadding(dp(14), dp(14), dp(14), dp(4));
        } else {
            t.setText(text);
            t.setTextColor(look.headerText);
            t.setBackgroundColor(look.headerBg);
            t.setTextSize(13);
            t.setPadding(dp(10), dp(4), dp(10), dp(4));
        }
        return t;
    }

    private View buildHeader() {
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.VERTICAL);
        if (tab != 2 && hasFeatured()) {
            h.addView(section("Featured"));
            int sw = getResources().getDisplayMetrics().widthPixels;
            int bw = look.fresh ? (int) (sw * 0.82f) : sw - dp(16);
            int bh = bw * 500 / 1024;
            String cat = tab == 0 ? "apps" : "games";

            HorizontalScrollView hs = new HorizontalScrollView(this);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout strip = new LinearLayout(this);
            strip.setOrientation(LinearLayout.HORIZONTAL);
            strip.setPadding(dp(8), dp(8), 0, dp(8));
            for (int i = 0; i < all.size(); i++) {
                final AppInfo a = all.get(i);
                if (!a.featured || !a.category.equals(cat)) {
                    continue;
                }
                BannerView bv = new BannerView(this, a, look);
                bv.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        openDetail(a);
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(bw, bh);
                lp.rightMargin = dp(8);
                strip.addView(bv, lp);
            }
            hs.addView(strip);
            h.addView(hs, new LinearLayout.LayoutParams(MATCH, WRAP));
        }
        h.addView(section(tab == 0 ? "Top apps" : (tab == 1 ? "Top games" : "Downloads")));
        if (tab == 2 || all.isEmpty()) {
            TextView note = new TextView(this);
            note.setText(tab == 2 ? "Nothing downloaded yet." : status);
            note.setTextColor(look.text2);
            note.setTextSize(15);
            note.setPadding(dp(14), dp(16), dp(14), dp(16));
            h.addView(note);
        }
        return h;
    }

    private boolean hasFeatured() {
        String cat = tab == 0 ? "apps" : "games";
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).featured && all.get(i).category.equals(cat)) {
                return true;
            }
        }
        return false;
    }

    private void openDetail(AppInfo a) {
        Intent i = new Intent(this, DetailActivity.class);
        i.putExtra("id", a.id);
        startActivity(i);
    }

    private TextView line(float sp, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT_BOLD);
        }
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private static final class Row {
        AppIconView icon;
        TextView name;
        TextView dev;
        TextView price;
        StarsView stars;
    }

    private View newRow() {
        Row h = new Row();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(look.fresh ? 12 : 10);
        row.setPadding(pad, pad, pad, pad);
        if (look.fresh) {
            row.setBackgroundColor(look.row);
        }
        int isz = dp(look.fresh ? 56 : 48);
        h.icon = new AppIconView(this);
        row.addView(h.icon, new LinearLayout.LayoutParams(isz, isz));

        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.VERTICAL);
        h.name = line(16, !look.fresh, look.text);
        h.dev = line(13, false, look.text2);
        mid.addView(h.name, new LinearLayout.LayoutParams(MATCH, WRAP));
        mid.addView(h.dev, new LinearLayout.LayoutParams(MATCH, WRAP));
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(0, WRAP, 1f);
        ml.leftMargin = dp(12);
        ml.rightMargin = dp(8);
        row.addView(mid, ml);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.RIGHT);
        h.price = line(13, true, look.text);
        h.stars = new StarsView(this);
        right.addView(h.price, new LinearLayout.LayoutParams(WRAP, WRAP));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(WRAP, WRAP);
        sl.topMargin = dp(4);
        right.addView(h.stars, sl);
        row.addView(right, new LinearLayout.LayoutParams(WRAP, WRAP));

        row.setTag(h);
        return row;
    }

    private class AppAdapter extends BaseAdapter {
        public int getCount() {
            return shown.size();
        }

        public Object getItem(int position) {
            return shown.get(position);
        }

        public long getItemId(int position) {
            return position;
        }

        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = newRow();
            }
            Row h = (Row) v.getTag();
            AppInfo a = shown.get(position);
            h.icon.set(a, look.fresh);
            h.name.setText(a.name);
            h.dev.setText(a.developer);
            h.price.setText(look.fresh ? a.price.toUpperCase(Locale.ENGLISH) : a.price);
            h.stars.set(a.rating, look.starOn, look.starOff);
            return v;
        }
    }
}
