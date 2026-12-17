package files;

import logging.LogConfig;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileManager {
    private static final Logger logger = LogConfig.getLogger(FileManager.class);

    public static List<String> readLines(String path) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(openReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        logger.log(Level.FINE, "Read {0} lines from {1}", new Object[]{lines.size(), path});
        return lines;
    }

    public static Reader openReader(String path) throws IOException {
        return new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);
    }

    public static Writer openWriter(String path) throws IOException {
        return new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8);
    }

    public static void copy(Reader from, Writer to) throws IOException {
        try (Reader in = new BufferedReader(from); Writer out = new BufferedWriter(to)) {
            char[] buffer = new char[4096];
            int read;
            long total = 0;
            while ((read = in.read(buffer, 0, buffer.length)) != -1) {
                out.write(buffer, 0, read);
                total += read;
                logger.log(Level.FINEST, "Copied block of {0} characters", read);
            }
            logger.log(Level.FINE, "Copied {0} characters", total);
        }
    }
}
