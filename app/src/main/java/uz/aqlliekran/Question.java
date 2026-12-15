package uz.aqlliekran;

/** Bitta savol: ko'rsatma, katta yozuv (misol yoki rasm), javob variantlari. */
public class Question {
    public final String title;
    public final String big;
    public final String[] options;
    public final int correct;

    public Question(String title, String big, String[] options, int correct) {
        this.title = title;
        this.big = big;
        this.options = options;
        this.correct = correct;
    }
}
