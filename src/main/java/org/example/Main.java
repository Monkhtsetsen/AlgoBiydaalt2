import java.util.*;
package org.example;
public class Main {
    public static void main(String[] args) {

        int width = 30;

        String affMn = "/usr/share/hunspell/mn_MN";
        String affEn = "/usr/share/hunspell/en_US";

        Hyphenator mnHyph = new Hyphenator(affMn);
        Hyphenator enHyph = new Hyphenator(affEn);

        String textMn = "Монгол хэл дээрх үгсийг зөв таслах нь бичвэрийн жигдрүүлэлтэд чухал нөлөөтэй.";
        String textEn = "Hyphenation improves the readability and consistency of fully justified English text.";

        List<String> wordsMn = hyphenateSentence(textMn, mnHyph);
        List<String> wordsEn = hyphenateSentence(textEn, enHyph);

        GreedyJustifier greedy = new GreedyJustifier();
        DPJustifier dp = new DPJustifier();

        System.out.println("=== Mongolian (Greedy) ===");
        greedy.justify(wordsMn, width).forEach(System.out::println);

        System.out.println("\n=== Mongolian (DP) ===");
        dp.justify(wordsMn, width).forEach(System.out::println);

        System.out.println("\n=== English (Greedy) ===");
        greedy.justify(wordsEn, width).forEach(System.out::println);

        System.out.println("\n=== English (DP) ===");
        dp.justify(wordsEn, width).forEach(System.out::println);
    }

    private static List<String> hyphenateSentence(String text, Hyphenator h) {
        List<String> out = new ArrayList<>();
        for (String w : text.split(" ")) {
            out.add(h.hyphenate(w));
        }
        return out;
    }
}
