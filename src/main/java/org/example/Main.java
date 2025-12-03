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
}

class HyphenationUtil {
    private final String lang;
    private Map<String, List<Integer>> hyphenationCache = new HashMap<>();

    public HyphenationUtil(String lang) {
        this.lang = lang;
    }

    public List<Integer> getHyphenationPoints(String word) {
        if (hyphenationCache.containsKey(word)) {
            return hyphenationCache.get(word);
        }

        List<Integer> points = new ArrayList<>();

        if (word == null || word.length() <= 3) {
            hyphenationCache.put(word, points);
            return points;
        }

        if (lang.startsWith("en")) {
            points = getEnglishHyphenationPoints(word);
        } else if (lang.startsWith("mn")) {
            points = getMongolianHyphenationPoints(word);
        }

        hyphenationCache.put(word, points);
        return points;
    }

    /**
     * Үгийг өгөгдсөн уртаар таслах, таслагдсан хэсэг болон үлдсэн хэсгийг буцаана
     * @return String[0] - эхний хэсэг (hyphen-тай), String[1] - үлдсэн хэсэг
     */
    public String[] splitWord(String word, int maxLength) {
        if (word == null || word.isEmpty() || maxLength >= word.length()) {
            return new String[]{word, ""};
        }

        if (maxLength <= 0) {
            return new String[]{word, ""};
        }

        if (maxLength < 3) {
            String firstPart = word.substring(0, Math.min(maxLength, word.length()));
            String remaining = word.substring(Math.min(maxLength, word.length()));
            return new String[]{firstPart, remaining};
        }

        List<Integer> points = getHyphenationPoints(word);
        for (int i = points.size() - 1; i >= 0; i--) {
            int point = points.get(i);
            if (point <= maxLength && point >= 2 && point < word.length()) {
                String firstPart = word.substring(0, point) + "-";
                String remaining = word.substring(point);
                return new String[]{firstPart, remaining};
            }
        }

        int splitPoint = Math.min(maxLength - 1, word.length() - 1);
        if (splitPoint >= 2) {
            String firstPart = word.substring(0, splitPoint) + "-";
            String remaining = word.substring(splitPoint);
            return new String[]{firstPart, remaining};
        }

        String firstPart = word.substring(0, Math.min(maxLength, word.length()));
        String remaining = word.substring(Math.min(maxLength, word.length()));
        return new String[]{firstPart, remaining};
    }

    private List<Integer> getEnglishHyphenationPoints(String word) {
        List<Integer> points = new ArrayList<>();

        if (word == null || word.length() <= 3) {
            return points;
        }

        Set<String> prefixes = new HashSet<>(Arrays.asList(
                "re", "pre", "dis", "un", "in", "im", "anti", "auto"
        ));

        Set<String> suffixes = new HashSet<>(Arrays.asList(
                "ing", "ed", "tion", "sion", "ment", "ness", "able", "ible"
        ));

        for (String prefix : prefixes) {
            if (word.toLowerCase().startsWith(prefix) && word.length() > prefix.length() + 2) {
                points.add(prefix.length());
            }
        }

        for (String suffix : suffixes) {
            if (word.toLowerCase().endsWith(suffix) && word.length() > suffix.length() + 2) {
                points.add(word.length() - suffix.length());
            }
        }

        for (int i = 2; i < word.length() - 1; i++) {
            char prev = word.charAt(i - 1);
            char curr = word.charAt(i);

            if (isVowel(prev) && isConsonant(curr)) {
                points.add(i);
            }
        }

        Set<Integer> uniquePoints = new HashSet<>(points);
        points = new ArrayList<>(uniquePoints);
        Collections.sort(points);

        return points;
    }

