package uz.aqlliekran;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Savollar: matematika, mantiq va rus tili. 5 ta daraja (bolaning yoshi/sinfi):
 * 1 — 5–6 yosh, 2 — 1-sinf, 3 — 2-sinf, 4 — 3-sinf, 5 — 4-sinf.
 * Har safar tasodifiy yaratiladi, shuning uchun savollar har xil bo'ladi.
 * Matnlar o'zbek lotinida; kirill tanlansa ekranda avtomatik o'giriladi.
 */
public class QuestionGenerator {

    public static final String[] LEVEL_NAMES = {
            "5–6 yosh (maktabgacha)",
            "7 yosh (1-sinf)",
            "8 yosh (2-sinf)",
            "9 yosh (3-sinf)",
            "10–11 yosh (4-sinf)",
    };

    public static final String[] LEVEL_HINTS = {
            "10 gacha sonlar, sanash, ranglar",
            "20 gacha qo'shish va ayirish",
            "100 gacha qo'shish va ayirish, ko'paytirishga kirish",
            "Ko'paytirish jadvali, bo'lish, 1000 gacha sonlar",
            "Katta sonlar, kasrlar, perimetr, tezlik",
    };

    private final Random r;
    private final int level;

    public QuestionGenerator(Random r, int level) {
        this.r = r;
        this.level = Math.max(1, Math.min(5, level));
    }

    public static List<Question> generate(boolean math, boolean logic, boolean rus,
                                          int level, int count, Random r) {
        if (!math && !logic && !rus) math = true;
        QuestionGenerator g = new QuestionGenerator(r, level);
        double wm = math ? 0.45 : 0, wl = logic ? 0.25 : 0, wr = rus ? 0.30 : 0;
        double sum = wm + wl + wr;
        List<Question> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int guard = 0;
        while (out.size() < count && guard < count * 80) {
            guard++;
            double x = r.nextDouble() * sum;
            Question q = x < wm ? g.math() : (x < wm + wl ? g.logic() : g.russian());
            String key = q.title + "|" + q.big + "|" + q.options[q.correct];
            if (seen.add(key)) out.add(q);
        }
        return out;
    }

    // ================================================================== yordamchilar

    private int rnd(int a, int b) {
        return a + r.nextInt(b - a + 1);
    }

    private String pick(String[] arr) {
        return arr[r.nextInt(arr.length)];
    }

    private String[] pickRow(String[][] arr) {
        return arr[r.nextInt(arr.length)];
    }

    /** Raqamli javob uchun 4 ta yaqin variant (katta sonlarda ±10, ±100 xatolar ham). */
    private Question numQ(String title, String big, int ans) {
        int[] offs = ans >= 100 ? new int[]{1, -1, 2, -2, 10, -10, 100, -100}
                : ans >= 20 ? new int[]{1, -1, 2, -2, 10, -10}
                : new int[]{1, -1, 2, -2, 3, -3};
        Set<Integer> opts = new LinkedHashSet<>();
        opts.add(ans);
        int tries = 0;
        while (opts.size() < 4 && tries < 200) {
            tries++;
            int v = ans + offs[r.nextInt(offs.length)];
            if (v >= 0) opts.add(v);
        }
        int v = ans + 1;
        while (opts.size() < 4) opts.add(v++);
        List<Integer> l = new ArrayList<>(opts);
        Collections.shuffle(l, r);
        String[] s = new String[l.size()];
        for (int i = 0; i < s.length; i++) s[i] = String.valueOf(l.get(i));
        return new Question(title, big, s, l.indexOf(ans));
    }

    /** To'g'ri javob + ro'yxatdan tasodifiy 3 ta noto'g'ri javob. */
    private Question choiceQ(String title, String big, String ans, List<String> pool) {
        List<String> l = new ArrayList<>();
        l.add(ans);
        List<String> p = new ArrayList<>(pool);
        Collections.shuffle(p, r);
        for (String s : p) {
            if (l.size() >= 4) break;
            if (!l.contains(s)) l.add(s);
        }
        Collections.shuffle(l, r);
        return new Question(title, big, l.toArray(new String[0]), l.indexOf(ans));
    }

    /** Variantlar aniq berilgan savol (tartibi aralashtiriladi). */
    private Question fixedQ(String title, String big, String ans, String... wrong) {
        List<String> l = new ArrayList<>();
        l.add(ans);
        for (String w : wrong) if (!l.contains(w)) l.add(w);
        Collections.shuffle(l, r);
        return new Question(title, big, l.toArray(new String[0]), l.indexOf(ans));
    }

    private Question compareQ(String left, int lv, String right, int rv) {
        String[] opts = {">", "<", "="};
        int c = lv > rv ? 0 : (lv < rv ? 1 : 2);
        return new Question("Qaysi belgi to'g'ri?", left + "  ⬜  " + right, opts, c);
    }

    private static List<String> column(String[][] rows, int col) {
        List<String> l = new ArrayList<>();
        for (String[] row : rows) l.add(row[col]);
        return l;
    }

    // ================================================================== MATEMATIKA

    private static final String[] NAMES = {"Ali", "Laylo", "Sardor", "Madina", "Bobur", "Zarina",
            "Jasur", "Nilufar", "Aziz", "Malika", "Doniyor", "Sevara"};
    private static final String[] ITEMS = {"olma", "nok", "konfet", "qalam", "shar", "daftar",
            "yong'oq", "gul", "mashinacha", "kitob"};

    Question math() {
        switch (level) {
            case 1: return math1();
            case 2: return math2();
            case 3: return math3();
            case 4: return math4();
            default: return math5();
        }
    }

