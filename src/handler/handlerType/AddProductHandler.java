package handler.handlerType;

import command.commandType.AddProductCommand;
import command.Command;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class AddProductHandler extends Handler {

    public AddProductHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("add product(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 7) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: add product <тип> \"название\" <цена> <количество> <вес>");
        }
        return new AddProductCommand(facade, parametersInput.get(2), parametersInput.get(3),
                InputParse.parseToInt(parametersInput.get(4), "цена"),
                InputParse.parseToInt(parametersInput.get(5), "количество"),
                InputParse.parseToDouble(parametersInput.get(6), "вес"));
    }
}
