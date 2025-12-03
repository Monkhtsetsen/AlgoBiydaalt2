//package org.example;
//
//import java.util.*;
//
///**
// * Dynamic Programming ашиглан текст жигдлэх
// */
//public class DPJustifier {
//    private HyphenationUtil hyphenationUtil;
//    private boolean useHyphenation;
//
//    public DPJustifier(HyphenationUtil hyphenationUtil, boolean useHyphenation) {
//        this.hyphenationUtil = hyphenationUtil;
//        this.useHyphenation = useHyphenation;
//    }
//
//    /**
//     * DP алгоритмаар текст жигдлэх
//     */
//    public String justify(String[] words, int width) {
//        if (words == null || words.length == 0) {
//            return "";
//        }
//
//        int n = words.length;
//
//        // Hyphenation хийсэн үгс
//        String[][] hyphenatedWords = new String[n][n];
//        double[][] cost = new double[n][n];
//
//        // Зардлын матриц бөглөх
//        for (int i = 0; i < n; i++) {
//            int lineLength = 0;
//            for (int j = i; j < n; j++) {
//                String word = words[j];
//
//                // Hyphenation шалгах
//                if (useHyphenation && word.length() > 3) {
//                    int availableSpace = width - lineLength - (j == i ? 0 : 1);
//                    if (availableSpace > 0 && availableSpace < word.length()) {
//                        word = hyphenationUtil.hyphenateWord(word, availableSpace);
//                    }
//                }
//
//                hyphenatedWords[i][j] = word;
//
//                if (j == i) {
//                    lineLength = word.length();
//                } else {
//                    lineLength += 1 + word.length(); // Зай + үг
//                }
//
//                if (lineLength > width) {
//                    cost[i][j] = Double.POSITIVE_INFINITY;
//                } else if (j == n - 1) {
//                    cost[i][j] = 0; // Сүүлийн мөр
//                } else {
//                    int spaces = width - lineLength;
//                    cost[i][j] = spaces * spaces * spaces; // Зардал = spaces³
//                }
//            }
//        }
//
//        // DP хүснэгт
//        double[] minCost = new double[n];
//        int[] breakPoints = new int[n];
//        Arrays.fill(minCost, Double.POSITIVE_INFINITY);
//
//        for (int i = n - 1; i >= 0; i--) {
//            if (cost[i][n - 1] < Double.POSITIVE_INFINITY) {
//                minCost[i] = cost[i][n - 1];
//            }
//            breakPoints[i] = n;
//
//            for (int j = n - 1; j > i; j--) {
//                if (cost[i][j - 1] < Double.POSITIVE_INFINITY &&
//                        minCost[j] < Double.POSITIVE_INFINITY) {
//                    double currentCost = cost[i][j - 1] + minCost[j];
//                    if (currentCost < minCost[i]) {
//                        minCost[i] = currentCost;
//                        breakPoints[i] = j;
//                    }
//                }
//            }
//        }
//
//        // Хэрэв ямар ч шийдэл олдохгүй бол Greedy хэрэглэх
//        if (minCost[0] == Double.POSITIVE_INFINITY) {
//            System.out.println("DP шийдэл олдсонгүй, Greedy алгоритмыг ашиглаж байна...");
//            GreedyJustifier greedy = new GreedyJustifier(hyphenationUtil, useHyphenation);
//            return greedy.justify(words, width);
//        }
//
//        // Үр дүнг бүтээх
//        StringBuilder result = new StringBuilder();
//        int i = 0;
//
//        while (i < n) {
//            int j = breakPoints[i];
//            List<String> lineWords = new ArrayList<>();
//
//            for (int k = i; k < j; k++) {
//                lineWords.add(hyphenatedWords[i][k]);
//            }
//
//            result.append(formatLine(lineWords, width, j == n));
//            if (j < n) {
//                result.append("\n");
//            }
//            i = j;
//        }
//
//        return result.toString();
//    }
//
//    /**
//     * Нэг мөрийг форматлах
//     */
//    private String formatLine(List<String> words, int width, boolean isLastLine) {
//        if (words.isEmpty()) {
//            return " ".repeat(width);
//        }
//
//        if (words.size() == 1 || isLastLine) {
//            String line = String.join(" ", words);
//            int padding = width - line.length();
//            if (padding > 0) {
//                return line + " ".repeat(padding);
//            }
//            return line;
//        }
//
//        int totalLength = 0;
//        for (String word : words) {
//            totalLength += word.length();
//        }
//
//        int totalSpaces = width - totalLength;
//        int gaps = words.size() - 1;
//
//        if (gaps == 0) {
//            return words.get(0) + " ".repeat(totalSpaces);
//        }
//
//        int baseSpaces = totalSpaces / gaps;
//        int extraSpaces = totalSpaces % gaps;
//
//        StringBuilder line = new StringBuilder();
//        for (int i = 0; i < words.size(); i++) {
//            line.append(words.get(i));
//            if (i < gaps) {
//                line.append(" ".repeat(baseSpaces));
//                if (i < extraSpaces) {
//                    line.append(" ");
//                }
//            }
//        }
//
//        return line.toString();
//    }
//
//    /**
//     * Loop invariant болон induction нотолгоо
//     */
//    public String proveCorrectness() {
//        return """
//               DYNAMIC PROGRAMMING АЛГОРИТМЫН ЗӨВ БАЙДЛЫН НОТОЛГОО:
//
//               1. LOOP INVARIANT:
//
//                  Өмнөх нөхцөл: minCost[i] нь i-р үгнээс эхлэн
//                  төгсгөл хүртэлх хамгийн бага зардлыг агуулна.
//
//                  Давталтын invariant:
//                  - minCost[i] = min(cost[i][j-1] + minCost[j]), ∀ j > i
//                  - breakPoints[i] нь хамгийн бага зардалтай таслах цэг
//
//               2. INDUCTION НОТОЛГОО:
//
//                  Суурь нөхцөл (Base Case):
//                  i = n-1 үед: minCost[n-1] = 0 (зөв)
//
//                  Индукцийн алхам (Inductive Step):
//                  i < k ≤ n үед индукцийн таамаглалаар minCost[k] зөв гэж үзье.
//
//                  i-д зориулж:
//                  minCost[i] = min(cost[i][j-1] + minCost[j]), i < j ≤ n
//
//                  Энэ нь Bellman-ийн оновчтой зарчим:
//                  "Дэд асуудлын оновчтой шийдлүүд асуудлын оновчтой
//                  шийдэлд агуулагдана."
//
//               3. ТӨГСГӨЛИЙН НӨХЦӨЛ (Termination):
//
//                  Алгоритм i = 0 хүртэл ажиллана.
//                  minCost[0] нь бүх бичвэрийн хамгийн бага зардал.
//                  breakPoints массив ашиглан оновчтой таслалтыг олно.
//
//               Алгоритм зөв ажиллана.
//               """;
//    }
//
//    /**
//     * Нарийн төвөгтэй байдлын шинжилгээ
//     */
//    public String analyzeComplexity() {
//        return """
//               DP АЛГОРИТМЫН НАРИЙН ТӨВӨГТЭЙ БАЙДАЛ:
//
//               Цагийн нарийн төвөг: O(n²)
//               Хаана n = үгийн тоо
//
//               Санах ойн нарийн төвөг: O(n²)
//               Хаана n = үгийн тоо
//
//               Тайлбар:
//               1. Зардлын матриц бөглөх: O(n²)
//               2. DP хүснэгт бөглөх: O(n²)
//               3. Үр дүнг бүтээх: O(n)
//
//               Дэд асуудлын тоо: n(n+1)/2 ≈ O(n²)
//               Дэд асуудлын шийдлийг хадгалах: O(n²)
//
//               DP нь Greedy-с илүү санах ой шаарддаг боловч
//               илүү оновчтой үр дүн өгдөг.
//               """;
//    }
//}