package handler.handlerType;

import command.Command;
import command.commandType.CreateOrderCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateOrderHandler extends Handler {

    public CreateOrderHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("create order(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() < 5) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: create order <имя клиента> <ID товара>:<Количество его> ... " +
                    "<ID товара>:<Количество его> <Доставка>");
        }

        Map<Integer, Integer> items = new HashMap<>();
        for (int i = 3; i < parametersInput.size()-1; i++) {
            List<String> item = List.of(parametersInput.get(i).split(":"));
            if (item.size() != 2) throw new IllegalArgumentException("Ошибка: товар должен указываться в формате <ID товара>:<количество>");
            items.merge(InputParse.parseToInt(item.get(0), "ID товара"), InputParse.parseToInt(item.get(1), "количество"), Integer::sum);
        }

        return new CreateOrderCommand(facade, parametersInput.get(2), items, parametersInput.getLast());
    }
}
