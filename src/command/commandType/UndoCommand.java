package command.commandType;

import command.Command;
import command.CommandHistory;
import facade.ShopFacade;

public class UndoCommand extends Command {
    private final CommandHistory history;

    public UndoCommand(ShopFacade facade, CommandHistory history) {
        super(facade);
        if (history == null) throw new IllegalArgumentException("Ошибка: история команд не может быть null");
        this.history = history;
    }

    @Override
    public void execute() {
        history.undo();
    }
}