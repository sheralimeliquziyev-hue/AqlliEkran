package uz.aqlliekran;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Random;

/** Vaqt tugaganda chiqadigan qulf ekrani: savollar beriladi. */
public class LockActivity extends Activity {

    private Prefs prefs;
    private LinearLayout root;
    private List<Question> questions;
    private int index;
    private int correctCount;
    private boolean busy;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        L.init(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.LIGHT);
        root = Ui.column(this, 18);
        scroll.addView(root);
        setContentView(scroll);

        startQuiz();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (questions == null) startQuiz();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!prefs.locked()) finish();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        // Orqaga tugmasi ishlamaydi — avval savollarga javob berish kerak.
        Toast.makeText(this, L.t("Avval savollarga javob ber 🙂"), Toast.LENGTH_SHORT).show();
    }

    private void startQuiz() {
        questions = QuestionGenerator.generate(prefs.useMath(), prefs.useLogic(), prefs.useRus(),
                prefs.level(), prefs.qCount(), new Random());
        index = 0;
        correctCount = 0;
        busy = false;
        showQuestion();
    }

    private void showQuestion() {
        root.removeAllViews();
        final Question q = questions.get(index);

        root.addView(Ui.center(Ui.text(this, "⏰ O'yin vaqti tugadi!", 22, true, Ui.BLUE)));
        root.addView(Ui.center(Ui.text(this,
                "Yana o'ynash uchun savollarga javob ber.\nKamida " + prefs.passPct()
                        + "% to'g'ri bo'lsa, " + prefs.bonusMin() + " daqiqa beriladi.",
                15, false, Ui.GRAY)));

        root.addView(Ui.center(Ui.text(this,
                "Savol " + (index + 1) + " / " + questions.size() + "     ✅ " + correctCount,
                16, true, Color.DKGRAY)));

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(questions.size());
        bar.setProgress(index);
        root.addView(bar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 12)));

        root.addView(Ui.center(Ui.text(this, q.title, 20, true, Color.BLACK)));

        float bigSize = q.big.length() > 40 ? 20 : (q.big.length() > 22 ? 26 : 40);
        TextView big = Ui.center(Ui.text(this, q.big, bigSize, true, Color.BLACK));
        big.setBackground(Ui.round(this, Color.WHITE));
        big.setPadding(Ui.dp(this, 12), Ui.dp(this, 18), Ui.dp(this, 12), Ui.dp(this, 18));
        root.addView(big);

        final Button[] buttons = new Button[q.options.length];
        LinearLayout row = null;
        for (int i = 0; i < q.options.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                root.addView(row);
            }
            int len = q.options[i].length();
            Button b = Ui.button(this, q.options[i], Ui.OPTION, len <= 9 ? 26 : (len <= 16 ? 20 : 16));
            b.setMinHeight(Ui.dp(this, 76));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
            final int chosen = i;
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    answer(q, chosen, buttons);
                }
            });
            buttons[i] = b;
            row.addView(b, lp);
        }

        addParentButton();
    }

    private void answer(Question q, int chosen, Button[] buttons) {
        if (busy) return;
        busy = true;
        boolean ok = chosen == q.correct;
        if (ok) correctCount++;
        buttons[chosen].setBackground(Ui.round(this, ok ? Ui.GREEN : Ui.RED));
        buttons[q.correct].setBackground(Ui.round(this, Ui.GREEN));
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                busy = false;
                index++;
                if (index >= questions.size()) showResult();
                else showQuestion();
            }
        }, ok ? 500 : 1300);
    }

    private void showResult() {
        root.removeAllViews();
        int total = questions.size();
        int pct = total == 0 ? 0 : correctCount * 100 / total;
        boolean passed = correctCount * 100 >= prefs.passPct() * total;

        root.addView(Ui.center(Ui.text(this, passed ? "🎉" : "💪", 72, false, Color.BLACK)));
        root.addView(Ui.center(Ui.text(this,
                correctCount + " / " + total + "  (" + pct + "%)", 30, true, passed ? Ui.GREEN : Ui.ORANGE)));

        if (passed) {
            prefs.grantBonus();
            root.addView(Ui.center(Ui.text(this,
                    "Barakalla! Senga " + prefs.bonusMin() + " daqiqa berildi.", 20, true, Color.BLACK)));
            Button go = Ui.button(this, "Davom etish ▶", Ui.GREEN, 22);
            go.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
            root.addView(go);
        } else {
            root.addView(Ui.center(Ui.text(this,
                    "Yana bir bor urinib ko'r!\nKamida " + prefs.passPct() + "% kerak.",
                    20, true, Color.BLACK)));
            Button again = Ui.button(this, "🔄 Yangi savollar bilan qaytadan", Ui.BLUE, 20);
            again.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startQuiz();
                }
            });
            root.addView(again);
        }
        addParentButton();
    }

    private void addParentButton() {
        TextView parent = Ui.text(this, "👨‍👩‍👧 Ota-ona", 14, false, Ui.GRAY);
        parent.setGravity(Gravity.END);
        parent.setPadding(0, Ui.dp(this, 24), 0, 0);
        parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askParentPin();
            }
        });
        root.addView(parent);
    }

    private void askParentPin() {
        final EditText pin = Ui.pinField(this, "PIN kod");
        new AlertDialog.Builder(this)
                .setTitle(L.t("Ota-ona: qulfni ochish"))
                .setView(pin)
                .setPositiveButton(L.t("Ochish"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (pin.getText().toString().equals(prefs.pin()) && !prefs.pin().isEmpty()) {
                            prefs.grantBonus();
                            Toast.makeText(LockActivity.this,
                                    L.t(prefs.bonusMin() + " daqiqa ruxsat berildi"), Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(LockActivity.this, L.t("PIN noto'g'ri"), Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton(L.t("Bekor"), null)
                .show();
    }
}
