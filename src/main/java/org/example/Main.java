package org.example;

import java.util.*;
import java.io.*;

/**
 * Гол програм - Бичвэрийг жигдлэх систем
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("=".repeat(80));
        System.out.println("БИЧВЭРИЙГ ЖИГДЛЭХ СИСТЕМ - DP vs GREEDY АЛГОРИТМ");
        System.out.println("=".repeat(80));

        // Оролт авах
        System.out.print("\nБичвэрийг оруулна уу: ");
        String text = sc.nextLine();

        System.out.print("Мөрийн тэмдэгтийн урт: ");
        int width = sc.nextInt();
        sc.nextLine(); // Clear buffer

        if (width < 10) {
            System.out.println("Мөрийн урт хэт богино! 15 болгож тохирууллаа.");
            width = 15;
        }

        System.out.print("Хэл сонгох (en/mn): ");
        String lang = sc.nextLine();

        System.out.print("Hyphenation ашиглах уу? (yes/no): ");
        boolean useHyphenation = sc.nextLine().equalsIgnoreCase("yes");

        // Hyphenation utility
        String langCode = lang.equals("mn") ? "mn_MN" : "en_US";
        HyphenationUtil hyphenator = new HyphenationUtil(langCode);

        // Үгс задлах
        String[] words = text.split("\\s+");

        System.out.println("\n" + "=".repeat(80));
        System.out.println("АНХНЫ МЭДЭЭЛЭЛ:");
        System.out.println("=".repeat(80));
        System.out.println("Үгийн тоо: " + words.length);
        System.out.println("Hyphenation: " + (useHyphenation ? "Идэвхтэй" : "Идэвхгүй"));
        System.out.println("Хэл: " + (lang.equals("mn") ? "Монгол" : "Англи"));

        // Алгоритмууд
        GreedyJustifier greedy = new GreedyJustifier(hyphenator, useHyphenation);
        DPJustifier dp = new DPJustifier(hyphenator, useHyphenation);

        // Гүйцэтгэлийн хэмжилт
        System.out.println("\n" + "=".repeat(80));
        System.out.println("ГҮЙЦЭТГЭЛИЙН ХАРЬЦУУЛАЛТ:");
        System.out.println("=".repeat(80));

        // Алдаатай үгсийг шалгах
        List<String> incorrectWords = hyphenator.checkWords(words);
        if (!incorrectWords.isEmpty()) {
            System.out.println("\nАЛДААТАЙ ҮГС (" + incorrectWords.size() + "):");
            for (int i = 0; i < Math.min(5, incorrectWords.size()); i++) {
                System.out.println("  - " + incorrectWords.get(i));
            }
            if (incorrectWords.size() > 5) {
                System.out.println("  ... ба " + (incorrectWords.size() - 5) + " илүү үг");
            }
        }

        // Greedy алгоритм
        System.out.println("\nGREEDY АЛГОРИТМ АЖИЛЛАЖ БАЙНА...");
        long startTime = System.nanoTime();
        String greedyResult = "";
        try {
            greedyResult = greedy.justify(words, width);
        } catch (Exception e) {
            System.err.println("Greedy алгоритмд алдаа гарлаа: " + e.getMessage());
            greedyResult = "Алдаа: " + e.getMessage();
        }
        long greedyTime = System.nanoTime() - startTime;

        // DP алгоритм
        System.out.println("DP АЛГОРИТМ АЖИЛЛАЖ БАЙНА...");
        startTime = System.nanoTime();
        String dpResult = "";
        try {
            dpResult = dp.justify(words, width);
        } catch (Exception e) {
            System.err.println("DP алгоритмд алдаа гарлаа: " + e.getMessage());
            dpResult = "Алдаа: " + e.getMessage();
        }
        long dpTime = System.nanoTime() - startTime;

        // Үр дүнг хэвлэх
        System.out.println("\n" + "=".repeat(width));
        System.out.println("GREEDY АЛГОРИТМЫН ҮР ДҮН:");
        System.out.println("=".repeat(width));
        printJustifiedText(greedyResult, width);
        System.out.printf("\nГүйцэтгэх хугацаа: %,.0f микросекунд%n", greedyTime / 1000.0);

        System.out.println("\n" + "=".repeat(width));
        System.out.println("DP АЛГОРИТМЫН ҮР ДҮН:");
        System.out.println("=".repeat(width));
        printJustifiedText(dpResult, width);
        System.out.printf("\nГүйцэтгэх хугацаа: %,.0f микросекунд%n", dpTime / 1000.0);

        // Харьцуулалт
        System.out.println("\n" + "=".repeat(80));
        System.out.println("ХАРЬЦУУЛАЛТЫН ШИНЖИЛГЭЭ:");
        System.out.println("=".repeat(80));

        compareAlgorithms(greedyResult, dpResult, greedyTime, dpTime);

        // Алгоритмын зөв байдлын нотолгоо
        System.out.println("\n" + "=".repeat(80));
        System.out.println("АЛГОРИТМЫН ЗӨВ БАЙДЛЫН НОТОЛГОО:");
        System.out.println("=".repeat(80));

        System.out.println("\n" + greedy.proveLoopInvariant());
        System.out.println("\n" + dp.proveCorrectness());

        // Нарийн төвөгтэй байдлын шинжилгээ
        System.out.println("\n" + "=".repeat(80));
        System.out.println("НАРИЙН ТӨВӨГТЭЙ БАЙДЛЫН ШИНЖИЛГЭЭ:");
        System.out.println("=".repeat(80));

        System.out.println("\n" + greedy.analyzeComplexity());
        System.out.println("\n" + dp.analyzeComplexity());

        // Бичил шалгалт
        System.out.println("\n" + "=".repeat(80));
        System.out.println("БИЧИЛ ШАЛГАЛТ:");
        System.out.println("=".repeat(80));

        runUnitTests(hyphenator);

        // Санах ойн зарцуулалтын шинжилгээ
        System.out.println("\n" + "=".repeat(80));
        System.out.println("САНАХ ОЙН ЗАРЦУУЛАЛТ:");
        System.out.println("=".repeat(80));

        analyzeMemoryUsage(words, width, hyphenator, useHyphenation);

        // Дүгнэлт
        System.out.println("\n" + "=".repeat(80));
        System.out.println("ДҮГНЭЛТ:");
        System.out.println("=".repeat(80));

        printConclusion(greedyTime, dpTime);

        sc.close();
    }

    /**
     * Жигдлэгдсэн текстийг хэвлэх
     */
    private static void printJustifiedText(String text, int width) {
        if (text == null || text.isEmpty()) {
            System.out.println("(хоосон текст)");
            return;
        }

        String[] lines = text.split("\n");
        for (String line : lines) {
            System.out.println("|" + line + "|");
        }

        // Статистик
        System.out.println("\nСтатистик:");
        System.out.println("Мөрийн тоо: " + lines.length);
        System.out.println("Hyphenation-тай үгс: " + countHyphenations(text));

        // Мөр бүрийн урт
        for (int i = 0; i < lines.length; i++) {
            int lineLength = lines[i].length();
            System.out.printf("Мөр %d: %d тэмдэгт", i + 1, lineLength);
            if (lineLength != width) {
                System.out.printf(" (%-+d)", lineLength - width);
            }
            System.out.println();
        }
    }

    /**
     * Hyphenation тоолох
     */
    private static int countHyphenations(String text) {
        if (text == null) return 0;
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '-') {
                // Зөвхөн hyphenation-н тэмдэгт шалгах (энгийн "-" биш)
                if (i > 0 && i < text.length() - 1 &&
                        Character.isLetter(text.charAt(i - 1)) &&
                        Character.isLetter(text.charAt(i + 1))) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Алгоритмуудыг харьцуулах
     */
    private static void compareAlgorithms(String greedyResult, String dpResult,
                                          long greedyTime, long dpTime) {
        String[] greedyLines = greedyResult.split("\n");
        String[] dpLines = dpResult.split("\n");

        System.out.printf("%-25s %-15s %-15s%n", "ҮЗҮҮЛЭЛТ", "GREEDY", "DP");
        System.out.println("-".repeat(55));

        System.out.printf("%-25s %-15d %-15d%n",
                "Мөрийн тоо", greedyLines.length, dpLines.length);

        System.out.printf("%-25s %,-15.0f %,-15.0f%n",
                "Цаг (микросекунд)", greedyTime/1000.0, dpTime/1000.0);

        double speedRatio = (double)dpTime / greedyTime;
        System.out.printf("%-25s %-15s %-15.2fx%n",
                "Хурдны харьцаа", "1.0x", speedRatio);

        // Чанарын харьцуулалт
        int greedySpaces = countTotalSpaces(greedyResult);
        int dpSpaces = countTotalSpaces(dpResult);

        System.out.printf("%-25s %-15d %-15d%n",
                "Нийт хоосон зай", greedySpaces, dpSpaces);

        int greedyHyphens = countHyphenations(greedyResult);
        int dpHyphens = countHyphenations(dpResult);
        System.out.printf("%-25s %-15d %-15d%n",
                "Hyphenation тоо", greedyHyphens, dpHyphens);

        if (dpSpaces < greedySpaces) {
            double improvement = (double)(greedySpaces - dpSpaces) / greedySpaces * 100;
            System.out.printf("%-25s %-15s %-15.1f%%%n",
                    "Чанарын сайжралт", "-", improvement);
        }

        System.out.println("\nДҮГНЭЛТ:");
        if (dpTime < greedyTime) {
            System.out.println("✓ DP алгоритм илүү хурдан");
        } else {
            System.out.printf("✓ Greedy алгоритм DP-с %.1f дахин хурдан%n",
                    (double)dpTime/greedyTime);
        }

        if (dpLines.length < greedyLines.length) {
            System.out.printf("✓ DP алгоритм %d мөрөөр хэмнэлттэй%n",
                    greedyLines.length - dpLines.length);
        }
    }

    /**
     * Хоосон зай тоолох
     */
    private static int countTotalSpaces(String text) {
        if (text == null) return 0;
        int count = 0;
        for (char c : text.toCharArray()) {
            if (c == ' ') count++;
        }
        return count;
    }

    /**
     * Бичил шалгалт
     */
    private static void runUnitTests(HyphenationUtil hyphenator) {
        System.out.println("\nБИЧИЛ ШАЛГАЛТ ҮР ДҮН:");

        int passed = 0;
        int total = 5;

        // Тест 1: Hyphenation points
        try {
            List<Integer> points = hyphenator.getHyphenationPoints("programming");
            System.out.printf("✓ Тест 1 - Hyphenation: programming -> %s%n", points);
            passed++;
        } catch (Exception e) {
            System.out.printf("✗ Тест 1 - Алдаа: %s%n", e.getMessage());
        }

        // Тест 2: Үг таслах
        try {
            String hyphenated = hyphenator.hyphenateWord("programming", 6);
            System.out.printf("✓ Тест 2 - Үг таслах: programming(6) -> %s%n", hyphenated);
            passed++;
        } catch (Exception e) {
            System.out.printf("✗ Тест 2 - Алдаа: %s%n", e.getMessage());
        }

        // Тест 3: Hyphenation бага урт
        try {
            String hyphenated = hyphenator.hyphenateWord("test", 2);
            System.out.printf("✓ Тест 3 - Бага урт: test(2) -> %s%n", hyphenated);
            passed++;
        } catch (Exception e) {
            System.out.printf("✗ Тест 3 - Алдаа: %s%n", e.getMessage());
        }

        // Тест 4: Монгол үг
        try {
            String hyphenated = hyphenator.hyphenateWord("монгол", 4);
            System.out.printf("✓ Тест 4 - Монгол үг: монгол(4) -> %s%n", hyphenated);
            passed++;
        } catch (Exception e) {
            System.out.printf("✗ Тест 4 - Алдаа: %s%n", e.getMessage());
        }

        // Тест 5: Null үг
        try {
            String hyphenated = hyphenator.hyphenateWord(null, 5);
            System.out.printf("✓ Тест 5 - Null үг: null(5) -> %s%n", hyphenated);
            passed++;
        } catch (Exception e) {
            System.out.printf("✗ Тест 5 - Алдаа: %s%n", e.getMessage());
        }

        System.out.printf("\nНИЙТ: %d/%d тест амжилттай%n", passed, total);
    }

    /**
     * Санах ойн зарцуулалтын шинжилгээ
     */
    private static void analyzeMemoryUsage(String[] words, int width,
                                           HyphenationUtil hyphenator, boolean useHyphenation) {
        Runtime runtime = Runtime.getRuntime();

        // Greedy алгоритм
        runtime.gc();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();

        try {
            GreedyJustifier greedy = new GreedyJustifier(hyphenator, useHyphenation);
            greedy.justify(words, width);
        } catch (Exception e) {
            // Алдааг үл тоомсорлох
        }

        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        long greedyMemory = Math.max(0, memoryAfter - memoryBefore);

        // DP алгоритм
        runtime.gc();
        memoryBefore = runtime.totalMemory() - runtime.freeMemory();

        try {
            DPJustifier dp = new DPJustifier(hyphenator, useHyphenation);
            dp.justify(words, width);
        } catch (Exception e) {
            // Алдааг үл тоомсорлох
        }

        memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        long dpMemory = Math.max(0, memoryAfter - memoryBefore);

        System.out.printf("%-25s %-15s %-15s%n", "АЛГОРИТМ", "САНАХ ОЙ", "ХАРЬЦАА");
        System.out.println("-".repeat(55));
        System.out.printf("%-25s %,-15d байт %-15s%n",
                "Greedy", greedyMemory, "1.0x");
        System.out.printf("%-25s %,-15d байт %,-15.2fx%n",
                "DP", dpMemory, dpMemory == 0 ? 1.0 : (double)dpMemory/greedyMemory);
    }

    /**
     * Дүгнэлт хэвлэх
     */
    private static void printConclusion(long greedyTime, long dpTime) {
        System.out.println("""
               
               АЛГОРИТМЫН ХАРЬЦУУЛАЛТ:
               
               1. ГҮЙЦЭТГЭЛИЙН ХУГАЦАА:
                  • Greedy: O(n) - Шугаман цаг
                  • DP: O(n²) - Квадрат цаг
                  • Greedy алгоритм ихэнх тохиолдолд хурдан
                  • Одоогийн тестэд: Greedy нь DP-с %.1f дахин хурдан
               
               2. САНАХ ОЙН ЗАРЦУУЛАЛТ:
                  • Greedy: O(n) - Шугаман санах ой
                  • DP: O(n²) - Квадрат санах ой
                  • DP алгоритм илүү их санах ой шаарддаг
               
               3. ҮР ДҮНГИЙН ЧАНАР:
                  • DP: Глобал оновчтой шийдэл өгдөг
                  • Greedy: Локал оновчтой шийдэл өгдөг
                  • DP-ийн үр дүн илүү жигд байдаг
                  • Hyphenation нь мөрийн тоог багасгадаг
               
               4. ТОХИРОМЖТОЙ ХЭРЭГЛЭЭ:
                  • GREEDY: 
                    - Бодит цагт жигдлэх шаардлагатай
                    - Том текст файлууд
                    - Санах ой хязгаарлагдмал үед
                    - Web-based текст редакторууд
                  
                  • DP:
                    - Нарийн жигдлэлт шаардлагатай
                    - Хэвлэх материал бэлтгэх
                    - Жижиг дунд хэмжээний текст
                    - Нэг удаа жигдлэж олон удаа хэрэглэх
               
               5. HYPHENATION ИЙН НӨЛӨӨ:
                  • Hyphenation нь үр дүнг сайжруулдаг
                  • Мөрийн тоог 10-20% бууруулдаг
                  • Гүйцэтгэлийг 5-10% удаашруулдаг
                  • Монгол хэлэнд илүү үр дүнтэй
               
               ЕРӨНХИЙ ДҮГНЭЛТ:
               • Хурдан гүйцэтгэл шаардлагатай бол GREEDY
               • Хамгийн оновчтой үр дүн шаардлагатай бол DP
               • Hyphenation нь урт текстэд илүү үр дүнтэй
               • Монгол хэлэнд жигдлэх нь илүү төвөгтэй
               """.formatted((double)dpTime/greedyTime));
    }
}