package handler.handlerType;

import command.Command;
import command.commandType.HelpCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class HelpHandler extends Handler {

    public HelpHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("help(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 1) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: help");
        }
        return new HelpCommand(facade);
    }
}
