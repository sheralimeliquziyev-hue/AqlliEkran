package uz.aqlliekran;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.Calendar;

/**
 * Fonda ishlaydigan nazorat xizmati (Maxsus imkoniyatlar orqali yoqiladi).
 * Har soniyada ekrandagi ilovani tekshiradi, tanlangan ilovalardagi vaqtni sanaydi
 * va vaqt tugasa savollar ekranini ochadi.
 */
public class GuardService extends AccessibilityService {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Prefs prefs;
    private PowerManager power;
    private String lastEventPkg;
    private long lastLockLaunch;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            try {
                tick();
            } catch (Exception ignored) {
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        prefs = new Prefs(this);
        power = (PowerManager) getSystemService(POWER_SERVICE);
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            lastEventPkg = event.getPackageName().toString();
        }
        if (prefs == null) return;
        String pkg = currentPackage();
        if (pkg != null && prefs.locked() && prefs.targets().contains(pkg)
                && prefs.isActive(Calendar.getInstance())) {
            showLock();
        }
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }

    private String currentPackage() {
        try {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null) {
                CharSequence p = root.getPackageName();
                if (p != null) return p.toString();
            }
        } catch (Exception ignored) {
        }
        return lastEventPkg;
    }

    private void tick() {
        if (prefs == null) return;
        if (power != null && !power.isInteractive()) return;   // ekran o'chiq

        Calendar now = Calendar.getInstance();
        prefs.rollPeriod(now);

        String pkg = currentPackage();
        if (pkg == null || pkg.equals(getPackageName())) return;
        if (!prefs.targets().contains(pkg)) return;
        if (!prefs.isActive(now)) return;

        if (prefs.locked()) {
            showLock();
            return;
        }

        int rem = prefs.remainingSec() - 1;
        prefs.setRemainingSec(Math.max(rem, 0));
        if (rem == 60) {
            L.init(this);
            Toast.makeText(this, L.t("⏰ 1 daqiqa qoldi!"), Toast.LENGTH_LONG).show();
        }
        if (rem <= 0) {
            prefs.setLocked(true);
            showLock();
        }
    }

    private void showLock() {
        long t = SystemClock.elapsedRealtime();
        if (t - lastLockLaunch < 1500) return;
        lastLockLaunch = t;

        performGlobalAction(GLOBAL_ACTION_HOME);
        final Intent i = new Intent(this, LockActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    startActivity(i);
                } catch (Exception ignored) {
                }
            }
        }, 250);
    }
}
