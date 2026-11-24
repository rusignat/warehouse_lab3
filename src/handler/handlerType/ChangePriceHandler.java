package handler.handlerType;

import command.commandType.ChangePriceCommand;
import command.Command;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ChangePriceHandler extends Handler {

    public ChangePriceHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("change price(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 4) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: change price <ID товара> <изменение цены>");
        }
        return new ChangePriceCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID товара"),
                InputParse.parseToInt(parametersInput.get(3), "изменение цены"));
    }
}
