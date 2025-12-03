import java.util.*;
package org.example;
public class DPJustifier {

    private int badness(int extraSpaces) {
        return extraSpaces * extraSpaces * extraSpaces;
    }

    public List<String> justify(List<String> words, int width) {
        int n = words.size();
        int[] dp = new int[n + 1];
        int[] parent = new int[n + 1];

        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[n] = 0;

        for (int i = n - 1; i >= 0; i--) {
            int len = -1;
            for (int j = i; j < n; j++) {
                len += words.get(j).length() + 1;
                if (len > width) break;

                int cost = badness(width - len) + dp[j + 1];
                if (cost < dp[i]) {
                    dp[i] = cost;
                    parent[i] = j + 1;
                }
            }
        }

        List<String> result = new ArrayList<>();
        int i = 0;
        while (i < n) {
            int j = parent[i];
            result.add(String.join(" ", words.subList(i, j)));
            i = j;
        }
        return result;
    }
}
