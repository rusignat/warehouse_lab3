package handler.handlerType;

import command.Command;
import command.commandType.MoveProductCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class MoveProductHandler extends Handler {

    public MoveProductHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("move product to(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 6) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: move product to <ID товара> <ID старого склада> <ID нового склада>");
        }

        return new MoveProductCommand(facade, InputParse.parseToInt(parametersInput.get(3), "ID товара"),
                InputParse.parseToInt(parametersInput.get(4), "ID старого склада"),
                InputParse.parseToInt(parametersInput.get(5), "ID нового склада"));
    }

}
