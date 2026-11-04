package org.psframework.logging;

// Imports
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.fusesource.jansi.Ansi;

public class LoggerEncoder extends PatternLayoutEncoder {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.of("Asia/Tokyo"));

    /**
     * The main function to colorize the logging event.
     * @param event The logging event.
     * @return The formatted message.
     */
    @Override
    public byte[] encode(ILoggingEvent event) {
        StringBuilder output = new StringBuilder();
        output.append(Ansi.ansi().fg(Ansi.Color.WHITE).a("[" + TIME_FORMAT.format(Instant.ofEpochMilli(event.getTimeStamp())) + "]").reset());
        Ansi.Color color = switch (event.getLevel().toInt()) {
            case Level.INFO_INT -> Ansi.Color.GREEN;
            case Level.WARN_INT -> Ansi.Color.YELLOW;
            case Level.ERROR_INT -> Ansi.Color.RED;
            case Level.DEBUG_INT -> Ansi.Color.MAGENTA;
            case Level.TRACE_INT -> Ansi.Color.BLACK;
            default -> Ansi.Color.DEFAULT;
        };

        output.append(Ansi.ansi().fg(color).a("[" + event.getLevel() + "]").reset());
        output.append(Ansi.ansi().fgDefault().a(" " + event.getFormattedMessage()).reset());
        output.append(System.lineSeparator());
        if (event.getThrowableProxy() != null) {
            output.append(ThrowableProxyUtil.asString(event.getThrowableProxy()));
            output.append(System.lineSeparator());
        }

        return output.toString().getBytes(StandardCharsets.UTF_8);
    }
}