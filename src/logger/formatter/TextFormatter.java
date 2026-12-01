package logger.formatter;

import logger.ILogFormatter;
import logger.LogEvent;
public class TextFormatter implements ILogFormatter{
    @Override
    public String format(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");
        String formattedTime = logEvent.getTimestamp().replace('T', ' ');

        return String.format("[%s] [%s] [%s] %s", formattedTime, logEvent.getLevel().getTitle(),
                logEvent.getSource().getTitle(), logEvent.getMessage());
    }
}
