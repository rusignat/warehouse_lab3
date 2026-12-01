package logger;

public interface ILogger extends AutoCloseable{
    void log(LogEvent logEvent);
    void setFormatter(ILogFormatter formatter);

    @Override
    void close();
}