    private List<Integer> getMongolianHyphenationPoints(String word) {
        List<Integer> points = new ArrayList<>();

        if (word == null || word.length() <= 3) {
            return points;
        }

        word = word.toLowerCase();

        for (int i = 2; i < word.length() - 1; i++) {
            char prev = word.charAt(i - 1);
            char next = word.charAt(i);

            if (isMongolianVowel(prev) && isMongolianConsonant(next)) {
                points.add(i);
            }

            if (i > 1 && i < word.length() - 1) {
                char prevPrev = word.charAt(i - 2);
                if (isMongolianConsonant(prevPrev) &&
                        isMongolianConsonant(prev) &&
                        isMongolianVowel(next)) {
                    points.add(i);
                }
            }
        }

        if (word.contains("ний")) {
            int idx = word.indexOf("ний");
            if (idx > 0) points.add(idx);
        }

        if (word.contains("ын")) {
            int idx = word.indexOf("ын");
            if (idx > 0) points.add(idx);
        }

        if (word.contains("ийн")) {
            int idx = word.indexOf("ийн");
            if (idx > 0) points.add(idx + 1);
        }

        Set<Integer> uniquePoints = new HashSet<>(points);
        points = new ArrayList<>(uniquePoints);
        Collections.sort(points);

        return points;
    }

    private boolean isVowel(char c) {
        return "aeiouаэиоөуүяеёюы".indexOf(Character.toLowerCase(c)) != -1;
    }

    private boolean isConsonant(char c) {
        return Character.isLetter(c) && !isVowel(c);
    }

    private boolean isMongolianVowel(char c) {
        String vowels = "аэиоөуүяеёюы";
        return vowels.indexOf(c) != -1;
    }

    private boolean isMongolianConsonant(char c) {
        String consonants = "бвгджзйклмнпрстфхцчшщь";
        return consonants.indexOf(c) != -1;
    }

    public boolean checkWord(String word) {
        try {
            ProcessBuilder pb = new ProcessBuilder("hunspell", "-d", lang, "-a");
            Process process = pb.start();

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(process.getOutputStream()))) {
                writer.write(word + "\n");
                writer.flush();
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("*")) return true;
                    if (line.startsWith("+")) return true;
                }
            }

            process.waitFor();
        } catch (Exception e) {
            System.err.println("Hunspell алдаа: " + e.getMessage());
            return true;
        }

        return false;
    }

    public List<String> checkWords(String[] words) {
        List<String> incorrectWords = new ArrayList<>();
        for (String word : words) {
            if (!checkWord(word)) {
                incorrectWords.add(word);
            }
        }
        return incorrectWords;
    }
}

class GreedyJustifier {
    private HyphenationUtil hyphenationUtil;
    private boolean useHyphenation;

    public GreedyJustifier(HyphenationUtil hyphenationUtil, boolean useHyphenation) {
        this.hyphenationUtil = hyphenationUtil;
        this.useHyphenation = useHyphenation;
    }

