package logger.loggerType;

import logger.ILogFormatter;
import logger.ILogger;
import logger.LogEvent;
public class NullLogger implements ILogger {

    @Override
    public void log(LogEvent logEvent) {
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
    }

    @Override
    public void close() {
    }
}
