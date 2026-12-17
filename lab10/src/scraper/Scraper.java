package scraper;

import logging.LogConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Scraper {
    private static final Logger logger = LogConfig.getLogger(Scraper.class);

    private final URL url;

    public Scraper(URL url) {
        this.url = url;
    }

    public record TagStatistic(String name, int count) {}

    public static final Comparator<TagStatistic> BY_NAME =
            Comparator.comparing(TagStatistic::name);

    public static final Comparator<TagStatistic> BY_COUNT =
            Comparator.comparingInt(TagStatistic::count).thenComparing(TagStatistic::name);

    public List<TagStatistic> scrap() throws IOException {
        logger.log(Level.INFO, "Loading {0}", url);
        Map<String, Integer> counts = new HashMap<>();

        try (BufferedReader reader = openConnection()) {
            StringBuilder tag = null;
            int chr;
            while ((chr = reader.read()) != -1) {
                if (chr == '<') {
                    tag = new StringBuilder();
                } else if (tag != null) {
                    if (Character.isLetterOrDigit(chr) || (chr == '-' && !tag.isEmpty())) {
                        tag.append((char) chr);
                        continue;
                    }
                    if (!tag.isEmpty() && Character.isLetter(tag.charAt(0))) {
                        logger.log(Level.FINEST, "Found tag {0}", tag);
                        counts.merge(tag.toString().toLowerCase(), 1, Integer::sum);
                    }
                    tag = null;
                }
            }
        }

        List<TagStatistic> result = new ArrayList<>();
        counts.forEach((name, count) -> result.add(new TagStatistic(name, count)));
        logger.log(Level.FINE, "Found {0} different tags", result.size());
        return result;
    }

    private BufferedReader openConnection() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "lab5-scraper/1.0");
        logger.log(Level.FINE, "Response code: {0}", connection.getResponseCode());
        return new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
    }
}
