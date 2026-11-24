package handler.handlerType;

import command.Command;
import command.commandType.ShipOrderCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ShipOrderHandler extends Handler {

    public ShipOrderHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("ship order(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 3) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: ship order <ID заказа>");
        }
        return new ShipOrderCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID заказа"));
    }
}
