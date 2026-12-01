package logger.loggerType;

import logger.ILogFormatter;
import logger.ILogger;
import logger.LogEvent;
public class ConsoleLogger implements ILogger{
    private ILogFormatter formatter;

    public ConsoleLogger(ILogFormatter formatter) {
        if (formatter == null) throw new IllegalArgumentException("Ошибка: formatter не может быть null");
        this.formatter = formatter;
    }

    @Override
    public void log(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");
        String format = formatter.format(logEvent);
        System.out.println(format);
    }


    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (formatter == null) throw new IllegalArgumentException("Ошибка: formatter не может быть null");
        this.formatter = formatter;
    }

    @Override
    public void close() {
    }
}
