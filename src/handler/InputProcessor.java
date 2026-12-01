package handler;

import command.Command;
import command.CommandInvoker;
import logger.ILogger;
import logger.Level;
import logger.LogEvent;
import logger.Source;

public class InputProcessor {
    private final Handler handler;
    private final CommandInvoker invoker;
    private final ILogger logger;

    public InputProcessor(Handler handler, CommandInvoker invoker, ILogger logger) {
        if (handler == null || invoker == null || logger == null) {
            throw new IllegalArgumentException("Ошибка: handler, invoker и logger не могут быть null");
        }
        this.handler = handler;
        this.invoker = invoker;
        this.logger = logger;
    }

    public void processInput(String line) {
        try {
            Command command = handler.handle(line);
            if (command.isLoggable()) {
                logger.log(new LogEvent(Level.INFO, Source.USER, line.trim()));
            }
            invoker.executeCommand(command);
        } catch (RuntimeException e) {
            String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            System.out.println(message);
            logger.log(new LogEvent(Level.ERROR, Source.ERROR, message));
        }
    }
}