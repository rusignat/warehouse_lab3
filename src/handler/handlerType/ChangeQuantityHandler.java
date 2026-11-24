package handler.handlerType;

import command.commandType.ChangeQuantityCommand;
import command.Command;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ChangeQuantityHandler extends Handler {

    public ChangeQuantityHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("change quantity(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 4) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: change quantity <ID товара> <изменение количества>");
        }
        return new ChangeQuantityCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID товара"),
                InputParse.parseToInt(parametersInput.get(3), "изменение количества"));
    }
}
