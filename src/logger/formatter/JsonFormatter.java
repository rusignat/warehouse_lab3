package logger.formatter;

import logger.ILogFormatter;
import logger.LogEvent;
public class JsonFormatter implements ILogFormatter{
    @Override
    public String format(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");

        return String.format("{\"timestamp\":\"%s\",\"level\":\"%s\",\"source\":\"%s\",\"message\":\"%s\"}",
                shielJson(logEvent.getTimestamp()), shielJson(logEvent.getLevel().getTitle()), shielJson(logEvent.getSource().getTitle()), shielJson(logEvent.getMessage()));
    }

    private String shielJson(String value) {
        StringBuilder sb = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }
}