    public String justify(String[] words, int width) {
        StringBuilder result = new StringBuilder();
        List<String> currentLine = new ArrayList<>();
        int currentLength = 0;

        // Гишүүнчлэлийн үлдэгдлийг хадгалах
        String splitRemaining = "";

        for (int i = 0; i < words.length; i++) {
            String word = words[i];

            // Өмнөх гишүүнчлэлээс үлдсэн хэсэг байвал түүнийг эхлээд ашиглах
            if (!splitRemaining.isEmpty()) {
                word = splitRemaining + word;
                splitRemaining = "";
            }

            if (useHyphenation && word.length() > 4) {
                // Гишүүнчлэл хийх боломжтой эсэхийг шалгах
                String[] splitResult = handleHyphenation(word, width, currentLength, currentLine.isEmpty());

                if (splitResult[1].isEmpty()) {
                    // Гишүүнчлэл хийгдээгүй бол бүтэн үг
                    word = splitResult[0];
                } else {
                    // Гишүүнчлэл хийгдсэн бол
                    word = splitResult[0]; // Эхний хэсэг
                    splitRemaining = splitResult[1]; // Дараагийн мөрөнд орох үлдсэн хэсэг
                }
            }

            int wordLength = word.length();
            int spaceNeeded = currentLine.isEmpty() ? 0 : 1;

            if (currentLength + spaceNeeded + wordLength <= width) {
                currentLine.add(word);
                currentLength += spaceNeeded + wordLength;
            } else {
                // Мөр дүүрсэн, одоогийн мөрийг жигдлэх
                result.append(justifyLine(currentLine, width, false));
                result.append("\n");

                // Шинэ мөр эхлүүлэх
                currentLine.clear();
                currentLength = 0;

                // Дараагийн мөрөнд оруулахыг дахин шалгах
                if (!splitRemaining.isEmpty()) {
                    // Гишүүнчлэлээс үлдсэн хэсэг байвал түүнийг эхлүүлэх
                    currentLine.add(splitRemaining);
                    currentLength = splitRemaining.length();
                    splitRemaining = "";
                    i--; // Одоогийн үгийг дахин боловсруулах
                } else {
                    // Гишүүнчлэлээс үлдсэн хэсэг байхгүй бол одоогийн үгийг эхлүүлэх
                    currentLine.add(word);
                    currentLength = word.length();
                }
            }
        }

        // Хэрэв гишүүнчлэлээс үлдсэн хэсэг үлдсэн бол
        if (!splitRemaining.isEmpty()) {
            currentLine.add(splitRemaining);
        }

        // Сүүлийн мөрийг жигдлэх
        if (!currentLine.isEmpty()) {
            result.append(justifyLine(currentLine, width, true));
        }

        return result.toString();
    }

    /**
     * Гишүүнчлэл боловсруулах
     * @return String[0] - эхний хэсэг, String[1] - үлдсэн хэсэг
     */
    private String[] handleHyphenation(String word, int width, int currentLength, boolean isFirstWord) {
        int availableSpace = width - currentLength;
        if (!isFirstWord) {
            availableSpace -= 1; // Зайны орон
        }

        // Гишүүнчлэл хийх шаардлагатай эсэхийг шалгах
        if (word.length() > availableSpace && availableSpace >= 3) {
            return hyphenationUtil.splitWord(word, availableSpace);
        }

        // Гишүүнчлэл хийх шаардлагагүй бол
        return new String[]{word, ""};
    }

    private String justifyLine(List<String> words, int width, boolean isLastLine) {
        if (words.isEmpty()) return "";

        if (words.size() == 1 || isLastLine) {
            String line = String.join(" ", words);
            return line + " ".repeat(Math.max(0, width - line.length()));
        }

        int totalWordsLength = 0;
        for (String word : words) {
            totalWordsLength += word.length();
        }

        int totalSpaces = width - totalWordsLength;
        int gaps = words.size() - 1;

        int baseSpaces = totalSpaces / gaps;
        int extraSpaces = totalSpaces % gaps;

        StringBuilder line = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            line.append(words.get(i));
            if (i < gaps) {
                line.append(" ".repeat(baseSpaces));
                if (i < extraSpaces) {
                    line.append(" ");
                }
            }
        }

        return line.toString();
    }
}

class DPJustifier {
    private HyphenationUtil hyphenationUtil;
    private boolean useHyphenation;

    public DPJustifier(HyphenationUtil hyphenationUtil, boolean useHyphenation) {
        this.hyphenationUtil = hyphenationUtil;
        this.useHyphenation = useHyphenation;
    }

