package logger.formatter;

import logger.ILogFormatter;
import logger.LogEvent;
public class CsvFormatter implements ILogFormatter{
    @Override
    public String format(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");
        String formattedTime = logEvent.getTimestamp().replace('T', ' ');

        return String.format("%s;%s;%s;%s", replacedWithSpace(formattedTime),
                replacedWithSpace(logEvent.getLevel().getTitle()), replacedWithSpace(logEvent.getSource().getTitle()),
                replacedWithSpace(logEvent.getMessage()));
    }

    private String replacedWithSpace(String value) {
        return value.replace(';', ' ').replace('\r', ' ').replace('\n', ' ');
    }
}
