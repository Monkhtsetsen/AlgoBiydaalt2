package formatter;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in, "UTF-8");

        System.out.println("=== TEXT JUSTIFIER (Greedy vs DP) with Hunspell Hyphenation ===");

        System.out.print("Enter text (single line): ");
        String text = sc.nextLine();

        System.out.print("Line width (int): ");
        int width = Integer.parseInt(sc.nextLine().trim());
        if (width < 10) width = 15;

        System.out.print("Language (en/mn): ");
        String lang = sc.nextLine().trim().toLowerCase();
        if (!lang.equals("mn") && !lang.equals("en")) lang = "en";

        System.out.print("Use hyphenation? (yes/no): ");
        boolean useHyph = sc.nextLine().trim().equalsIgnoreCase("yes");

        HyphenationLoader loader = new HyphenationLoader(lang);
        HyphenUtil hyph = new HyphenUtil(loader);

        GreedyJustifier greedy = new GreedyJustifier(hyph, useHyph);
        DPJustifier dp = new DPJustifier(hyph, useHyph);

        System.out.println("\n-- Running Greedy --");
        long t1 = System.nanoTime();
        String greedyResult = greedy.justify(text, width);
        long greedyTime = System.nanoTime() - t1;

        System.out.println("\n-- Running DP --");
        long t2 = System.nanoTime();
        String dpResult = dp.justify(text, width);
        long dpTime = System.nanoTime() - t2;

        System.out.println("\nGREEDY RESULT:");
        System.out.println(greedyResult);
        System.out.printf("Greedy time: %.3f ms%n", greedyTime / 1_000_000.0);

        System.out.println("\nDP RESULT:");
        System.out.println(dpResult);
        System.out.printf("DP time: %.3f ms%n", dpTime / 1_000_000.0);
    }
}
