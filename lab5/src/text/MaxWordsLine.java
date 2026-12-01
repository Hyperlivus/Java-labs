package text;

import java.util.List;

public class MaxWordsLine {

    public static int countWords(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }

    /**
     * @return the line with the maximum number of words, or null if there are no lines
     */
    public static String find(List<String> lines) {
        String result = null;
        int max = -1;
        for (String line : lines) {
            int count = countWords(line);
            if (count > max) {
                max = count;
                result = line;
            }
        }
        return result;
    }
}