    private Question math1() {
        switch (r.nextInt(6)) {
            case 0: {
                int a = rnd(1, 5), b = rnd(1, 5);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 1: {
                int a = rnd(2, 10), b = rnd(1, a - 1);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 2: {
                int a = rnd(0, 10), b = r.nextInt(5) == 0 ? a : rnd(0, 10);
                return compareQ(String.valueOf(a), a, String.valueOf(b), b);
            }
            case 3: {
                int n = rnd(1, 9);
                return numQ("Javobni top:", n + " dan keyin qaysi son keladi?", n + 1);
            }
            case 4: {
                int n = rnd(2, 10);
                return numQ("Javobni top:", n + " dan oldin qaysi son keladi?", n - 1);
            }
            default: {
                String n = pick(NAMES), it = pick(ITEMS);
                int a = rnd(1, 5), b = rnd(1, 4);
                return numQ("Masala:", n + " " + a + " ta " + it + " oldi. Yana " + b + " ta "
                        + it + " oldi. Jami nechta?", a + b);
            }
        }
    }

    private Question math2() {
        switch (r.nextInt(9)) {
            case 0: {
                int a = rnd(1, 9), b = rnd(1, 10 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 1: {
                int a = rnd(2, 15), b = rnd(1, 20 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 2: {
                int a = rnd(5, 20), b = rnd(1, a - 1);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 3: {
                int c = rnd(5, 20), a = rnd(1, c - 1);
                return numQ("Qaysi son yetishmayapti?", a + " + ? = " + c, c - a);
            }
            case 4: {
                int a = rnd(6, 20), c = rnd(1, a - 1);
                return numQ("Qaysi son yetishmayapti?", a + " − ? = " + c, a - c);
            }
            case 5: {
                int a = rnd(0, 20), b = r.nextInt(5) == 0 ? a : rnd(0, 20);
                return compareQ(String.valueOf(a), a, String.valueOf(b), b);
            }
            case 6: {
                String n = pick(NAMES), it = pick(ITEMS);
                int a = rnd(2, 9), b = rnd(1, 9);
                return numQ("Masala:", n + " " + a + " ta " + it + " oldi. Keyin yana " + b
                        + " ta " + it + " oldi. " + n + " jami nechta " + it + " oldi?", a + b);
            }
            case 7: {
                String n = pick(NAMES), it = pick(ITEMS);
                int a = rnd(5, 15), b = rnd(1, a - 1);
                return numQ("Masala:", "Stolda " + a + " ta " + it + " bor edi. " + n + " " + b
                        + " tasini oldi. Stolda nechta " + it + " qoldi?", a - b);
            }
            default: {
                int t = r.nextInt(3);
                if (t == 0) {
                    int n = rnd(1, 19);
                    return numQ("Javobni top:", n + " dan keyin qaysi son keladi?", n + 1);
                } else if (t == 1) {
                    int n = rnd(1, 20);
                    return numQ("Javobni top:", n + " dan oldin qaysi son keladi?", n - 1);
                } else {
                    int u = rnd(0, 9);
                    return numQ("Javobni top:", "1 ta o'nlik va " + u + " ta birlik — bu qaysi son?", 10 + u);
                }
            }
        }
    }

    private Question math3() {
        switch (r.nextInt(9)) {
            case 0: {
                int a = rnd(1, 8) * 10, b = rnd(1, 10 - a / 10) * 10;
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 1: {
                int a = rnd(11, 89), b = rnd(2, 9);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 2: {
                int a = rnd(10, 80), b = rnd(10, 100 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 3: {
                int a = rnd(20, 99), b = rnd(5, a - 5);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 4: {
                int c = rnd(20, 100), a = rnd(5, c - 5);
                return numQ("Qaysi son yetishmayapti?", a + " + ? = " + c, c - a);
            }
            case 5: {
                int a = rnd(10, 60), b = rnd(5, 40);
                int c = r.nextInt(4) == 0 ? a + b : rnd(20, 100);
                return compareQ(a + " + " + b, a + b, String.valueOf(c), c);
            }
            case 6: {
                int a = rnd(2, 5), b = rnd(1, 10);
                return numQ("Hisobla:", a + " × " + b + " = ?", a * b);
            }
            case 7: {
                int t = r.nextInt(3);
                String n = pick(NAMES), it = pick(ITEMS);
                if (t == 0) {
                    int a = rnd(10, 50), b = rnd(5, 40);
                    return numQ("Masala:", n + "da " + a + " ta " + it + " bor edi. Unga yana " + b
                            + " ta berishdi. Endi nechta " + it + " bor?", a + b);
                } else if (t == 1) {
                    int a = rnd(30, 90), b = rnd(5, a - 5);
                    return numQ("Masala:", "Do'konda " + a + " ta " + it + " bor edi. " + b
                            + " tasi sotildi. Nechta " + it + " qoldi?", a - b);
                } else {
                    int k = rnd(2, 5), m = rnd(2, 5);
                    return numQ("Masala:", "Bitta qutida " + k + " ta " + it + " bor. " + m
                            + " ta qutida nechta " + it + " bor?", k * m);
                }
            }
            default: {
                if (r.nextBoolean()) {
                    int t = rnd(1, 9), u = rnd(0, 9);
                    return numQ("Javobni top:", t + " ta o'nlik va " + u + " ta birlik — bu qaysi son?", 10 * t + u);
                } else {
                    int n = rnd(11, 99);
                    return numQ("Javobni top:", n + " sonida nechta o'nlik bor?", n / 10);
                }
            }
        }
    }

    private Question math4() {
        switch (r.nextInt(9)) {
            case 0: {
                int a = rnd(2, 10), b = rnd(2, 10);
                return numQ("Hisobla:", a + " × " + b + " = ?", a * b);
            }
            case 1: {
                int b = rnd(2, 10), q = rnd(2, 10);
                return numQ("Hisobla:", (b * q) + " ÷ " + b + " = ?", q);
            }
            case 2: {
                int a = rnd(100, 800), b = rnd(10, 999 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 3: {
                int a = rnd(200, 999), b = rnd(10, a - 100);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 4: {
                int a = rnd(1, 20), b = rnd(2, 9), c = rnd(2, 9);
                if (r.nextBoolean()) {
                    return numQ("Hisobla (amallar tartibiga e'tibor ber):", a + " + " + b + " × " + c + " = ?", a + b * c);
                } else {
                    int a2 = rnd(1, 10);
                    return numQ("Hisobla (amallar tartibiga e'tibor ber):", "(" + a2 + " + " + b + ") × " + c + " = ?", (a2 + b) * c);
                }
            }
            case 5: {
                int a = rnd(2, 10), x = rnd(2, 10);
                return numQ("Qaysi son yetishmayapti?", a + " × ? = " + (a * x), x);
            }
            case 6: {
                if (r.nextBoolean()) {
                    int per = rnd(2, 9), kids = rnd(2, 9);
                    return numQ("Masala:", (per * kids) + " ta olmani " + kids
                            + " ta bolaga teng bo'lishdi. Har biriga nechta olma tegdi?", per);
                } else {
                    String n = pick(NAMES);
                    int p = rnd(3, 12), d = rnd(2, 7);
                    return numQ("Masala:", n + " har kuni " + p + " bet kitob o'qiydi. " + d
                            + " kunda necha bet o'qiydi?", p * d);
                }
            }
            case 7: {
                int a = rnd(2, 9), b = rnd(2, 9);
                int c = r.nextInt(4) == 0 ? a * b : rnd(10, 90);
                return compareQ(a + " × " + b, a * b, String.valueOf(c), c);
            }
            default: {
                int t = r.nextInt(4);
                if (t == 0) {
                    int n = rnd(2, 9);
                    return numQ("Javobni top:", n + " m = ? sm", n * 100);
                } else if (t == 1) {
                    int n = rnd(2, 9);
                    return numQ("Javobni top:", n + " dm = ? sm", n * 10);
                } else if (t == 2) {
                    int n = rnd(1, 5);
                    return numQ("Javobni top:", n + " soat = ? daqiqa", n * 60);
                } else {
                    int n = rnd(2, 9);
                    return numQ("Javobni top:", n + " kg = ? g", n * 1000);
                }
            }
        }
    }

    private Question math5() {
        switch (r.nextInt(9)) {
            case 0: {
                int a = rnd(12, 99), b = rnd(2, 9);
                return numQ("Hisobla:", a + " × " + b + " = ?", a * b);
            }
            case 1: {
                int b = rnd(2, 9), q = rnd(11, 99);
                return numQ("Hisobla:", (b * q) + " ÷ " + b + " = ?", q);
            }
            case 2: {
                int a = rnd(1000, 8000), b = rnd(100, 9999 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 3: {
                int a = rnd(2000, 9999), b = rnd(100, a - 500);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 4: {
                if (r.nextBoolean()) {
                    int a = rnd(10, 50), b = rnd(10, 50), c = rnd(2, 5), d = rnd(1, 20);
                    return numQ("Hisobla (amallar tartibiga e'tibor ber):",
                            "(" + a + " + " + b + ") × " + c + " − " + d + " = ?", (a + b) * c - d);
                } else {
                    int a = rnd(2, 9), b = rnd(2, 9), c = rnd(2, 9), d = rnd(2, 9);
                    if (a * b < c * d) {
                        int t1 = a, t2 = b;
                        a = c; b = d; c = t1; d = t2;
                    }
                    return numQ("Hisobla (amallar tartibiga e'tibor ber):",
                            a + " × " + b + " − " + c + " × " + d + " = ?", a * b - c * d);
                }
            }
            case 5: {
                int[] ds = {2, 3, 4, 5, 10};
                int d = ds[r.nextInt(ds.length)], q = rnd(2, 20);
                return numQ("Javobni top:", (d * q) + " ning 1/" + d + " qismi nechaga teng?", q);
            }
            case 6: {
                int a = rnd(2, 15), b = rnd(2, 15);
                if (r.nextBoolean()) {
                    return numQ("Masala:", "To'rtburchakning bo'yi " + a + " sm, eni " + b
                            + " sm. Uning perimetri necha sm?", 2 * (a + b));
                } else {
                    return numQ("Masala:", "To'rtburchakning bo'yi " + a + " sm, eni " + b
                            + " sm. Uning yuzi necha kvadrat sm?", a * b);
                }
            }
            case 7: {
                int[] vs = {40, 50, 60, 70, 80, 90};
                int v = vs[r.nextInt(vs.length)], t = rnd(2, 5);
                if (r.nextBoolean()) {
                    return numQ("Masala:", "Mashina soatiga " + v + " km yuradi. " + t
                            + " soatda necha km yuradi?", v * t);
                } else {
                    return numQ("Masala:", "Mashina " + (v * t) + " km yo'lni soatiga " + v
                            + " km tezlikda bosib o'tdi. Necha soat yurdi?", t);
                }
            }
            default: {
                if (r.nextBoolean()) {
                    int[] ms = {10, 15, 20, 30, 40, 45, 50};
                    int h = rnd(1, 3), m = ms[r.nextInt(ms.length)];
                    return numQ("Javobni top:", h + " soat " + m + " daqiqa = ? daqiqa", 60 * h + m);
                } else {
                    int n = rnd(2, 5);
                    return numQ("Javobni top:", n + " kun = ? soat", 24 * n);
                }
            }
        }
    }

    // ================================================================== MANTIQ

    private static final String[] FRUITS = {"🍎", "🍐", "🍌", "🍇", "🍉", "🍒", "🍋", "🍓"};
    private static final String[] ANIMALS = {"🐶", "🐱", "🐰", "🐻", "🦊", "🐯", "🐮", "🐷"};
    private static final String[] VEHICLES = {"🚗", "🚌", "🚂", "✈️", "🚲", "🚀", "🚜"};
    private static final String[] CLOTHES = {"👕", "👖", "🧢", "👟", "🧦", "🧤"};
    private static final String[][] GROUPS = {FRUITS, ANIMALS, VEHICLES, CLOTHES};
    private static final String[] SYMBOLS = {"🔴", "🔵", "🟢", "🟡", "⭐", "🔺", "🟣", "❤️"};
    private static final String[] DAYS_UZ = {"Dushanba", "Seshanba", "Chorshanba", "Payshanba",
            "Juma", "Shanba", "Yakshanba"};

    private static final String[][] FACTS_NUM = {
            {"Haftada nechta kun bor?", "7"},
            {"Bir yilda nechta oy bor?", "12"},
            {"Uchburchakning nechta burchagi bor?", "3"},
            {"Kvadratning nechta tomoni bor?", "4"},
            {"Bir qo'lda nechta barmoq bor?", "5"},
            {"Ikki qo'lda nechta barmoq bor?", "10"},
            {"Mushukning nechta oyog'i bor?", "4"},
            {"Tovuqning nechta oyog'i bor?", "2"},
            {"Bir yilda nechta fasl bor?", "4"},
            {"Ikki mushukning nechta oyog'i bor?", "8"},
    };

    private static final String[][] FACTS_NUM_HARD = {
            {"Bir soatda necha daqiqa bor?", "60"},
            {"Bir daqiqada necha soniya bor?", "60"},
            {"Bir sutkada necha soat bor?", "24"},
            {"1 metrda necha santimetr bor?", "100"},
            {"O'rgimchakning nechta oyog'i bor?", "8"},
            {"Beshburchakning nechta burchagi bor?", "5"},
            {"1 kilogrammda necha gramm bor?", "1000"},
            {"Ikki haftada necha kun bor?", "14"},
            {"Uchta uchburchakning jami nechta burchagi bor?", "9"},
            {"Uchta tovuq va ikkita it — jami nechta oyoq?", "14"},
            {"Bir yilda necha kun bor (kabisa bo'lmagan yil)?", "365"},
    };

    private static final String[][] FACTS_TEXT = {
            {"Qaysi fasl eng sovuq?", "Qish", "Yoz", "Bahor", "Kuz"},
            {"Quyosh qachon chiqadi?", "Ertalab", "Kechasi", "Kechqurun", "Tushda"},
            {"Qaysi hayvon suvda yashaydi?", "🐟 Baliq", "🐄 Sigir", "🐔 Tovuq", "🐶 It"},
            {"Qaysi biri meva?", "🍎 Olma", "🥕 Sabzi", "🥔 Kartoshka", "🧅 Piyoz"},
            {"Qaysi biri sabzavot?", "🥕 Sabzi", "🍌 Banan", "🍇 Uzum", "🍒 Gilos"},
            {"Qor qaysi faslda yog'adi?", "Qish", "Yoz", "Bahor", "Kuz"},
            {"Qaysi biri uchadi?", "🐦 Qush", "🐟 Baliq", "🐢 Toshbaqa", "🐄 Sigir"},
            {"Qaysi biri eng katta?", "🐘 Fil", "🐭 Sichqon", "🐱 Mushuk", "🐰 Quyon"},
            {"Qaysi biri eng kichik?", "🐜 Chumoli", "🐶 It", "🐴 Ot", "🐻 Ayiq"},
    };

    Question logic() {
        switch (r.nextInt(8)) {
            case 0: return countQ();
            case 1: return sequenceQ();
            case 2: return patternQ();
            case 3: return oddOneQ();
            case 4: return extremeQ();
            case 5: return heightQ();
            case 6: return factQ();
            default: return level >= 3 ? ageQ() : patternQ();
        }
    }

    private Question countQ() {
        String e = pick(r.nextBoolean() ? FRUITS : ANIMALS);
        if (level <= 2) {
            int n = level == 1 ? rnd(2, 7) : rnd(3, 10);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                if (i > 0) sb.append(i % 5 == 0 ? "\n" : " ");
                sb.append(e);
            }
            return numQ("Nechta " + e + " bor? Sana:", sb.toString(), n);
        }
        int rows = rnd(2, level >= 4 ? 5 : 4), cols = rnd(3, 6);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            if (i > 0) sb.append("\n");
            for (int j = 0; j < cols; j++) sb.append(e);
        }
        return numQ("Nechta " + e + " bor? (qatorlarga qarab tez hisobla)", sb.toString(), rows * cols);
    }

    private String joinSeq(int[] t) {
        StringBuilder sb = new StringBuilder();
        for (int v : t) sb.append(v).append(", ");
        return sb.append("?").toString();
    }

    private Question sequenceQ() {
        String title = "Keyingi son qaysi?";
        if (level == 1) {
            int s = rnd(1, 5);
            return numQ(title, joinSeq(new int[]{s, s + 1, s + 2, s + 3}), s + 4);
        }
        if (level == 2) {
            int[] steps = {1, 2, 5, 10};
            int step = steps[r.nextInt(steps.length)];
            boolean down = r.nextInt(3) == 0;
            int start = down ? rnd(4 * step, 4 * step + 10) : rnd(0, 10);
            int[] t = new int[4];
            for (int i = 0; i < 4; i++) t[i] = down ? start - i * step : start + i * step;
            return numQ(title, joinSeq(t), down ? start - 4 * step : start + 4 * step);
        }
        if (level == 3) {
            int[] steps = {2, 3, 4, 5, 10};
            int step = steps[r.nextInt(steps.length)];
            boolean down = r.nextInt(3) == 0;
            int start = down ? rnd(4 * step + 5, 4 * step + 40) : rnd(0, 30);
            int[] t = new int[4];
            for (int i = 0; i < 4; i++) t[i] = down ? start - i * step : start + i * step;
            return numQ(title, joinSeq(t), down ? start - 4 * step : start + 4 * step);
        }
        int kind = r.nextInt(level == 4 ? 3 : 5);
        if (kind == 0) { // ko'paytirib borish
            int mul = level == 4 ? 2 : rnd(2, 3), s = rnd(1, 5);
            int[] t = new int[4];
            t[0] = s;
            for (int i = 1; i < 4; i++) t[i] = t[i - 1] * mul;
            return numQ(title, joinSeq(t), t[3] * mul);
        } else if (kind == 1) { // katta qadam
            int step = rnd(3, 9) * (level == 4 ? 1 : rnd(1, 3));
            int s = rnd(1, 50);
            return numQ(title, joinSeq(new int[]{s, s + step, s + 2 * step, s + 3 * step}), s + 4 * step);
        } else if (kind == 2) { // kamayib borish
            int step = rnd(3, 12), s = rnd(5 * step, 5 * step + 50);
            return numQ(title, joinSeq(new int[]{s, s - step, s - 2 * step, s - 3 * step}), s - 4 * step);
        } else if (kind == 3) { // kvadratlar
            int k = rnd(1, 5);
            return numQ(title, joinSeq(new int[]{k * k, (k + 1) * (k + 1), (k + 2) * (k + 2), (k + 3) * (k + 3)}),
                    (k + 4) * (k + 4));
        } else { // navbatma-navbat +a, +b
            int a = rnd(1, 5), b = rnd(6, 10), s = rnd(1, 20);
            int[] t = new int[5];
            t[0] = s;
            for (int i = 1; i < 5; i++) t[i] = t[i - 1] + (i % 2 == 1 ? a : b);
            return numQ(title, joinSeq(t), t[4] + a);
        }
    }

    private Question patternQ() {
        List<String> s = new ArrayList<>(Arrays.asList(SYMBOLS));
        Collections.shuffle(s, r);
        String a = s.get(0), b = s.get(1), c = s.get(2), d = s.get(3);
        String[][] easy = {{a, b}, {a, b, c}, {a, a, b}, {a, b, b}};
        String[][] hard = {{a, b, c, d}, {a, a, b, b}, {a, b, c, b}, {a, a, b, c}, {a, b, b, c, c}};
        String[] p = level >= 3 && r.nextBoolean() ? hard[r.nextInt(hard.length)] : easy[r.nextInt(easy.length)];
        int shown = p.length * 2 + r.nextInt(p.length);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < shown; i++) sb.append(p[i % p.length]);
        sb.append("❓");
        String ans = p[shown % p.length];
        return choiceQ("Keyingi qaysi bo'ladi?", sb.toString(), ans, Arrays.asList(a, b, c, d, s.get(4)));
    }

    private Question oddOneQ() {
        if (level >= 3 && r.nextBoolean()) {
            int max = level == 3 ? 50 : 100;
            boolean evensMain = r.nextBoolean();
            Set<Integer> set = new LinkedHashSet<>();
            while (set.size() < 3) {
                int v = rnd(1, max / 2) * 2 - (evensMain ? 0 : 1);
                set.add(v);
            }
            int odd;
            do {
                odd = rnd(1, max / 2) * 2 - (evensMain ? 1 : 0);
            } while (set.contains(odd));
            List<Integer> l = new ArrayList<>(set);
            return fixedQ("Qaysi son ortiqcha? (juft va toq sonlarni o'yla)", "🤔",
                    String.valueOf(odd), String.valueOf(l.get(0)), String.valueOf(l.get(1)), String.valueOf(l.get(2)));
        }
        int gi = r.nextInt(GROUPS.length);
        int go = (gi + 1 + r.nextInt(GROUPS.length - 1)) % GROUPS.length;
        List<String> g1 = new ArrayList<>(Arrays.asList(GROUPS[gi]));
        Collections.shuffle(g1, r);
        String odd = pick(GROUPS[go]);
        return fixedQ("Qaysi biri ortiqcha?", "🤔", odd, g1.get(0), g1.get(1), g1.get(2));
    }

    private Question extremeQ() {
        int lo, hi;
        switch (level) {
            case 1: lo = 0; hi = 10; break;
            case 2: lo = 0; hi = 20; break;
            case 3: lo = 10; hi = 100; break;
            case 4: lo = 100; hi = 999; break;
            default: lo = 1000; hi = 9999; break;
        }
        Set<Integer> set = new LinkedHashSet<>();
        while (set.size() < 4) {
            int v = rnd(lo, hi);
            // katta darajalarda bir-biriga o'xshash sonlar (masalan 352, 325, 532)
            if (level >= 4 && !set.isEmpty() && r.nextBoolean()) {
                int base = set.iterator().next();
                v = base + rnd(-60, 60);
                if (v < lo || v > hi) continue;
            }
            set.add(v);
        }
        List<Integer> l = new ArrayList<>(set);
        boolean big = r.nextBoolean();
        int ans = big ? Collections.max(l) : Collections.min(l);
        String[] opts = new String[4];
        for (int i = 0; i < 4; i++) opts[i] = String.valueOf(l.get(i));
        return new Question(big ? "Eng katta sonni top:" : "Eng kichik sonni top:", "🔢", opts, l.indexOf(ans));
    }

    private Question heightQ() {
        List<String> n = new ArrayList<>(Arrays.asList(NAMES));
        Collections.shuffle(n, r);
        if (level <= 2) {
            String a = n.get(0), b = n.get(1), c = n.get(2);
            String text = a + " " + b + "dan baland.\n" + b + " " + c + "dan baland.";
            return r.nextBoolean() ? fixedQ("Eng baland kim?", text, a, b, c)
                    : fixedQ("Eng past kim?", text, c, a, b);
        }
        // 4 kishi, gaplar aralash tartibda
        String p0 = n.get(0), p1 = n.get(1), p2 = n.get(2), p3 = n.get(3);
        List<String> st = new ArrayList<>(Arrays.asList(
                p0 + " " + p1 + "dan baland.",
                p2 + " " + p1 + "dan past.",
                p2 + " " + p3 + "dan baland."));
        Collections.shuffle(st, r);
        String text = st.get(0) + "\n" + st.get(1) + "\n" + st.get(2);
        return r.nextBoolean() ? fixedQ("Eng baland kim?", text, p0, p1, p2, p3)
                : fixedQ("Eng past kim?", text, p3, p0, p1, p2);
    }

    private Question factQ() {
        if (level >= 3) {
            int t = r.nextInt(3);
            if (t == 0) {
                String[] f = pickRow(FACTS_NUM_HARD);
                if (level == 3 && (f[1].equals("365") || f[1].equals("1000"))) f = FACTS_NUM_HARD[0];
                return numQ("Savol:", f[0], Integer.parseInt(f[1]));
            } else if (t == 1) {
                int d = r.nextInt(7);
                List<String> days = Arrays.asList(DAYS_UZ);
                int k = r.nextInt(level >= 4 ? 3 : 2);
                if (k == 0) {
                    return choiceQ("Savol:", "Bugun " + DAYS_UZ[d].toLowerCase() + ". Ertaga qaysi kun?",
                            DAYS_UZ[(d + 1) % 7], days);
                } else if (k == 1) {
                    return choiceQ("Savol:", "Kecha " + DAYS_UZ[d].toLowerCase() + " edi. Bugun qaysi kun?",
                            DAYS_UZ[(d + 1) % 7], days);
                } else {
                    return choiceQ("Savol:", "Bugun " + DAYS_UZ[d].toLowerCase() + ". Ertadan keyin qaysi kun?",
                            DAYS_UZ[(d + 2) % 7], days);
                }
            }
        }
        if (r.nextBoolean()) {
            String[] f = pickRow(FACTS_NUM);
            return numQ("Savol:", f[0], Integer.parseInt(f[1]));
        } else {
            String[] f = pickRow(FACTS_TEXT);
            return fixedQ("Savol:", f[0], f[1], f[2], f[3], f[4]);
        }
    }

    private Question ageQ() {
        String a = pick(NAMES);
        int t = r.nextInt(level >= 4 ? 3 : 2);
        if (t == 0) {
            int n = rnd(7, 12), k = rnd(1, 5);
            return numQ("Mantiqiy masala:", a + " " + n + " yoshda. Uning ukasi " + a + "dan " + k
                    + " yosh kichik. Ukasi necha yoshda?", n - k);
        } else if (t == 1) {
            int n = rnd(5, 12), k = rnd(2, 9);
            return numQ("Mantiqiy masala:", a + " hozir " + n + " yoshda. " + k
                    + " yildan keyin necha yoshda bo'ladi?", n + k);
        } else {
            int big = rnd(10, 15), small = rnd(4, big - 1), k = rnd(3, 10);
            return numQ("Mantiqiy masala:", "Opa " + big + " yoshda, singlisi " + small + " yoshda. "
                    + k + " yildan keyin ularning yoshi necha yilga farq qiladi?", big - small);
        }
    }

    // ================================================================== RUS TILI

    /** {rasm, ruscha, o'zbekcha} — oson so'zlar */
    private static final String[][] WORDS = {
            {"🐱", "кошка", "mushuk"}, {"🐶", "собака", "it"}, {"🏠", "дом", "uy"},
            {"🍎", "яблоко", "olma"}, {"⚽", "мяч", "to'p"}, {"🐟", "рыба", "baliq"},
            {"☀️", "солнце", "quyosh"}, {"🚗", "машина", "mashina"}, {"📖", "книга", "kitob"},
            {"🌳", "дерево", "daraxt"}, {"🌸", "цветок", "gul"}, {"🐦", "птица", "qush"},
            {"🥛", "молоко", "sut"}, {"🍞", "хлеб", "non"}, {"💧", "вода", "suv"},
            {"🌙", "луна", "oy"}, {"⭐", "звезда", "yulduz"}, {"🐄", "корова", "sigir"},
            {"🐴", "лошадь", "ot"}, {"🐰", "заяц", "quyon"}, {"🐻", "медведь", "ayiq"},
            {"🐺", "волк", "bo'ri"}, {"🦊", "лиса", "tulki"}, {"🐭", "мышь", "sichqon"},
            {"🦆", "утка", "o'rdak"}, {"🐔", "курица", "tovuq"}, {"🍄", "гриб", "qo'ziqorin"},
            {"🍐", "груша", "nok"}, {"🍌", "банан", "banan"}, {"🍉", "арбуз", "tarvuz"},
            {"🥕", "морковь", "sabzi"}, {"✋", "рука", "qo'l"}, {"👃", "нос", "burun"},
            {"👂", "ухо", "quloq"}, {"🔑", "ключ", "kalit"}, {"✈️", "самолёт", "samolyot"},
            {"🚂", "поезд", "poyezd"}, {"🚌", "автобус", "avtobus"}, {"🏫", "школа", "maktab"},
            {"✏️", "карандаш", "qalam"}, {"🧀", "сыр", "pishloq"}, {"🥚", "яйцо", "tuxum"},
            {"🎂", "торт", "tort"}, {"❄️", "снег", "qor"}, {"🌧️", "дождь", "yomg'ir"},
            {"🔥", "огонь", "olov"}, {"🍋", "лимон", "limon"}, {"🍇", "виноград", "uzum"},
            {"🐘", "слон", "fil"}, {"🦁", "лев", "sher"}, {"🐒", "обезьяна", "maymun"},
            {"🐢", "черепаха", "toshbaqa"}, {"🐝", "пчела", "ari"}, {"🦋", "бабочка", "kapalak"},
            {"🐍", "змея", "ilon"}, {"🍬", "конфета", "konfet"}, {"🪑", "стул", "stul"},
            {"🍵", "чай", "choy"}, {"🥔", "картошка", "kartoshka"}, {"🐐", "коза", "echki"},
            {"🐑", "овца", "qo'y"}, {"🌊", "море", "dengiz"}, {"⏰", "часы", "soat"},
            {"🎈", "шар", "shar"}, {"🛏️", "кровать", "karavot"}, {"🧸", "игрушка", "o'yinchoq"},
    };

    /** Qiyinroq so'zlar (2-sinfdan) */
    private static final String[][] WORDS2 = {
            {"🚲", "велосипед", "velosiped"}, {"💻", "компьютер", "kompyuter"}, {"📺", "телевизор", "televizor"},
            {"🦒", "жираф", "jirafa"}, {"🐊", "крокодил", "timsoh"}, {"🦔", "ёжик", "tipratikan"},
            {"🐿️", "белка", "olmaxon"}, {"🦉", "сова", "boyqush"}, {"🐸", "лягушка", "qurbaqa"},
            {"🌈", "радуга", "kamalak"}, {"☂️", "зонтик", "soyabon"}, {"👓", "очки", "ko'zoynak"},
            {"🎒", "рюкзак", "ryukzak"}, {"🧤", "перчатки", "qo'lqop"}, {"🍅", "помидор", "pomidor"},
            {"🥒", "огурец", "bodring"}, {"🧅", "лук", "piyoz"}, {"🍓", "клубника", "qulupnay"},
            {"🍑", "персик", "shaftoli"}, {"🌻", "подсолнух", "kungaboqar"}, {"🏥", "больница", "shifoxona"},
            {"✂️", "ножницы", "qaychi"}, {"🔨", "молоток", "bolg'a"}, {"🧹", "веник", "supurgi"},
            {"🧼", "мыло", "sovun"}, {"🍯", "мёд", "asal"}, {"🥄", "ложка", "qoshiq"},
            {"🧦", "носки", "paypoq"}, {"👗", "платье", "ko'ylak"}, {"🦷", "зуб", "tish"},
            {"🐧", "пингвин", "pingvin"}, {"🐬", "дельфин", "delfin"}, {"🦀", "краб", "qisqichbaqa"},
            {"🌵", "кактус", "kaktus"}, {"🏔️", "гора", "tog'"}, {"🌲", "ёлка", "archa"},
            {"🚪", "дверь", "eshik"}, {"🪟", "окно", "deraza"}, {"🧥", "куртка", "kurtka"},
            {"🍦", "мороженое", "muzqaymoq"},
    };

    private static final String[] NUM_RU = {"ноль", "один", "два", "три", "четыре", "пять",
            "шесть", "семь", "восемь", "девять", "десять", "одиннадцать", "двенадцать",
            "тринадцать", "четырнадцать", "пятнадцать", "шестнадцать", "семнадцать",
            "восемнадцать", "девятнадцать"};
    private static final String[] TENS_RU = {"", "", "двадцать", "тридцать", "сорок", "пятьдесят",
            "шестьдесят", "семьдесят", "восемьдесят", "девяносто"};
    private static final String[] HUND_RU = {"", "сто", "двести", "триста", "четыреста", "пятьсот",
            "шестьсот", "семьсот", "восемьсот", "девятьсот"};

    /** 0–999 sonini ruscha so'z bilan yozish. */
    static String ruNum(int n) {
        if (n == 0) return NUM_RU[0];
        List<String> parts = new ArrayList<>();
        int h = n / 100, rest = n % 100;
        if (h > 0) parts.add(HUND_RU[h]);
        if (rest > 0) {
            if (rest < 20) {
                parts.add(NUM_RU[rest]);
            } else {
                parts.add(TENS_RU[rest / 10]);
                if (rest % 10 > 0) parts.add(NUM_RU[rest % 10]);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(p);
        }
        return sb.toString();
    }

    /** {rang, ruscha, o'zbekcha} */
    private static final String[][] COLORS = {
            {"🔴", "красный", "qizil"}, {"🔵", "синий", "ko'k"}, {"🟢", "зелёный", "yashil"},
            {"🟡", "жёлтый", "sariq"}, {"⚪", "белый", "oq"}, {"⚫", "чёрный", "qora"},
            {"🟠", "оранжевый", "to'q sariq"}, {"🟣", "фиолетовый", "binafsha"},
    };

    private static final String[][] OPPOSITES = {
            {"большой", "маленький"}, {"горячий", "холодный"}, {"день", "ночь"},
            {"высокий", "низкий"}, {"быстрый", "медленный"}, {"весёлый", "грустный"},
            {"белый", "чёрный"}, {"новый", "старый"}, {"длинный", "короткий"},
            {"светлый", "тёмный"}, {"толстый", "тонкий"}, {"тяжёлый", "лёгкий"},
            {"мокрый", "сухой"}, {"широкий", "узкий"}, {"друг", "враг"},
            {"начало", "конец"}, {"верх", "низ"}, {"открыть", "закрыть"},
            {"смеяться", "плакать"}, {"зима", "лето"}, {"утро", "вечер"},
    };

    private static final String[] DAYS_RU = {"понедельник", "вторник", "среда", "четверг",
            "пятница", "суббота", "воскресенье"};
    private static final String[] MONTHS_RU = {"январь", "февраль", "март", "апрель", "май", "июнь",
            "июль", "август", "сентябрь", "октябрь", "ноябрь", "декабрь"};

    private static final String[][] RU_CATS = {
            {"яблоко", "груша", "банан", "лимон", "виноград", "арбуз", "персик"},
            {"кошка", "собака", "корова", "лошадь", "заяц", "медведь", "волк", "лиса"},
            {"машина", "автобус", "поезд", "самолёт", "велосипед", "трамвай"},
            {"платье", "носки", "шапка", "куртка", "брюки", "рубашка"},
            {"красный", "синий", "зелёный", "жёлтый", "белый", "чёрный"},
            {"стол", "стул", "кровать", "шкаф", "диван"},
    };

    /** {birlik, to'g'ri ko'plik, noto'g'ri 1, 2, 3} */
    private static final String[][] PLURALS = {
            {"стол", "столы", "стола", "столов", "столе"},
            {"книга", "книги", "книгы", "книгов", "книгой"},
            {"окно", "окна", "окны", "окнов", "окне"},
            {"стул", "стулья", "стулы", "стула", "стулов"},
            {"друг", "друзья", "други", "друга", "другов"},
            {"дерево", "деревья", "деревы", "дерева", "деревов"},
            {"ребёнок", "дети", "ребёнки", "детя", "ребёнков"},
            {"человек", "люди", "человеки", "людя", "человеков"},
            {"глаз", "глаза", "глазы", "глазов", "глазе"},
            {"дом", "дома", "домы", "домов", "доме"},
            {"кот", "коты", "кота", "котов", "коте"},
            {"мяч", "мячи", "мячы", "мяча", "мячов"},
            {"ухо", "уши", "ухи", "уха", "ухов"},
            {"брат", "братья", "браты", "брата", "братов"},
            {"рыба", "рыбы", "рыби", "рыбов", "рыбе"},
    };

    /** {so'z, мой/моя/моё/мои} */
    private static final String[][] GENDER = {
            {"мама", "моя"}, {"папа", "мой"}, {"окно", "моё"}, {"книга", "моя"}, {"стол", "мой"},
            {"кошка", "моя"}, {"дом", "мой"}, {"море", "моё"}, {"яблоко", "моё"}, {"мяч", "мой"},
            {"ручка", "моя"}, {"брат", "мой"}, {"сестра", "моя"}, {"игрушки", "мои"}, {"книги", "мои"},
            {"друзья", "мои"}, {"часы", "мои"}, {"платье", "моё"}, {"кровать", "моя"}, {"дедушка", "мой"},
    };

    private static final String LETTERS = "аоуыиеяклмнпрстбвгдзшчж";

    private String[][] wordPool() {
        if (level <= 2) return WORDS;
        if (r.nextBoolean()) return WORDS2;
        String[][] all = new String[WORDS.length + WORDS2.length][];
        System.arraycopy(WORDS, 0, all, 0, WORDS.length);
        System.arraycopy(WORDS2, 0, all, WORDS.length, WORDS2.length);
        return all;
    }

    private int ruNumber() {
        switch (level) {
            case 1: return rnd(1, 10);
            case 2: return r.nextInt(3) == 0 ? rnd(11, 19) : rnd(1, 10);
            case 3: return r.nextInt(4) == 0 ? rnd(11, 19) : rnd(20, 100);
            case 4: return r.nextInt(3) == 0 ? rnd(100, 999) : rnd(20, 100);
            default: return rnd(100, 999);
        }
    }

    Question russian() {
        int[] types;
        switch (level) {
            case 1: types = new int[]{0, 1, 4, 5, 7}; break;
            case 2: types = new int[]{0, 1, 2, 3, 4, 5, 6, 7}; break;
            case 3: types = new int[]{0, 2, 3, 4, 5, 6, 8, 9, 10}; break;
            default: types = new int[]{2, 3, 4, 5, 6, 8, 9, 10, 11, 12, 13}; break;
        }
        int type = types[r.nextInt(types.length)];
        switch (type) {
            case 0: {
                String[][] pool = wordPool();
                String[] w = pickRow(pool);
                return choiceQ("Bu rus tilida nima bo'ladi?", w[0], w[1], column(pool, 1));
            }
            case 1: {
                String[][] pool = wordPool();
                String[] w = pickRow(pool);
                return choiceQ("Rasmni top:", w[1], w[0], column(pool, 0));
            }
            case 2: {
                String[][] pool = wordPool();
                String[] w = pickRow(pool);
                return choiceQ("Rus tiliga tarjima qil:", w[2], w[1], column(pool, 1));
            }
            case 3: {
                String[][] pool = wordPool();
                String[] w = pickRow(pool);
                return choiceQ("O'zbek tiliga tarjima qil:", w[1], w[2], column(pool, 2));
            }
            case 4: {
                int n = ruNumber();
                int max = level >= 4 ? 999 : (level == 3 ? 100 : 20);
                int[] offs = n >= 20 ? new int[]{1, -1, 2, 10, -10, 100, -100} : new int[]{1, -1, 2, -2, 3, -3};
                List<String> near = new ArrayList<>();
                for (int o : offs) {
                    int v = n + o;
                    if (v >= 0 && v <= max) near.add(ruNum(v));
                }
                return choiceQ("Bu son rus tilida qanday?", String.valueOf(n), ruNum(n), near);
            }
            case 5: {
                int n = ruNumber();
                return numQ("Bu qaysi son?", ruNum(n), n);
            }
            case 6: { // tushib qolgan harf
                String[] w = pickRow(wordPool());
                String word = w[1];
                List<Integer> pos = new ArrayList<>();
                for (int i = 0; i < word.length(); i++) {
                    if (LETTERS.indexOf(word.charAt(i)) >= 0) pos.add(i);
                }
                if (pos.isEmpty()) return russian();
                int p = pos.get(r.nextInt(pos.size()));
                String ans = String.valueOf(word.charAt(p));
                String masked = word.substring(0, p) + "_" + word.substring(p + 1);
                List<String> pool = new ArrayList<>();
                for (int i = 0; i < LETTERS.length(); i++) {
                    String l = String.valueOf(LETTERS.charAt(i));
                    if (!l.equals(ans)) pool.add(l);
                }
                return choiceQ("Qaysi harf tushib qolgan?", w[0] + "  " + masked, ans, pool);
            }
            case 7: {
                String[] c = pickRow(COLORS);
                return choiceQ("Bu rang rus tilida qanday?", c[0] + " " + c[2], c[1], column(COLORS, 1));
            }
            case 8: { // qarama-qarshi ma'no
                String[] pair = pickRow(OPPOSITES);
                boolean flip = r.nextBoolean();
                String w = flip ? pair[1] : pair[0], ans = flip ? pair[0] : pair[1];
                List<String> pool = new ArrayList<>();
                for (String[] row : OPPOSITES) {
                    if (row == pair) continue;
                    pool.add(row[0]);
                    pool.add(row[1]);
                }
                return choiceQ("Qarama-qarshi ma'noli so'zni top:", w, ans, pool);
            }
            case 9: { // hafta kunlari
                int d = r.nextInt(7);
                List<String> days = Arrays.asList(DAYS_RU);
                if (r.nextBoolean()) {
                    return choiceQ("Keyingi kun qaysi?", DAYS_RU[d] + " → ?", DAYS_RU[(d + 1) % 7], days);
                } else {
                    return choiceQ("Oldingi kun qaysi?", "? → " + DAYS_RU[d], DAYS_RU[(d + 6) % 7], days);
                }
            }
            case 10: { // ortiqcha so'z
                int ci = r.nextInt(RU_CATS.length);
                int co = (ci + 1 + r.nextInt(RU_CATS.length - 1)) % RU_CATS.length;
                List<String> main = new ArrayList<>(Arrays.asList(RU_CATS[ci]));
                Collections.shuffle(main, r);
                String odd = pick(RU_CATS[co]);
                return fixedQ("Qaysi so'z ortiqcha?", "🤔", odd, main.get(0), main.get(1), main.get(2));
            }
            case 11: { // ko'plik
                String[] p = pickRow(PLURALS);
                return fixedQ("Ko'plik shaklini top:", "1 " + p[0] + " → много ?", p[1], p[2], p[3], p[4]);
            }
            case 12: { // мой / моя / моё / мои
                String[] g = pickRow(GENDER);
                return fixedQ("Qaysi so'z to'g'ri keladi?", "___ " + g[0], g[1],
                        "мой".equals(g[1]) ? "моя" : "мой",
                        "моё".equals(g[1]) ? "моя" : "моё",
                        "мои".equals(g[1]) ? "моя" : "мои");
            }
            default: { // oylar
                int m = r.nextInt(12);
                List<String> months = Arrays.asList(MONTHS_RU);
                if (r.nextBoolean()) {
                    return choiceQ("Keyingi oy qaysi?", MONTHS_RU[m] + " → ?", MONTHS_RU[(m + 1) % 12], months);
                } else {
                    return choiceQ("Oldingi oy qaysi?", "? → " + MONTHS_RU[m], MONTHS_RU[(m + 11) % 12], months);
                }
            }
        }
    }
}
