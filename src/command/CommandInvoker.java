package command;

public class CommandInvoker {
    private final CommandHistory history;

    public CommandInvoker(CommandHistory history) {
        if (history == null) throw new IllegalArgumentException("Ошибка: история команд не может быть null");
        this.history = history;
    }

    public void executeCommand(Command command) {
        command.execute();
        if (command.isUndoable()) {
            history.push(command);
        }
    }
}