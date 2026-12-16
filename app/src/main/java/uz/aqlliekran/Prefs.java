package uz.aqlliekran;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Barcha sozlamalar va holat (qolgan vaqt, qulf) shu yerda saqlanadi. */
public class Prefs {

    private final SharedPreferences sp;

    public Prefs(Context c) {
        sp = c.getApplicationContext().getSharedPreferences("aqlli_ekran", Context.MODE_PRIVATE);
    }

    // ---------------- PIN kiritilgan seans (10 daqiqa)
    private static long authUntil = 0;
    public static void authOk() { authUntil = android.os.SystemClock.elapsedRealtime() + 10 * 60 * 1000L; }
    public static boolean authValid() {
        if (android.os.SystemClock.elapsedRealtime() < authUntil) { authOk(); return true; }
        return false;
    }

    // ---------------- PIN
    public String pin() { return sp.getString("pin", ""); }
    public void setPin(String p) { sp.edit().putString("pin", p).apply(); }

    // ---------------- ilovalar
    public Set<String> targets() {
        return new HashSet<>(sp.getStringSet("targets", new HashSet<String>()));
    }
    public void setTargets(Set<String> s) {
        sp.edit().putStringSet("targets", new HashSet<>(s)).apply();
    }
    public boolean targetsChosen() { return sp.getBoolean("targetsChosen", false); }
    public void setTargetsChosen() { sp.edit().putBoolean("targetsChosen", true).apply(); }

    // ---------------- jadval va qoidalar
    public int startMin() { return sp.getInt("startMin", 18 * 60); }
    public int endMin() { return sp.getInt("endMin", 6 * 60); }
    public boolean weekendAllDay() { return sp.getBoolean("weekend", true); }
    public int freeMin() { return sp.getInt("freeMin", 10); }
    public int bonusMin() { return sp.getInt("bonusMin", 15); }
    public int qCount() { return sp.getInt("qCount", 20); }
    public int passPct() { return sp.getInt("passPct", 90); }
    public int level() { return sp.getInt("level", 2); }
    public boolean levelChosen() { return sp.getBoolean("levelChosen", false); }
    public void setLevel(int lv) { sp.edit().putInt("level", lv).putBoolean("levelChosen", true).apply(); }
    public boolean useMath() { return sp.getBoolean("useMath", true); }
    public boolean useLogic() { return sp.getBoolean("useLogic", true); }
    public boolean useRus() { return sp.getBoolean("useRus", true); }
    public boolean cyr() { return sp.getBoolean("cyr", true); }

    public void putInt(String k, int v) { sp.edit().putInt(k, v).apply(); }
    public void putBool(String k, boolean v) { sp.edit().putBoolean(k, v).apply(); }
    public void putString(String k, String v) { sp.edit().putString(k, v).apply(); }

    // ---------------- holat
    public boolean locked() { return sp.getBoolean("locked", false); }
    public void setLocked(boolean v) { sp.edit().putBoolean("locked", v).apply(); }
    public int remainingSec() { return sp.getInt("remain", freeMin() * 60); }
    public void setRemainingSec(int v) { sp.edit().putInt("remain", v).apply(); }

    /** Savollarga to'g'ri javob berilgandan keyin qo'shimcha vaqt. */
    public void grantBonus() {
        sp.edit().putBoolean("locked", false).putInt("remain", bonusMin() * 60).apply();
    }

    /** Bepul vaqtni boshidan boshlash. */
    public void resetPeriod() {
        sp.edit().putBoolean("locked", false).putInt("remain", freeMin() * 60).apply();
    }

    private static boolean isWeekend(Calendar c) {
        int d = c.get(Calendar.DAY_OF_WEEK);
        return d == Calendar.SATURDAY || d == Calendar.SUNDAY;
    }

    /** Hozir nazorat vaqti (masalan 18:00 dan keyin yoki dam olish kuni)mi? */
    public boolean isActive(Calendar c) {
        if (weekendAllDay() && isWeekend(c)) return true;
        int m = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        int s = startMin(), e = endMin();
        if (s == e) return true;              // kun bo'yi
        if (s < e) return m >= s && m < e;     // masalan 14:00–21:00
        return m >= s || m < e;                // masalan 18:00–06:00 (tun orqali)
    }

    private String periodKey(Calendar c) {
        Calendar k = (Calendar) c.clone();
        boolean weekendDay = weekendAllDay() && isWeekend(c);
        int m = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        if (!weekendDay && startMin() > endMin() && m < endMin()) {
            k.add(Calendar.DAY_OF_YEAR, -1);   // tungi qism kechagi davrga tegishli
        }
        return String.format(Locale.US, "%04d-%02d-%02d",
                k.get(Calendar.YEAR), k.get(Calendar.MONTH) + 1, k.get(Calendar.DAY_OF_MONTH));
    }

    /** Yangi davr (yangi kun) boshlansa, bepul vaqt qayta beriladi. */
    public void rollPeriod(Calendar c) {
        if (!isActive(c)) return;
        String key = periodKey(c);
        if (!key.equals(sp.getString("period", ""))) {
            sp.edit().putString("period", key)
                    .putInt("remain", freeMin() * 60)
                    .putBoolean("locked", false)
                    .apply();
        }
    }

    public static String fmtTime(int min) {
        return String.format(Locale.US, "%02d:%02d", min / 60, min % 60);
    }
}
