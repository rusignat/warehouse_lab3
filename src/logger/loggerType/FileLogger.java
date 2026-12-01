package logger.loggerType;

import logger.ILogFormatter;
import logger.ILogger;
import logger.LogEvent;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileLogger implements ILogger {
    private final BufferedWriter writer;
    private ILogFormatter formatter;
    private boolean closes = false;

    public FileLogger(String fileName, ILogFormatter formatter) {
        if (fileName == null || fileName.isBlank()) throw new IllegalArgumentException("Ошибка: имя файла не может быть пустым");
        if (formatter == null) throw new IllegalArgumentException("Ошибка: formatter не может быть null");
        this.formatter = formatter;

        try {
            this.writer = Files.newBufferedWriter(Path.of(fileName), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка: не удалось открыть файл журнала " + fileName, e);
        }
    }

    @Override
    public void log(LogEvent logEvent) {
        if (logEvent == null) throw new IllegalArgumentException("Ошибка: logEvent не может быть null");
        if (closes) throw new IllegalArgumentException("Ошибка: файл уже закрыт");
        try {
            writer.write(formatter.format(logEvent));
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка: не удалось записать в файл журнала", e);
        }
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (formatter == null) throw new IllegalArgumentException("Ошибка: formatter не может быть null");
        this.formatter = formatter;
    }

    @Override
    public void close() {
        if (closes) return;
        closes = true;
        try {
            writer.close();
        } catch (IOException e) {
            throw new UncheckedIOException("Ошбика: не удалось закрыть файл", e);
        }
    }
}