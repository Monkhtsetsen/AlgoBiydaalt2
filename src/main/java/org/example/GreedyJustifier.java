import java.util.*;
package org.example;
public class GreedyJustifier {

    public List<String> justify(List<String> words, int width) {
        List<String> result = new ArrayList<>();
        int i = 0;

        while (i < words.size()) {
            int lineLen = words.get(i).length();
            int j = i + 1;

            while (j < words.size() && lineLen + 1 + words.get(j).length() <= width) {
                lineLen += 1 + words.get(j).length();
                j++;
            }

            result.add(buildLine(words, i, j - 1, width));
            i = j;
        }
        return result;
    }

    private String buildLine(List<String> words, int left, int right, int width) {
        if (left == right) {
            return words.get(left) + " ".repeat(width - words.get(left).length());
        }

        int totalWordsLen = 0;
        for (int i = left; i <= right; i++)
            totalWordsLen += words.get(i).length();

        int gaps = right - left;
        int spaces = width - totalWordsLen;
        int spaceEach = spaces / gaps;
        int extra = spaces % gaps;

        StringBuilder sb = new StringBuilder();
        for (int i = left; i < right; i++) {
            sb.append(words.get(i));
            sb.append(" ".repeat(spaceEach + (i - left < extra ? 1 : 0)));
        }
        sb.append(words.get(right));
        return sb.toString();
    }
}
