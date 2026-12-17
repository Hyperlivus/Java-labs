package logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

class LineFormatter extends Formatter {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault());

    private final boolean withStackTrace;

    LineFormatter(boolean withStackTrace) {
        this.withStackTrace = withStackTrace;
    }

    @Override
    public String format(LogRecord record) {
        StringWriter result = new StringWriter();
        PrintWriter out = new PrintWriter(result);
        out.printf("%s [%s] %s - %s%n", TIME.format(record.getInstant()), record.getLevel().getName(),
                record.getLoggerName(), formatMessage(record));
        if (withStackTrace && record.getThrown() != null) {
            record.getThrown().printStackTrace(out);
        }
        return result.toString();
    }
}
