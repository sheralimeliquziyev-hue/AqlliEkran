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
 * 1-sinf darajasidagi savollar: matematika, mantiq va rus tili.
 * Har safar tasodifiy yaratiladi, shuning uchun savollar har xil bo'ladi.
 */
public class QuestionGenerator {

    public static final String SUBJECT_MIX = "mix";
    public static final String SUBJECT_MATH = "math";
    public static final String SUBJECT_RUS = "rus";

    private final Random r;

    public QuestionGenerator(Random r) {
        this.r = r;
    }

    public static List<Question> generate(String subject, int count, Random r) {
        QuestionGenerator g = new QuestionGenerator(r);
        List<Question> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int guard = 0;
        while (out.size() < count && guard < count * 60) {
            guard++;
            double x = r.nextDouble();
            Question q;
            if (SUBJECT_MATH.equals(subject)) {
                q = x < 0.7 ? g.math() : g.logic();
            } else if (SUBJECT_RUS.equals(subject)) {
                q = g.russian();
            } else {
                q = x < 0.4 ? g.math() : (x < 0.6 ? g.logic() : g.russian());
            }
            String key = q.title + "|" + q.big + "|" + q.options[q.correct];
            if (seen.add(key)) out.add(q);
        }
        return out;
    }

    // ------------------------------------------------------------------ yordamchilar

    private int rnd(int a, int b) {
        return a + r.nextInt(b - a + 1);
    }

    private String pick(String[] arr) {
        return arr[r.nextInt(arr.length)];
    }

    private String[] pickRow(String[][] arr) {
        return arr[r.nextInt(arr.length)];
    }

    /** Raqamli javob uchun 4 ta yaqin variant. */
    private Question numQ(String title, String big, int ans) {
        Set<Integer> opts = new LinkedHashSet<>();
        opts.add(ans);
        int tries = 0;
        while (opts.size() < 4 && tries < 100) {
            tries++;
            int d = rnd(1, 3) * (r.nextBoolean() ? 1 : -1);
            int v = ans + d;
            if (v >= 0) opts.add(v);
        }
        int v = ans + 4;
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
        l.addAll(Arrays.asList(wrong));
        Collections.shuffle(l, r);
        return new Question(title, big, l.toArray(new String[0]), l.indexOf(ans));
    }

    private static List<String> column(String[][] rows, int col) {
        List<String> l = new ArrayList<>();
        for (String[] row : rows) l.add(row[col]);
        return l;
    }

    // ------------------------------------------------------------------ MATEMATIKA

    private static final String[] NAMES = {"Ali", "Laylo", "Sardor", "Madina", "Bobur", "Zarina", "Jasur", "Nilufar", "Aziz", "Malika"};
    private static final String[] ITEMS = {"olma", "nok", "konfet", "qalam", "shar", "daftar", "yong'oq", "gul", "mashinacha", "kitob"};

