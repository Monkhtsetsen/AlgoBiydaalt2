package formatter;

import org.apache.fop.hyphenation.Hyphenation;
import org.apache.fop.hyphenation.HyphenationTree;

import java.io.InputStream;

public class HyphenationLoader {

    private HyphenationTree hyphenTree;

    public HyphenationLoader(String lang) throws Exception {
        String resource = lang.equalsIgnoreCase("mn") ? "hyph_mn_MN.xml" : "hyph_en_US.xml";
        InputStream is = getClass().getClassLoader().getResourceAsStream(resource);
        if (is == null) throw new RuntimeException("Hyphenation file not found: " + resource);
        hyphenTree = new HyphenationTree();
        hyphenTree.loadPatterns(is);
    }

    /**
     * Returns hyphenated form: e.g., "hy-phen-a-tion"
     */
    public String hyphenate(String word) {
        if (word == null || word.length() < 4) return word;
        Hyphenation h = hyphenTree.hyphenate(word, 2, 2);
        if (h == null) return word;
        return String.join("-", h.getParts());
    }
}
