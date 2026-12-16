package uz.aqlliekran;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Telefonga o'rnatilgan ilovalar ichidan nazorat qilinadiganlarini tanlash. */
public class AppPickerActivity extends Activity {

    /** Birinchi ochilganda avtomatik belgilanadigan mashhur ilovalar (agar o'rnatilgan bo'lsa). */
    private static final List<String> POPULAR = Arrays.asList(
            "com.google.android.youtube", "com.instagram.android", "com.facebook.katana",
            "com.facebook.lite", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill",
            "com.snapchat.android", "com.google.android.apps.youtube.kids", "com.instagram.lite",
            "com.likee.video", "video.like", "com.vkontakte.android", "ru.ok.android",
            "com.roblox.client", "com.supercell.brawlstars", "com.kwai.video");

    private static class AppItem {
        String label;
        String pkg;
        Drawable icon;
    }

    private Prefs prefs;
    private final List<AppItem> items = new ArrayList<>();
    private Set<String> selected;
    private BaseAdapter adapter;
    private TextView header;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        L.init(this);
        selected = prefs.targets();

        LinearLayout root = Ui.column(this, 12);
        root.setBackgroundColor(Ui.LIGHT);
        header = Ui.text(this, "Yuklanmoqda…", 18, true, Color.BLACK);
        root.addView(header);
        root.addView(Ui.text(this,
                "Belgilangan ilovalar nazorat vaqtida hisoblanadi (⟪YouTube, Instagram, Facebook, TikTok⟫, o'yinlar va h.k.).",
                14, false, Ui.GRAY));

        ListView list = new ListView(this);
        adapter = new BaseAdapter() {
            @Override
            public int getCount() { return items.size(); }

            @Override
            public Object getItem(int i) { return items.get(i); }

            @Override
            public long getItemId(int i) { return i; }

            @Override
            public View getView(int i, View convert, ViewGroup parent) {
                LinearLayout row;
                if (convert instanceof LinearLayout) {
                    row = (LinearLayout) convert;
                } else {
                    row = new LinearLayout(AppPickerActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    int p = Ui.dp(AppPickerActivity.this, 8);
                    row.setPadding(p, p, p, p);
                    ImageView iv = new ImageView(AppPickerActivity.this);
                    int s = Ui.dp(AppPickerActivity.this, 40);
                    row.addView(iv, new LinearLayout.LayoutParams(s, s));
                    TextView tv = new TextView(AppPickerActivity.this);
                    tv.setTextSize(17);
                    tv.setTextColor(Color.BLACK);
                    tv.setPadding(Ui.dp(AppPickerActivity.this, 12), 0, 0, 0);
                    row.addView(tv, new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                    CheckBox cb = new CheckBox(AppPickerActivity.this);
                    cb.setClickable(false);
                    cb.setFocusable(false);
                    row.addView(cb);
                }
                AppItem it = items.get(i);
                ((ImageView) row.getChildAt(0)).setImageDrawable(it.icon);
                ((TextView) row.getChildAt(1)).setText(it.label);
                ((CheckBox) row.getChildAt(2)).setChecked(selected.contains(it.pkg));
                return row;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                String pkg = items.get(pos).pkg;
                if (!selected.remove(pkg)) selected.add(pkg);
                save();
                adapter.notifyDataSetChanged();
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        android.widget.Button done = Ui.button(this, "✅ Tayyor", Ui.GREEN, 18);
        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        root.addView(done);
        setContentView(root);

        loadApps();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Prefs.authValid()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }

    private void save() {
        prefs.setTargets(selected);
        prefs.setTargetsChosen();
        header.setText(L.t("Tanlangan: " + selected.size() + " ta ilova"));
    }

    private void loadApps() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                PackageManager pm = getPackageManager();
                Intent i = new Intent(Intent.ACTION_MAIN);
                i.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> infos = pm.queryIntentActivities(i, 0);
                final List<AppItem> loaded = new ArrayList<>();
                Set<String> seen = new HashSet<>();
                for (ResolveInfo ri : infos) {
                    String pkg = ri.activityInfo.packageName;
                    if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
                    AppItem it = new AppItem();
                    it.pkg = pkg;
                    it.label = String.valueOf(ri.loadLabel(pm));
                    try {
                        it.icon = ri.loadIcon(pm);
                    } catch (Exception ignored) {
                    }
                    loaded.add(it);
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!prefs.targetsChosen() && selected.isEmpty()) {
                            for (AppItem it : loaded) if (POPULAR.contains(it.pkg)) selected.add(it.pkg);
                        }
                        final Set<String> sel = selected;
                        Collections.sort(loaded, new Comparator<AppItem>() {
                            @Override
                            public int compare(AppItem a, AppItem b) {
                                boolean sa = sel.contains(a.pkg), sb = sel.contains(b.pkg);
                                if (sa != sb) return sa ? -1 : 1;
                                return a.label.compareToIgnoreCase(b.label);
                            }
                        });
                        items.clear();
                        items.addAll(loaded);
                        save();
                        adapter.notifyDataSetChanged();
                    }
                });
            }
        }).start();
    }
}
