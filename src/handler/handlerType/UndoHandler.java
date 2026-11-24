package handler.handlerType;

import command.Command;
import command.CommandHistory;
import command.commandType.UndoCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class UndoHandler extends Handler {
    private final CommandHistory history;

    public UndoHandler(ShopFacade facade, CommandHistory history) {
        super(facade);
        this.history = history;
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("undo(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 1) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: undo");
        }
        return new UndoCommand(facade, history);
    }
}