    Question math() {
        switch (r.nextInt(9)) {
            case 0: { // 10 ichida qo'shish
                int a = rnd(1, 9), b = rnd(1, 10 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 1: { // 20 ichida qo'shish
                int a = rnd(2, 15), b = rnd(1, 20 - a);
                return numQ("Hisobla:", a + " + " + b + " = ?", a + b);
            }
            case 2: { // 20 ichida ayirish
                int a = rnd(5, 20), b = rnd(1, a - 1);
                return numQ("Hisobla:", a + " − " + b + " = ?", a - b);
            }
            case 3: { // noma'lum qo'shiluvchi
                int c = rnd(5, 20), a = rnd(1, c - 1);
                return numQ("Qaysi son yetishmayapti?", a + " + ? = " + c, c - a);
            }
            case 4: { // noma'lum ayiriluvchi
                int a = rnd(6, 20), c = rnd(1, a - 1);
                return numQ("Qaysi son yetishmayapti?", a + " − ? = " + c, a - c);
            }
            case 5: { // taqqoslash
                int a = rnd(0, 20), b = r.nextInt(5) == 0 ? a : rnd(0, 20);
                String[] opts = {">", "<", "="};
                int c = a > b ? 0 : (a < b ? 1 : 2);
                return new Question("Qaysi belgi to'g'ri?", a + "  ⬜  " + b, opts, c);
            }
            case 6: { // masala: qo'shish
                String n = pick(NAMES), it = pick(ITEMS);
                int a = rnd(2, 9), b = rnd(1, 9);
                return numQ("Masala:",
                        n + " " + a + " ta " + it + " oldi. Keyin yana " + b + " ta " + it
                                + " oldi. " + n + " jami nechta " + it + " oldi?", a + b);
            }
            case 7: { // masala: ayirish
                String n = pick(NAMES), it = pick(ITEMS);
                int a = rnd(5, 15), b = rnd(1, a - 1);
                return numQ("Masala:",
                        "Stolda " + a + " ta " + it + " bor edi. " + n + " " + b
                                + " tasini oldi. Stolda nechta " + it + " qoldi?", a - b);
            }
            default: { // sonlar ketma-ketligi, o'nlik va birlik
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

    // ------------------------------------------------------------------ MANTIQ

    private static final String[] FRUITS = {"🍎", "🍐", "🍌", "🍇", "🍉", "🍒", "🍋", "🍓"};
    private static final String[] ANIMALS = {"🐶", "🐱", "🐰", "🐻", "🦊", "🐯", "🐮", "🐷"};
    private static final String[] VEHICLES = {"🚗", "🚌", "🚂", "✈️", "🚲", "🚀", "🚜"};
    private static final String[] CLOTHES = {"👕", "👖", "🧢", "👟", "🧦", "🧤"};
    private static final String[][] GROUPS = {FRUITS, ANIMALS, VEHICLES, CLOTHES};
    private static final String[] SYMBOLS = {"🔴", "🔵", "🟢", "🟡", "⭐", "🔺", "🟣", "❤️"};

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

    private static final String[][] FACTS_TEXT = {
            {"Qaysi fasl eng sovuq?", "Qish", "Yoz", "Bahor", "Kuz"},
            {"Quyosh qachon chiqadi?", "Ertalab", "Kechasi", "Kechqurun", "Tushda"},
            {"Dushanbadan keyin qaysi kun keladi?", "Seshanba", "Chorshanba", "Yakshanba", "Juma"},
            {"Jumadan keyin qaysi kun keladi?", "Shanba", "Payshanba", "Dushanba", "Yakshanba"},
            {"Qaysi hayvon suvda yashaydi?", "🐟 Baliq", "🐄 Sigir", "🐔 Tovuq", "🐶 It"},
            {"Qaysi biri meva?", "🍎 Olma", "🥕 Sabzi", "🥔 Kartoshka", "🧅 Piyoz"},
            {"Qaysi biri sabzavot?", "🥕 Sabzi", "🍌 Banan", "🍇 Uzum", "🍒 Gilos"},
            {"Qor qaysi faslda yog'adi?", "Qish", "Yoz", "Bahor", "Kuz"},
            {"Qaysi biri uchadi?", "🐦 Qush", "🐟 Baliq", "🐢 Toshbaqa", "🐄 Sigir"},
            {"Qaysi biri eng katta?", "🐘 Fil", "🐭 Sichqon", "🐱 Mushuk", "🐰 Quyon"},
            {"Qaysi biri eng kichik?", "🐜 Chumoli", "🐶 It", "🐴 Ot", "🐻 Ayiq"},
    };

    Question logic() {
        switch (r.nextInt(7)) {
            case 0: { // sanash
                String[] g = r.nextBoolean() ? FRUITS : ANIMALS;
                String e = pick(g);
                int n = rnd(3, 10);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < n; i++) {
                    if (i > 0) sb.append(i % 5 == 0 ? "\n" : " ");
                    sb.append(e);
                }
                return numQ("Nechta " + e + " bor? Sana:", sb.toString(), n);
            }
            case 1: { // sonlar qatori
                int[] steps = {1, 2, 5, 10};
                int step = steps[r.nextInt(steps.length)];
                boolean down = r.nextInt(3) == 0;
                int start = down ? rnd(4 * step, 4 * step + 10) : rnd(0, 10);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 4; i++) {
                    int v = down ? start - i * step : start + i * step;
                    sb.append(v).append(", ");
                }
                sb.append("?");
                int ans = down ? start - 4 * step : start + 4 * step;
                return numQ("Keyingi son qaysi?", sb.toString(), ans);
            }
            case 2: { // naqshni davom ettirish
                List<String> s = new ArrayList<>(Arrays.asList(SYMBOLS));
                Collections.shuffle(s, r);
                String a = s.get(0), b = s.get(1), c = s.get(2);
                String[][] patterns = {
                        {a, b},
                        {a, b, c},
                        {a, a, b},
                        {a, b, b},
                };
                String[] p = patterns[r.nextInt(patterns.length)];
                int shown = p.length == 2 ? 5 : (p.length == 3 ? 6 : 7);
                if (p.length == 3 && r.nextBoolean()) shown = 7;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < shown; i++) sb.append(p[i % p.length]);
                sb.append("❓");
                String ans = p[shown % p.length];
                return choiceQ("Keyingi qaysi bo'ladi?", sb.toString(), ans, Arrays.asList(a, b, c, s.get(3)));
            }
            case 3: { // ortiqchasini top
                int gi = r.nextInt(GROUPS.length);
                int go = (gi + 1 + r.nextInt(GROUPS.length - 1)) % GROUPS.length;
                List<String> g1 = new ArrayList<>(Arrays.asList(GROUPS[gi]));
                Collections.shuffle(g1, r);
                String odd = pick(GROUPS[go]);
                return fixedQ("Qaysi biri ortiqcha?", "🤔", odd, g1.get(0), g1.get(1), g1.get(2));
            }
            case 4: { // eng katta / eng kichik son
                Set<Integer> set = new LinkedHashSet<>();
                while (set.size() < 4) set.add(rnd(0, 20));
                List<Integer> l = new ArrayList<>(set);
                boolean big = r.nextBoolean();
                int ans = big ? Collections.max(l) : Collections.min(l);
                String[] opts = new String[4];
                for (int i = 0; i < 4; i++) opts[i] = String.valueOf(l.get(i));
                return new Question(big ? "Eng katta sonni top:" : "Eng kichik sonni top:",
                        "🔢", opts, l.indexOf(ans));
            }
            case 5: { // kim baland
                List<String> n = new ArrayList<>(Arrays.asList(NAMES));
                Collections.shuffle(n, r);
                String a = n.get(0), b = n.get(1), c = n.get(2);
                String text = a + " " + b + "dan baland.\n" + b + " " + c + "dan baland.";
                if (r.nextBoolean()) {
                    return fixedQ("Eng baland kim?", text, a, b, c);
                } else {
                    return fixedQ("Eng past kim?", text, c, a, b);
                }
            }
            default: { // bilimlar
                if (r.nextBoolean()) {
                    String[] f = pickRow(FACTS_NUM);
                    return numQ("Savol:", f[0], Integer.parseInt(f[1]));
                } else {
                    String[] f = pickRow(FACTS_TEXT);
                    return fixedQ("Savol:", f[0], f[1], f[2], f[3], f[4]);
                }
            }
        }
    }

    // ------------------------------------------------------------------ RUS TILI

    /** {rasm, ruscha, o'zbekcha} */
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

    private static final String[] NUM_RU = {"ноль", "один", "два", "три", "четыре", "пять",
            "шесть", "семь", "восемь", "девять", "десять", "одиннадцать", "двенадцать",
            "тринадцать", "четырнадцать", "пятнадцать", "шестнадцать", "семнадцать",
            "восемнадцать", "девятнадцать", "двадцать"};

    /** {rang, ruscha, o'zbekcha} */
    private static final String[][] COLORS = {
            {"🔴", "красный", "qizil"}, {"🔵", "синий", "ko'k"}, {"🟢", "зелёный", "yashil"},
            {"🟡", "жёлтый", "sariq"}, {"⚪", "белый", "oq"}, {"⚫", "чёрный", "qora"},
            {"🟠", "оранжевый", "to'q sariq"}, {"🟣", "фиолетовый", "binafsha"},
    };

    private static final String LETTERS = "аоуыиеяклмнпрстбвгдзшчж";

    private int kidNumber() {
        // 1-sinf: ko'proq 1–10, ba'zan 11–20
        return r.nextInt(3) == 0 ? rnd(11, 20) : rnd(1, 10);
    }

    Question russian() {
        switch (r.nextInt(8)) {
            case 0: {
                String[] w = pickRow(WORDS);
                return choiceQ("Bu rus tilida nima bo'ladi?", w[0], w[1], column(WORDS, 1));
            }
            case 1: {
                String[] w = pickRow(WORDS);
                return choiceQ("Rasmni top:", w[1], w[0], column(WORDS, 0));
            }
            case 2: {
                String[] w = pickRow(WORDS);
                return choiceQ("Rus tiliga tarjima qil:", w[2], w[1], column(WORDS, 1));
            }
            case 3: {
                String[] w = pickRow(WORDS);
                return choiceQ("O'zbek tiliga tarjima qil:", w[1], w[2], column(WORDS, 2));
            }
            case 4: {
                int n = kidNumber();
                List<String> near = new ArrayList<>();
                for (int d = -3; d <= 3; d++) {
                    int v = n + d;
                    if (d != 0 && v >= 0 && v <= 20) near.add(NUM_RU[v]);
                }
                return choiceQ("Bu son rus tilida qanday?", String.valueOf(n), NUM_RU[n], near);
            }
            case 5: {
                int n = kidNumber();
                return numQ("Bu qaysi son?", NUM_RU[n], n);
            }
            case 6: { // tushib qolgan harf
                String[] w = pickRow(WORDS);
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
            default: {
                String[] c = pickRow(COLORS);
                return choiceQ("Bu rang rus tilida qanday?", c[0] + " " + c[2], c[1], column(COLORS, 1));
            }
        }
    }
}
