package formatter;

public class HyphenUtil {
    private final HyphenationLoader loader;

    public HyphenUtil(HyphenationLoader loader) {
        this.loader = loader;
    }

    /**
     * Split a word for line-end if needed.
     * Returns {firstPart + "-", remainder} or {word, ""}
     */
    public String[] splitForLineEnd(String word, int maxLen) {
        String hyphenated = loader.hyphenate(word);
        String[] parts = hyphenated.split("-");
        StringBuilder first = new StringBuilder();
        int i = 0;
        for (; i < parts.length; i++) {
            int lenAfter = first.length() + parts[i].length() + (first.length() > 0 ? 1 : 0);
            if (lenAfter + 1 <= maxLen) { // +1 for hyphen
                if (first.length() > 0) first.append("");
                first.append(parts[i]);
            } else break;
        }
        if (first.length() == 0 || i == parts.length) return new String[]{word, ""};

        StringBuilder rem = new StringBuilder();
        for (; i < parts.length; i++) rem.append(parts[i]);
        return new String[]{first.toString() + "-", rem.toString()};
    }
}
