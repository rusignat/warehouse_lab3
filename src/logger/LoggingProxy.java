package logger;

import logger.loggerType.ConsoleLogger;
import logger.loggerType.FileLogger;
import logger.loggerType.NullLogger;
public class LoggingProxy implements ILogger {
    private ILogger currentLogger;
    private ILogFormatter formatter;
    private boolean failureReported = false;

    public LoggingProxy(ILogger logger, ILogFormatter formatter) {
        if (logger == null || formatter == null) throw new IllegalArgumentException("Ошибка: logger или formatter не могут быть null");
        currentLogger = logger;
        this.formatter = formatter;
        currentLogger.setFormatter(formatter);
    }

    @Override
    public void log(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");
        try {
            currentLogger.log(logEvent);
        } catch (RuntimeException e) {
            if (!failureReported) {
                System.err.println("Ошибка журнала: " + e.getMessage());
                failureReported = true;
            }
        }
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (this.formatter == formatter) return;
        if (formatter == null) throw new IllegalArgumentException("Ошибка: formatter не может быть null");
        this.formatter = formatter;
        currentLogger.setFormatter(formatter);
    }

    public void setLogger(ILogger newLogger) {
        if(newLogger == currentLogger) return;
        if (newLogger == null) throw new IllegalArgumentException("Ошибка: newLogger не может быть null");
        try {
            currentLogger.close();
        } catch (RuntimeException | Error closeFailure) {
            try {
                newLogger.close();
            } catch (RuntimeException | Error cleanupFailure) {
                if (cleanupFailure != closeFailure) {
                    closeFailure.addSuppressed(cleanupFailure);
                }
            }
            throw closeFailure;
        }
        currentLogger = newLogger;
        currentLogger.setFormatter(formatter);
        failureReported = false;
    }

    public void setLoggerFromString(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Ошибка: тип логгера не может быть пустым");
        }
        String[] parts = type.trim().split("\\s+", 2);
        String arguments = parts.length > 1 ? parts[1] : null;

        ILogger newLogger = switch (parts[0].toLowerCase()) {
            case "console" -> new ConsoleLogger(formatter);
            case "null" -> new NullLogger();
            case "file" -> new FileLogger(arguments, formatter);
            default -> throw new IllegalArgumentException("Ошибка: неизвестный тип логгера " + type);
        };
        setLogger(newLogger);
    }

    public void  setFormatterFromString(String type) {
        setFormatter(ILogFormatter.createFormatter(type));
    }

    @Override
    public void close() {
        if (currentLogger != null) currentLogger.close();
    }
}
