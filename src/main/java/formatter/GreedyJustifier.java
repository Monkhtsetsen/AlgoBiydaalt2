package formatter;

import java.util.ArrayList;
import java.util.List;

public class GreedyJustifier {
    private final HyphenUtil hyphUtil;
    private final boolean useHyph;

    public GreedyJustifier(HyphenUtil hyphUtil, boolean useHyph) {
        this.hyphUtil = hyphUtil;
        this.useHyph = useHyph;
    }

    public String justify(String text, int width) {
        String[] words = text.split("\\s+");
        StringBuilder result = new StringBuilder();
        List<String> line = new ArrayList<>();
        int len = 0;
        String splitRemain = "";

        for (String w : words) {
            if (!splitRemain.isEmpty()) { w = splitRemain; splitRemain = ""; }
            if (useHyph && w.length() > width) {
                String[] split = hyphUtil.splitForLineEnd(w, width - len);
                w = split[0]; splitRemain = split[1];
            }
            int space = line.isEmpty() ? 0 : 1;
            if (len + space + w.length() <= width) {
                if (space > 0) len++; // space
                line.add(w); len += w.length();
            } else {
                result.append(String.join(" ", line)).append("\n");
                line.clear(); len = 0;
                if (!splitRemain.isEmpty()) { line.add(splitRemain); len = splitRemain.length(); splitRemain = ""; }
                else { line.add(w); len = w.length(); }
            }
        }
        if (!line.isEmpty()) result.append(String.join(" ", line));
        return result.toString();
    }
}
