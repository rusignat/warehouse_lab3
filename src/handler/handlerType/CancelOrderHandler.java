package handler.handlerType;

import command.commandType.CancelOrderCommand;
import command.Command;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class CancelOrderHandler extends Handler {

    public CancelOrderHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("cancel order(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 3) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: cancel order <ID заказа>");
        }
        return new CancelOrderCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID заказа"));
    }
}
