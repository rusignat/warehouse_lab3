package handler;

import command.Command;
import command.SetLoggerCommand;
import facade.ShopFacade;

import java.util.List;

public class SetLoggerHandler extends Handler {

    public SetLoggerHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("set_logger(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() < 2 || parametersInput.size() > 3) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: set_logger <console|file|null> [имя файла]");
        }
        return new SetLoggerCommand(facade, String.join(" ", parametersInput.subList(1, parametersInput.size())));
    }
}