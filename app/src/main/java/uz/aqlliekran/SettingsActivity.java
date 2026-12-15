package uz.aqlliekran;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.util.Calendar;

/** Ota-ona sozlamalari. */
public class SettingsActivity extends Activity {

    private Prefs prefs;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.LIGHT);
        root = Ui.column(this, 16);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Prefs.authValid()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        build();
    }

    public static boolean isServiceOn(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (s == null) return false;
        String full = c.getPackageName() + "/" + GuardService.class.getName();
        String shrt = c.getPackageName() + "/.GuardService";
        for (String part : s.split(":")) {
            if (part.equalsIgnoreCase(full) || part.equalsIgnoreCase(shrt)) return true;
        }
        return false;
    }

    private void section(String title) {
        TextView t = Ui.text(this, title, 18, true, Ui.BLUE);
        t.setPadding(0, Ui.dp(this, 14), 0, 0);
        root.addView(t);
    }

    private void note(String s) {
        root.addView(Ui.text(this, s, 14, false, Ui.GRAY));
    }

    private Button action(String text, int color, View.OnClickListener l) {
        Button b = Ui.button(this, text, color, 16);
        b.setOnClickListener(l);
        root.addView(b);
        return b;
    }

    private void build() {
        root.removeAllViews();
        root.addView(Ui.center(Ui.text(this, "⚙️ Aqlli Ekran sozlamalari", 24, true, Color.BLACK)));

        // ---------------- holat
        Calendar now = Calendar.getInstance();
        prefs.rollPeriod(now);
        boolean on = isServiceOn(this);
        boolean active = prefs.isActive(now);
        int rem = prefs.remainingSec();
        String state = (on ? "✅ Nazorat xizmati yoqilgan" : "❌ Nazorat xizmati O'CHIQ — pastdagi 1-qadamni bajaring")
                + "\n" + (active ? "🟢 Hozir nazorat vaqti" : "⚪ Hozir nazorat vaqti emas")
                + "\n⏱ Qolgan vaqt: " + (rem / 60) + " daq " + (rem % 60) + " son"
                + "\n" + (prefs.locked() ? "🔒 Hozir qulflangan" : "🔓 Qulflanmagan");
        TextView st = Ui.text(this, state, 16, false, Color.BLACK);
        st.setBackground(Ui.round(this, Color.WHITE));
        st.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        root.addView(st);

        // ---------------- ruxsatlar
        section("1. Ruxsatlar (bir marta sozlanadi)");
        action((on ? "✅ " : "❌ ") + "Maxsus imkoniyatlar: «Aqlli Ekran nazorati»ni yoqish",
                on ? Ui.GREEN : Ui.RED, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    }
                });
        note("Agar tugma kulrang bo'lib yoqilmasa (Android 13+): pastdagi «Ilova ma'lumotlari» → yuqori o'ngdagi ⋮ → «Cheklangan sozlamalarga ruxsat berish», so'ng qaytadan yoqing.");
        action("Ilova ma'lumotlari", Ui.GRAY, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        boolean overlay = Settings.canDrawOverlays(this);
        action((overlay ? "✅ " : "⚠️ ") + "Boshqa ilovalar ustidan ochilish ruxsati",
                overlay ? Ui.GREEN : Ui.ORANGE, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:" + getPackageName())));
                        } catch (Exception e) {
                            Toast.makeText(SettingsActivity.this, "Ochib bo'lmadi", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        boolean battery = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        action((battery ? "✅ " : "⚠️ ") + "Batareya tejashdan chiqarish",
                battery ? Ui.GREEN : Ui.ORANGE, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:" + getPackageName())));
                        } catch (Exception e) {
                            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                        }
                    }
                });
        if (Build.MANUFACTURER != null && Build.MANUFACTURER.toLowerCase().contains("xiaomi")) {
            note("Xiaomi/Redmi: Ilova ma'lumotlari → «Avtoishga tushirish»ni yoqing va «Boshqa ruxsatlar» → «Fonda ishlayotganda qalqib chiquvchi oynalarni ko'rsatish»ga ruxsat bering.");
        }

        // ---------------- ilovalar
        section("2. Nazorat qilinadigan ilovalar");
        int n = prefs.targets().size();
        action("📱 Ilovalarni tanlash (" + n + " ta tanlangan)", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, AppPickerActivity.class));
            }
        });

        // ---------------- vaqt
        section("3. Qachon nazorat qilinsin");
        action("🕕 Boshlanish: " + Prefs.fmtTime(prefs.startMin()), Ui.OPTION, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickTime("startMin", prefs.startMin());
            }
        });
        action("🌙 Tugash: " + Prefs.fmtTime(prefs.endMin()), Ui.OPTION, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickTime("endMin", prefs.endMin());
            }
        });
        note("Masalan 18:00 – 06:00: kechqurundan ertalabgacha. Ikkalasi bir xil bo'lsa — kun bo'yi.");

        CheckBox weekend = new CheckBox(this);
        weekend.setText("Dam olish kunlari (shanba, yakshanba) kun bo'yi nazorat");
        weekend.setTextSize(16);
        weekend.setChecked(prefs.weekendAllDay());
        weekend.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                prefs.putBool("weekend", checked);
            }
        });
        root.addView(weekend);

        // ---------------- qoidalar
        section("4. Qoidalar");
        numberRow("⏱ Bepul vaqt", "freeMin", prefs.freeMin(), "daqiqa", 1, 240);
        numberRow("🎁 To'g'ri javobdan keyin beriladigan vaqt", "bonusMin", prefs.bonusMin(), "daqiqa", 1, 240);
        numberRow("❓ Savollar soni", "qCount", prefs.qCount(), "ta", 5, 50);
        numberRow("🎯 O'tish foizi", "passPct", prefs.passPct(), "%", 50, 100);

        final String[] subjKeys = {QuestionGenerator.SUBJECT_MIX, QuestionGenerator.SUBJECT_MATH, QuestionGenerator.SUBJECT_RUS};
        final String[] subjNames = {"Aralash (matematika + mantiq + rus tili)", "Matematika + mantiq", "Rus tili"};
        int cur = 0;
        for (int i = 0; i < subjKeys.length; i++) if (subjKeys[i].equals(prefs.subject())) cur = i;
        final int curIdx = cur;
        action("📚 Savollar: " + subjNames[cur], Ui.OPTION, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle("Savollar turi")
                        .setSingleChoiceItems(subjNames, curIdx, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                prefs.putString("subject", subjKeys[which]);
                                d.dismiss();
                                build();
                            }
                        })
                        .show();
            }
        });

        // ---------------- boshqaruv
        section("5. Boshqaruv");
        action("🧪 Sinab ko'rish: hozir qulflash", Ui.ORANGE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.setLocked(true);
                Intent i = new Intent(SettingsActivity.this, LockActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        });
        action("🔄 Bepul vaqtni qaytadan berish / qulfni ochish", Ui.GREEN, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.resetPeriod();
                Toast.makeText(SettingsActivity.this, "Tayyor", Toast.LENGTH_SHORT).show();
                build();
            }
        });
        action("🔑 PIN kodni o'zgartirish", Ui.GRAY, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changePin();
            }
        });
        note("Diqqat: bolalar telefon «Sozlamalar»idan Maxsus imkoniyatlarni o'chirib qo'yishi mumkin. Vaqti-vaqti bilan yuqoridagi holatni tekshirib turing.");
    }

    private void numberRow(final String label, final String key, int value, final String unit,
                           final int min, final int max) {
        action(label + ": " + value + " " + unit, Ui.OPTION, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final EditText e = new EditText(SettingsActivity.this);
                e.setInputType(InputType.TYPE_CLASS_NUMBER);
                e.setText(String.valueOf(currentValue(key)));
                new AlertDialog.Builder(SettingsActivity.this)
                        .setTitle(label + " (" + min + "–" + max + ")")
                        .setView(e)
                        .setPositiveButton("Saqlash", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                int v2;
                                try {
                                    v2 = Integer.parseInt(e.getText().toString().trim());
                                } catch (NumberFormatException ex) {
                                    return;
                                }
                                v2 = Math.max(min, Math.min(max, v2));
                                prefs.putInt(key, v2);
                                build();
                            }
                        })
                        .setNegativeButton("Bekor", null)
                        .show();
            }
        });
    }

    private int currentValue(String key) {
        switch (key) {
            case "freeMin": return prefs.freeMin();
            case "bonusMin": return prefs.bonusMin();
            case "qCount": return prefs.qCount();
            default: return prefs.passPct();
        }
    }

    private void pickTime(final String key, int value) {
        new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker view, int h, int m) {
                prefs.putInt(key, h * 60 + m);
                build();
            }
        }, value / 60, value % 60, true).show();
    }

    private void changePin() {
        LinearLayout box = Ui.column(this, 16);
        final EditText p1 = Ui.pinField(this, "Yangi PIN");
        final EditText p2 = Ui.pinField(this, "Takrorlang");
        box.addView(p1);
        box.addView(p2);
        new AlertDialog.Builder(this)
                .setTitle("PIN kodni o'zgartirish")
                .setView(box)
                .setPositiveButton("Saqlash", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String a = p1.getText().toString();
                        if (a.length() >= 4 && a.equals(p2.getText().toString())) {
                            prefs.setPin(a);
                            Toast.makeText(SettingsActivity.this, "PIN o'zgartirildi", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(SettingsActivity.this, "PIN mos emas yoki 4 raqamdan kam", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Bekor", null)
                .show();
    }
}
