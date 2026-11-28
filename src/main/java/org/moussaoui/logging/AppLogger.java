package org.moussaoui.logging;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Configuration du journal de l'application : fichier logs/application.log.
 * Niveau réglable par -Dnn.log.level=FINE (détail de toutes les méthodes internes).
 */
public final class AppLogger {

    private static final Logger LOGGER = Logger.getLogger("ma.enset.nn");

    static {
        try {
            new File("logs").mkdirs();
            FileHandler handler = new FileHandler("logs/application.log", true);
            handler.setFormatter(new Formatter() {
                private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

                @Override
                public String format(LogRecord r) {
                    return String.format("%s [%-7s] %s%n", LocalDateTime.now().format(fmt),
                            r.getLevel(), r.getMessage());
                }
            });
            Level level = Level.parse(System.getProperty("nn.log.level", "INFO"));
            handler.setLevel(level);
            LOGGER.setLevel(level);
            LOGGER.addHandler(handler);
            LOGGER.setUseParentHandlers(false);
        } catch (IOException e) {
            System.err.println("Journal fichier indisponible : " + e.getMessage());
        }
    }

    private AppLogger() {
    }

    public static Logger get() {
        return LOGGER;
    }
}
