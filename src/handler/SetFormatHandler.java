package handler;

import command.Command;
import command.SetFormatCommand;
import facade.ShopFacade;

import java.util.List;

public class SetFormatHandler extends Handler {

    public SetFormatHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("set_format(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 2) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: set_format <text|json|csv>");
        }
        return new SetFormatCommand(facade, parametersInput.get(1));
    }
}
