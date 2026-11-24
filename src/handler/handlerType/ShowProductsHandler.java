package handler.handlerType;

import command.Command;
import command.commandType.ShowProductsCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ShowProductsHandler extends Handler {

    public ShowProductsHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("show products(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 2) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: show products");
        }
        return new ShowProductsCommand(facade);
    }
}
