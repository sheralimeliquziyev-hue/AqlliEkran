package uz.aqlliekran;

import android.content.Context;

/**
 * Yozuv: o'zbek lotin yoki kirill. Matnlar dasturda lotinda yozilgan,
 * kirill tanlansa ekranga chiqishda avtomatik kirillga o'giriladi.
 * Ruscha so'zlar, raqamlar va emojilar o'zgarmaydi.
 * ⟪...⟫ ichidagi matn (masalan ilova nomlari) o'girilmaydi.
 */
public final class L {

    private static boolean cyr = true;

    private L() {}

    public static void init(Context c) {
        cyr = new Prefs(c).cyr();
    }

    public static void setCyr(boolean v) {
        cyr = v;
    }

    public static String t(String s) {
        if (s == null) return null;
        return cyr ? toCyr(s) : strip(s);
    }

    public static String[] t(String[] arr) {
        String[] out = new String[arr.length];
        for (int i = 0; i < arr.length; i++) out[i] = t(arr[i]);
        return out;
    }

    static String strip(String s) {
        return s.replace("⟪", "").replace("⟫", "");
    }

    private static boolean isLatin(char c) {
        return c >= 'a' && c <= 'z';
    }

    private static boolean isApos(char c) {
        return c == '\'' || c == '‘' || c == '’' || c == 'ʻ' || c == 'ʼ';
    }

    private static boolean isVowel(char c) {
        return "aeiouаеиоуэюяёў".indexOf(Character.toLowerCase(c)) >= 0;
    }

    private static String simple(char c) {
        switch (c) {
            case 'a': return "а";
            case 'b': return "б";
            case 'c': return "с";
            case 'd': return "д";
            case 'f': return "ф";
            case 'g': return "г";
            case 'h': return "ҳ";
            case 'i': return "и";
            case 'j': return "ж";
            case 'k': return "к";
            case 'l': return "л";
            case 'm': return "м";
            case 'n': return "н";
            case 'o': return "о";
            case 'p': return "п";
            case 'q': return "қ";
            case 'r': return "р";
            case 's': return "с";
            case 't': return "т";
            case 'u': return "у";
            case 'v': return "в";
            case 'w': return "в";
            case 'x': return "х";
            case 'y': return "й";
            case 'z': return "з";
            default: return String.valueOf(c);
        }
    }

    public static String toCyr(String s) {
        StringBuilder o = new StringBuilder(s.length());
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c == '⟪') {
                int j = s.indexOf('⟫', i);
                if (j < 0) j = n;
                o.append(s, i + 1, j);
                i = j;
                continue;
            }
            char lc = Character.toLowerCase(c);
            boolean up = Character.isUpperCase(c);
            if (!isLatin(lc)) {
                if (isApos(c) && i > 0 && isLatin(Character.toLowerCase(s.charAt(i - 1)))) {
                    o.append('ъ');   // ma'lumot -> маълумот
                } else {
                    o.append(c);
                }
                continue;
            }
            char next = i + 1 < n ? Character.toLowerCase(s.charAt(i + 1)) : 0;
            char next2 = i + 2 < n ? s.charAt(i + 2) : 0;
            String r;
            int skip = 0;
            if ((lc == 'o' || lc == 'g') && i + 1 < n && isApos(s.charAt(i + 1))) {
                r = lc == 'o' ? "ў" : "ғ";
                skip = 1;
            } else if (lc == 's' && next == 'h') {
                r = "ш";
                skip = 1;
            } else if (lc == 'c' && next == 'h') {
                r = "ч";
                skip = 1;
            } else if (lc == 'y' && next == 'o' && !isApos(next2)) {
                r = "ё";
                skip = 1;
            } else if (lc == 'y' && next == 'u') {
                r = "ю";
                skip = 1;
            } else if (lc == 'y' && next == 'a') {
                r = "я";
                skip = 1;
            } else if (lc == 'y' && next == 'e') {
                r = "е";
                skip = 1;
            } else if (lc == 'e') {
                char prev = i > 0 ? s.charAt(i - 1) : ' ';
                boolean wordStart = !Character.isLetter(prev);
                r = (wordStart || isVowel(prev)) ? "э" : "е";
            } else {
                r = simple(lc);
            }
            o.append(up ? r.toUpperCase() : r);
            i += skip;
        }
        return o.toString();
    }
}
