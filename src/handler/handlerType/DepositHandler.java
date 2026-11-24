package handler.handlerType;

import command.Command;
import command.commandType.DepositCustomerCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class DepositHandler extends Handler {

    public DepositHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("deposit(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 3) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: deposit <имя клиента> <сумма>");
        }
        return new DepositCustomerCommand(facade, parametersInput.get(1), InputParse.parseToInt(parametersInput.get(2), "сумма пополнения")
        );
    }
}