    public String justify(String[] words, int width) {
        if (words == null || words.length == 0) {
            return "";
        }

        // Эхлээд үгс болон гишүүнчлэлүүдийг боловсруулах
        List<String> allWords = new ArrayList<>();

        for (String word : words) {
            if (useHyphenation && word.length() > width) {
                // Урт үгийг гишүүнчлэл хийх
                List<String> splitParts = splitLongWord(word, width);
                allWords.addAll(splitParts);
            } else {
                allWords.add(word);
            }
        }

        // Бүтэн үгс дээр DP хэрэгжүүлэх
        int n = allWords.size();
        double[][] cost = new double[n][n];

        for (int i = 0; i < n; i++) {
            int lineLength = 0;
            for (int j = i; j < n; j++) {
                String word = allWords.get(j);

                if (j == i) {
                    lineLength = word.length();
                } else {
                    lineLength += 1 + word.length(); // Зай + үг
                }

                if (lineLength > width) {
                    cost[i][j] = Double.POSITIVE_INFINITY;
                } else if (j == n - 1) {
                    cost[i][j] = 0; // Сүүлийн мөр
                } else {
                    int spaces = width - lineLength;
                    cost[i][j] = spaces * spaces; // Зардал = spaces²
                }
            }
        }

        double[] minCost = new double[n];
        int[] breakPoints = new int[n];
        Arrays.fill(minCost, Double.POSITIVE_INFINITY);

        for (int i = n - 1; i >= 0; i--) {
            if (cost[i][n - 1] < Double.POSITIVE_INFINITY) {
                minCost[i] = cost[i][n - 1];
            }
            breakPoints[i] = n;

            for (int j = n - 1; j > i; j--) {
                if (cost[i][j - 1] < Double.POSITIVE_INFINITY &&
                        minCost[j] < Double.POSITIVE_INFINITY) {
                    double currentCost = cost[i][j - 1] + minCost[j];
                    if (currentCost < minCost[i]) {
                        minCost[i] = currentCost;
                        breakPoints[i] = j;
                    }
                }
            }
        }

        if (minCost[0] == Double.POSITIVE_INFINITY) {
            System.out.println("DP шийдэл олдсонгүй, Greedy алгоритмыг ашиглаж байна...");
            GreedyJustifier greedy = new GreedyJustifier(hyphenationUtil, useHyphenation);
            return greedy.justify(words, width);
        }

        StringBuilder result = new StringBuilder();
        int i = 0;

        while (i < n) {
            int j = breakPoints[i];
            List<String> lineWords = new ArrayList<>();

            for (int k = i; k < j; k++) {
                lineWords.add(allWords.get(k));
            }

            result.append(formatLine(lineWords, width, j == n));
            if (j < n) {
                result.append("\n");
            }
            i = j;
        }

        return result.toString();
    }

    /**
     * Урт үгийг гишүүнчлэх
     */
    private List<String> splitLongWord(String word, int width) {
        List<String> parts = new ArrayList<>();
        String remaining = word;

        while (!remaining.isEmpty()) {
            if (remaining.length() <= width) {
                parts.add(remaining);
                break;
            }

            String[] splitResult = hyphenationUtil.splitWord(remaining, width);
            parts.add(splitResult[0]);
            remaining = splitResult[1];
        }

        return parts;
    }

    private String formatLine(List<String> words, int width, boolean isLastLine) {
        if (words.isEmpty()) {
            return " ".repeat(width);
        }

        if (words.size() == 1 || isLastLine) {
            String line = String.join(" ", words);
            int padding = width - line.length();
            if (padding > 0) {
                return line + " ".repeat(padding);
            }
            return line;
        }

        int totalLength = 0;
        for (String word : words) {
            totalLength += word.length();
        }

        int totalSpaces = width - totalLength;
        int gaps = words.size() - 1;

        if (gaps == 0) {
            return words.get(0) + " ".repeat(totalSpaces);
        }

        int baseSpaces = totalSpaces / gaps;
        int extraSpaces = totalSpaces % gaps;

        StringBuilder line = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            line.append(words.get(i));
            if (i < gaps) {
                line.append(" ".repeat(baseSpaces));
                if (i < extraSpaces) {
                    line.append(" ");
                }
            }
        }

        return line.toString();
    }
}