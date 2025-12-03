package formatter;

public class CompareUtil {
    public static void compare(String greedy, String dp, long greedyTimeNs, long dpTimeNs, int width) {
        String[] gLines = greedy.split("\n");
        String[] dLines = dp.split("\n");

        System.out.printf("%-25s %-10s %-10s%n", "METRIC", "GREEDY", "DP");
        System.out.println("-------------------------------------------------");
        System.out.printf("%-25s %-10d %-10d%n", "Lines", gLines.length, dLines.length);
        System.out.printf("%-25s %-10.3f %-10.3f%n", "Time (ms)", greedyTimeNs / 1_000_000.0, dpTimeNs / 1_000_000.0);
        int gSpaces = countSpaces(greedy), dSpaces = countSpaces(dp);
        System.out.printf("%-25s %-10d %-10d%n", "Total spaces", gSpaces, dSpaces);
        int gHy = countHyphens(greedy), dHy = countHyphens(dp);
        System.out.printf("%-25s %-10d %-10d%n", "Hyphenations", gHy, dHy);

        System.out.println("\nConclusion:");
        if (dpTimeNs < greedyTimeNs) System.out.println("✓ DP is faster on this input");
        else System.out.println("✓ Greedy is faster on this input");
        if (dLines.length < gLines.length) System.out.printf("✓ DP uses %d fewer lines%n", gLines.length - dLines.length);
        if (dSpaces < gSpaces) {
            double improvement = (double)(gSpaces - dSpaces) / Math.max(1, gSpaces) * 100.0;
            System.out.printf("✓ DP reduces total extra spaces by %.2f%%%n", improvement);
        }
    }

    private static int countSpaces(String s) {
        int c = 0;
        for (char ch : s.toCharArray()) if (ch == ' ') c++;
        return c;
    }

    private static int countHyphens(String s) {
        int c = 0;
        for (char ch : s.toCharArray()) if (ch == '-') c++;
        return c;
    }
}
