package logger;

import logger.formatter.CsvFormatter;
import logger.formatter.JsonFormatter;
import logger.formatter.TextFormatter;
public interface ILogFormatter {
    String format(LogEvent logEvent);

    static ILogFormatter createFormatter(String type) {
        if (type == null) throw new IllegalArgumentException("Ошибка: type не может быть null");

        return switch (type.trim().toLowerCase()) {
            case "text" -> new TextFormatter();
            case "csv" -> new CsvFormatter();
            case "json" -> new JsonFormatter();
            default -> throw new IllegalArgumentException("Ошибка: Такого type не существует");
        };
    }
}
