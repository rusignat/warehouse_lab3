package logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class LogEvent {
    private final String timestamp;
    private final Level level;
    private final Source source;
    private final String message;

    public LogEvent(String timestamp, Level level, Source source, String message) {
        if (timestamp == null || level == null || source == null || message == null) {
            throw new IllegalArgumentException("Ошибка: Все поля должны быть заполнены");
        }
        this.timestamp = timestamp;
        this.level = level;
        this.source = source;
        this.message = message;
    }

    public LogEvent(Level level, Source source, String message) {
        if (level == null || source == null || message == null) {
            throw new IllegalArgumentException("Ошибка: Все поля должны быть заполнены");
        }
        timestamp = getCurrentTimestamp();
        this.level = level;
        this.source = source;
        this.message = message;
    }

    public LogEvent(LogEvent other) {
        if (other == null) {
            throw new IllegalArgumentException("Ошибка: копируемое событие не может быть null");
        }
        this.timestamp = other.timestamp;
        this.level = other.level;
        this.source = other.source;
        this.message = other.message;
    }

    public LogEvent copy() {
        return new LogEvent(this);
    }

    public static String getCurrentTimestamp() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
    public String getTimestamp() {return timestamp;}
    public Level getLevel() {return level;}
    public Source getSource() {return source;}
    public String getMessage() {return message;}

}
