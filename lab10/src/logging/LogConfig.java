package logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.*;

public class LogConfig {
    public static final Level LOGGER_LEVEL = Level.FINE;
    public static final Level FILE_LEVEL = Level.FINE;
    public static final Level CONSOLE_LEVEL = Level.WARNING;
    public static final Path LOG_FILE = Path.of("logs", "lab10.log");

    private static final String ROOT_NAME = "lab10";
    private static final Logger root = Logger.getLogger(ROOT_NAME);

    public static Logger getLogger(Class<?> type) {
        return Logger.getLogger(ROOT_NAME + "." + type.getName());
    }

    public static void init() {
        root.setUseParentHandlers(false);
        root.setLevel(LOGGER_LEVEL);

        Handler console = new ConsoleHandler();
        console.setLevel(CONSOLE_LEVEL);
        console.setFormatter(new LineFormatter(false));
        root.addHandler(console);

        try {
            Files.createDirectories(LOG_FILE.getParent());
            Handler file = new FileHandler(LOG_FILE.toString(), true);
            file.setEncoding(StandardCharsets.UTF_8.name());
            file.setLevel(FILE_LEVEL);
            file.setFormatter(new LineFormatter(true));
            root.addHandler(file);
        } catch (IOException e) {
            root.log(Level.WARNING, "Log file is unavailable, logging to console only", e);
        }
    }
}
