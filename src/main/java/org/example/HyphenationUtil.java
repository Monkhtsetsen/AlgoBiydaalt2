//package org.example;
//
//import java.io.*;
//import java.util.*;
//
///**
// * Hunspell ашиглан hyphenation хийх utility class
// */
//public class HyphenationUtil {
//    private final String lang;
//    private Map<String, List<Integer>> hyphenationCache = new HashMap<>();
//
//    public HyphenationUtil(String lang) {
//        this.lang = lang;
//    }
//
//    /**
//     * Hyphenation хийх боломжтой байрлалуудыг буцаана
//     */
//    public List<Integer> getHyphenationPoints(String word) {
//        if (hyphenationCache.containsKey(word)) {
//            return hyphenationCache.get(word);
//        }
//
//        List<Integer> points = new ArrayList<>();
//
//        if (word == null || word.length() <= 3) {
//            hyphenationCache.put(word, points);
//            return points;
//        }
//
//        // Энгийн hyphenation алгоритм
//        if (lang.startsWith("en")) {
//            points = getEnglishHyphenationPoints(word);
//        } else if (lang.startsWith("mn")) {
//            points = getMongolianHyphenationPoints(word);
//        }
//
//        hyphenationCache.put(word, points);
//        return points;
//    }
//
//    /**
//     * Үгийг өгөгдсөн уртаар таслах
//     */
//    public String hyphenateWord(String word, int maxLength) {
//        if (word == null || word.isEmpty()) {
//            return word;
//        }
//
//        // Баталгаажуулалт
//        if (maxLength <= 0) {
//            return word;
//        }
//
//        if (word.length() <= maxLength) {
//            return word;
//        }
//
//        // Hyphenation-н уртад багтахгүй бол
//        if (maxLength < 3) {
//            return word.substring(0, Math.min(maxLength, word.length()));
//        }
//
//        List<Integer> points = getHyphenationPoints(word);
//        for (int i = points.size() - 1; i >= 0; i--) {
//            int point = points.get(i);
//            if (point <= maxLength && point >= 2 && point < word.length()) {
//                return word.substring(0, point) + "-";
//            }
//        }
//
//        // Hyphenation олохгүй бол энгийн таслалт
//        int splitPoint = Math.min(maxLength - 1, word.length() - 1);
//        if (splitPoint >= 2) {
//            return word.substring(0, splitPoint) + "-";
//        }
//
//        return word.substring(0, Math.min(maxLength, word.length()));
//    }
//
//    private List<Integer> getEnglishHyphenationPoints(String word) {
//        List<Integer> points = new ArrayList<>();
//
//        if (word == null || word.length() <= 3) {
//            return points;
//        }
//
//        // Англи хэлний hyphenation patterns
//        Set<String> prefixes = new HashSet<>(Arrays.asList(
//                "re", "pre", "dis", "un", "in", "im", "anti", "auto"
//        ));
//
//        Set<String> suffixes = new HashSet<>(Arrays.asList(
//                "ing", "ed", "tion", "sion", "ment", "ness", "able", "ible"
//        ));
//
//        // Угтвараар хуваах
//        for (String prefix : prefixes) {
//            if (word.toLowerCase().startsWith(prefix) && word.length() > prefix.length() + 2) {
//                points.add(prefix.length());
//            }
//        }
//
//        // Дагавараар хуваах
//        for (String suffix : suffixes) {
//            if (word.toLowerCase().endsWith(suffix) && word.length() > suffix.length() + 2) {
//                points.add(word.length() - suffix.length());
//            }
//        }
//
//        // Эгшиг-гийгүүлэгчийн дараа хуваах
//        for (int i = 2; i < word.length() - 1; i++) {
//            char prev = word.charAt(i - 1);
//            char curr = word.charAt(i);
//
//            if (isVowel(prev) && isConsonant(curr)) {
//                points.add(i);
//            }
//        }
//
//        // Давтагдах цэгүүдийг устгах
//        Set<Integer> uniquePoints = new HashSet<>(points);
//        points = new ArrayList<>(uniquePoints);
//        Collections.sort(points);
//
//        return points;
//    }
//
//    private List<Integer> getMongolianHyphenationPoints(String word) {
//        List<Integer> points = new ArrayList<>();
//
//        if (word == null || word.length() <= 3) {
//            return points;
//        }
//
//        word = word.toLowerCase();
//
//        // Монгол хэлний үе хуваах дүрэм
//        for (int i = 2; i < word.length() - 1; i++) {
//            char prev = word.charAt(i - 1);
//            char next = word.charAt(i);
//
//            // Галиг үсгийн дараа хуваах
//            if (isMongolianVowel(prev) && isMongolianConsonant(next)) {
//                points.add(i);
//            }
//
//            // 2 гийгүүлэгчийн хооронд хуваах
//            if (i > 1 && i < word.length() - 1) {
//                char prevPrev = word.charAt(i - 2);
//                if (isMongolianConsonant(prevPrev) &&
//                        isMongolianConsonant(prev) &&
//                        isMongolianVowel(next)) {
//                    points.add(i);
//                }
//            }
//        }
//
//        // Тусгай тохиолдлууд
//        if (word.contains("ний")) {
//            int idx = word.indexOf("ний");
//            if (idx > 0) points.add(idx);
//        }
//
//        if (word.contains("ын")) {
//            int idx = word.indexOf("ын");
//            if (idx > 0) points.add(idx);
//        }
//
//        if (word.contains("ийн")) {
//            int idx = word.indexOf("ийн");
//            if (idx > 0) points.add(idx + 1);
//        }
//
//        // Давтагдах цэгүүдийг устгах
//        Set<Integer> uniquePoints = new HashSet<>(points);
//        points = new ArrayList<>(uniquePoints);
//        Collections.sort(points);
//
//        return points;
//    }
//
//    private boolean isVowel(char c) {
//        return "aeiouаэиоөуүяеёюы".indexOf(Character.toLowerCase(c)) != -1;
//    }
//
//    private boolean isConsonant(char c) {
//        return Character.isLetter(c) && !isVowel(c);
//    }
//
//    private boolean isMongolianVowel(char c) {
//        String vowels = "аэиоөуүяеёюы";
//        return vowels.indexOf(c) != -1;
//    }
//
//    private boolean isMongolianConsonant(char c) {
//        String consonants = "бвгджзйклмнпрстфхцчшщь";
//        return consonants.indexOf(c) != -1;
//    }
//
//    /**
//     * Hunspell-ээр үг шалгах
//     */
//    public boolean checkWord(String word) {
//        try {
//            // Hunspell command line ашиглах
//            ProcessBuilder pb = new ProcessBuilder("hunspell", "-d", lang, "-a");
//            Process process = pb.start();
//
//            try (BufferedWriter writer = new BufferedWriter(
//                    new OutputStreamWriter(process.getOutputStream()))) {
//                writer.write(word + "\n");
//                writer.flush();
//            }
//
//            try (BufferedReader reader = new BufferedReader(
//                    new InputStreamReader(process.getInputStream()))) {
//                String line;
//                while ((line = reader.readLine()) != null) {
//                    if (line.startsWith("*")) return true;
//                    if (line.startsWith("+")) return true;
//                }
//            }
//
//            process.waitFor();
//        } catch (Exception e) {
//            // Хэрэв Hunspell байхгүй бол үг бүрийг зөв гэж үзнэ
//            System.err.println("Hunspell алдаа: " + e.getMessage());
//            return true;
//        }
//
//        return false;
//    }
//
//    /**
//     * Үг бүрийг шалгах
//     */
//    public List<String> checkWords(String[] words) {
//        List<String> incorrectWords = new ArrayList<>();
//        for (String word : words) {
//            if (!checkWord(word)) {
//                incorrectWords.add(word);
//            }
//        }
//        return incorrectWords;
//    }
//}