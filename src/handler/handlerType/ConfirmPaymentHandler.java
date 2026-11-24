package handler.handlerType;

import command.Command;
import command.commandType.ConfirmPaymentCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ConfirmPaymentHandler extends Handler {

    public ConfirmPaymentHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("confirm payment(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 3) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: confirm payment <ID заказа>");
        }
        return new ConfirmPaymentCommand(facade, InputParse.parseToInt(parametersInput.get(2), "ID заказа"));
    }
}
