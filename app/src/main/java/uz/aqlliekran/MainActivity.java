package uz.aqlliekran;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

/** Kirish: ota-ona PIN kodi bilan sozlamalarga o'tiladi. Bolalar sozlamalarni o'zgartira olmaydi. */
public class MainActivity extends Activity {

    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        L.init(this);
        LinearLayout l = Ui.column(this, 24);
        l.setBackgroundColor(Ui.LIGHT);
        l.addView(Ui.center(Ui.text(this, "🧠 Aqlli Ekran", 30, true, Ui.BLUE)));
        l.addView(Ui.center(Ui.text(this, "Ota-ona nazorati", 18, false, Ui.GRAY)));
        setContentView(l);
        if (prefs.pin().isEmpty()) createPin();
        else askPin();
    }

    private void createPin() {
        LinearLayout box = Ui.column(this, 16);
        final EditText p1 = Ui.pinField(this, "Yangi PIN (kamida 4 raqam)");
        final EditText p2 = Ui.pinField(this, "PINni takrorlang");
        box.addView(p1);
        box.addView(p2);
        new AlertDialog.Builder(this)
                .setTitle(L.t("Ota-ona PIN kodini o'rnating"))
                .setMessage(L.t("Bu PIN faqat sizga ma'lum bo'lsin. Bolalar sozlamalarni o'zgartira olmasligi uchun kerak."))
                .setView(box)
                .setCancelable(false)
                .setPositiveButton(L.t("Saqlash"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String a = p1.getText().toString(), b = p2.getText().toString();
                        if (a.length() < 4) {
                            Toast.makeText(MainActivity.this, L.t("PIN kamida 4 raqam bo'lsin"), Toast.LENGTH_LONG).show();
                            createPin();
                        } else if (!a.equals(b)) {
                            Toast.makeText(MainActivity.this, L.t("PINlar bir xil emas"), Toast.LENGTH_LONG).show();
                            createPin();
                        } else {
                            prefs.setPin(a);
                            openSettings();
                        }
                    }
                })
                .setNegativeButton(L.t("Chiqish"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        finish();
                    }
                })
                .show();
    }

    private void askPin() {
        final EditText p = Ui.pinField(this, "PIN kod");
        new AlertDialog.Builder(this)
                .setTitle(L.t("Ota-ona PIN kodi"))
                .setView(p)
                .setCancelable(false)
                .setPositiveButton(L.t("Kirish"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (p.getText().toString().equals(prefs.pin())) {
                            openSettings();
                        } else {
                            Toast.makeText(MainActivity.this, L.t("PIN noto'g'ri"), Toast.LENGTH_SHORT).show();
                            askPin();
                        }
                    }
                })
                .setNegativeButton(L.t("Chiqish"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        finish();
                    }
                })
                .show();
    }

    private void openSettings() {
        Prefs.authOk();
        startActivity(new Intent(this, SettingsActivity.class));
        finish();
    }
}
