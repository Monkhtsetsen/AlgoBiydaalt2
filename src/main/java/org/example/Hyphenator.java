import java.io.*;
package org.example;
public class Hyphenator {

    private final String dict; // /usr/share/hunspell/mn_MN эсвэл en_US

    public Hyphenator(String dict) {
        this.dict = dict;
    }

    // үг hyphenate хийх
    public String hyphenate(String word) {
        try {
            ProcessBuilder pb = new ProcessBuilder("hunspell", "-d", dict);
            Process process = pb.start();

            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            writer.write(word + "\n");
            writer.flush();
            writer.close();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("&") || line.startsWith("#") || line.startsWith("*")) {
                    continue; // suggestions ignored
                }
                if (line.startsWith("+")) {
                    sb.append(line.substring(2).replace("=", "-"));
                }
            }

            process.waitFor();
            return sb.length() > 0 ? sb.toString() : word;

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return word;
    }
}
