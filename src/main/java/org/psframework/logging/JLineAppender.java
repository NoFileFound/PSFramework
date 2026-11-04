
package org.psframework.logging;

// Imports
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import java.nio.charset.StandardCharsets;
import org.jline.reader.LineReader;

public class JLineAppender extends AppenderBase<ILoggingEvent> {
    private static volatile LineReader reader;
    private Encoder<ILoggingEvent> encoder;

    public static void setReader(LineReader lineReader) {
        reader = lineReader;
    }

    public void setEncoder(Encoder<ILoggingEvent> encoder) {
        this.encoder = encoder;
    }

    @Override
    public void start() {
        if (this.encoder == null) {
            addError("No encoder configured for JLineAppender");
            return;
        }

        this.encoder.setContext(getContext());
        this.encoder.start();
        super.start();
    }

    @Override
    protected void append(ILoggingEvent event) {
        String message = new String(this.encoder.encode(event), StandardCharsets.UTF_8);
        LineReader currentReader = reader;
        if (currentReader != null)
            currentReader.printAbove(message.stripTrailing());
        else
            System.out.print(message);
    }

    @Override
    public void stop() {
        if (this.encoder != null)
            this.encoder.stop();

        super.stop();
    }
}