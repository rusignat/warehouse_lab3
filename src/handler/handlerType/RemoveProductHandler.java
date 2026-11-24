package handler.handlerType;

import command.Command;
import command.commandType.RemoveProductCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class RemoveProductHandler extends Handler {

    public RemoveProductHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("remove product(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 4) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: remove product <ID товара> <ID склада>");
        }

        return new RemoveProductCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID товара"),
                InputParse.parseToInt(parametersInput.get(3), "ID склада"));
    }
}
