//package org.example;
//
//import java.util.*;
//
///**
// * Greedy алгоритм ашиглан текст жигдлэх
// */
//public class GreedyJustifier {
//    private HyphenationUtil hyphenationUtil;
//    private boolean useHyphenation;
//
//    public GreedyJustifier(HyphenationUtil hyphenationUtil, boolean useHyphenation) {
//        this.hyphenationUtil = hyphenationUtil;
//        this.useHyphenation = useHyphenation;
//    }
//
//    /**
//     * Greedy алгоритмаар текст жигдлэх
//     */
//    public String justify(String[] words, int width) {
//        StringBuilder result = new StringBuilder();
//        List<String> currentLine = new ArrayList<>();
//        int currentLength = 0;
//
//        for (int i = 0; i < words.length; i++) {
//            String word = words[i];
//
//            // Hyphenation шалгах
//            if (useHyphenation && word.length() > 4) {
//                word = handleHyphenation(word, width, currentLength, currentLine.isEmpty());
//            }
//
//            int wordLength = word.length();
//            int spaceNeeded = currentLine.isEmpty() ? 0 : 1;
//
//            if (currentLength + spaceNeeded + wordLength <= width) {
//                currentLine.add(word);
//                currentLength += spaceNeeded + wordLength;
//            } else {
//                // Одоогийн мөрийг жигдлэх
//                result.append(justifyLine(currentLine, width, false));
//                result.append("\n");
//
//                // Шинэ мөр эхлэх
//                currentLine.clear();
//                currentLine.add(word);
//                currentLength = word.length();
//            }
//        }
//
//        // Сүүлийн мөрийг жигдлэх
//        if (!currentLine.isEmpty()) {
//            result.append(justifyLine(currentLine, width, true));
//        }
//
//        return result.toString();
//    }
//
//    /**
//     * Hyphenation боловсруулах
//     */
//    private String handleHyphenation(String word, int width, int currentLength, boolean isFirstWord) {
//        int availableSpace = width - currentLength;
//        if (!isFirstWord) {
//            availableSpace -= 1; // Зайны орон
//        }
//
//        if (word.length() > availableSpace && availableSpace >= 3) {
//            return hyphenationUtil.hyphenateWord(word, availableSpace);
//        }
//
//        return word;
//    }
//
//    /**
//     * Нэг мөрийг жигдлэх
//     */
//    private String justifyLine(List<String> words, int width, boolean isLastLine) {
//        if (words.isEmpty()) return "";
//
//        if (words.size() == 1 || isLastLine) {
//            // Зүүн тийш жигдлэх
//            String line = String.join(" ", words);
//            return line + " ".repeat(Math.max(0, width - line.length()));
//        }
//
//        int totalWordsLength = 0;
//        for (String word : words) {
//            totalWordsLength += word.length();
//        }
//
//        int totalSpaces = width - totalWordsLength;
//        int gaps = words.size() - 1;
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
//     * Loop invariant нотолгоо
//     */
//    public String proveLoopInvariant() {
//        return """
//               GREEDY АЛГОРИТМЫН LOOP INVARIANT:
//
//               Өмнөх нөхцөл: Мөр бүр дээр аль болох олон үг байрлана.
//
//               Loop Invariant: Алгоритмын давталт бүрийн дараа:
//               1. Үүссэн мөрүүд бүрэн жигдлэгдсэн байна.
//               2. Үг бүр яг нэг удаа боловсруулагдсан.
//               3. Мөр бүрийн урт width-с хэтрэхгүй.
//
//               Нотолгоо:
//               1. Суурь нөхцөл: Эхний үгээс өмнө ямар ч мөр үүсээгүй.
//               2. Хадгалалт: Давталт бүр дээр:
//                  - Хэрэв үг нь одоогийн мөрөнд багтахгүй бол шинэ мөр эхэлнэ.
//                  - Үг бүрийг зөвхөн нэг удаа авч үзнэ.
//               3. Төгсгөл: Бүх үгс боловсруулагдсан.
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
//               GREEDY АЛГОРИТМЫН НАРИЙН ТӨВӨГТЭЙ БАЙДАЛ:
//
//               Цагийн нарийн төвөг: O(n)
//               Хаана n = үгийн тоо
//
//               Санах ойн нарийн төвөг: O(n)
//               Хаана n = үгийн тоо
//
//               Тайлбар:
//               - Алгоритм нь үгс дээр нэг л удаа давталт хийдэг.
//               - Мөр бүр дээр аль болох олон үг оруулдаг.
//               - Hyphenation-ийн хувьд үг бүрийг шалгадаг.
//               """;
//    }
//}