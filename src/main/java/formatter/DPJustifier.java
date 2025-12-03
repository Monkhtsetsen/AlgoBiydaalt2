package formatter;

import java.util.ArrayList;
import java.util.List;

public class DPJustifier {
    private final HyphenUtil hyphUtil;
    private final boolean useHyph;

    public DPJustifier(HyphenUtil hyphUtil, boolean useHyph) {
        this.hyphUtil = hyphUtil;
        this.useHyph = useHyph;
    }

    public String justify(String text, int width) {
        String[] words = text.split("\\s+");
        int n = words.length;
        int[] cost = new int[n + 1];       // min cost for words[i..n-1]
        int[] breaks = new int[n + 1];     // optimal break point

        cost[n] = 0;  // no cost after last word

        for (int i = n - 1; i >= 0; i--) {
            int len = 0;
            cost[i] = Integer.MAX_VALUE;
            for (int j = i; j < n; j++) {
                int space = j > i ? 1 : 0;
                len += words[j].length() + space;

                List<String> lineWords = new ArrayList<>();
                for (int k = i; k <= j; k++) lineWords.add(words[k]);
                int extraCost = (len <= width) ? (width - len) * (width - len) : Integer.MAX_VALUE;

                // Try hyphenation for too long words
                if (len > width && useHyph && words[i].length() > width) {
                    String[] split = hyphUtil.splitForLineEnd(words[i], width);
                    String first = split[0], rem = split[1];
                    if (!rem.isEmpty()) {
                        extraCost = (width - first.length()) * (width - first.length());
                        if (cost[i + 1] + extraCost < cost[i]) {
                            cost[i] = cost[i + 1] + extraCost;
                            breaks[i] = j + 1;
                        }
                    }
                }

                if (len <= width) {
                    int totalCost = extraCost + cost[j + 1];
                    if (totalCost < cost[i]) {
                        cost[i] = totalCost;
                        breaks[i] = j + 1;
                    }
                }
            }
        }

        // Reconstruct lines
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < n) {
            int j = breaks[i];
            StringBuilder line = new StringBuilder();
            for (int k = i; k < j; k++) {
                if (k > i) line.append(" ");
                line.append(words[k]);
            }
            result.append(line).append("\n");
            i = j;
        }
        return result.toString();
    }
}
