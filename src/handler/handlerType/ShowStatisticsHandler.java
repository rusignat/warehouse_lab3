package handler.handlerType;

import command.Command;
import command.commandType.ShowStatisticsCommand;
import facade.ShopFacade;
import handler.Handler;
import handler.InputParse;

import java.util.List;

public class ShowStatisticsHandler extends Handler {

    public ShowStatisticsHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.trim().toLowerCase().matches("show statistics(\\s.*)?");
    }

    @Override
    protected Command createCommand(String input) {
        List<String> parametersInput = InputParse.parseTokens(input);
        if (parametersInput.size() != 2) {
            throw new IllegalArgumentException("Ошибка: неправильный формат: show statistics");
        }
        return new ShowStatisticsCommand(facade);
    }
}
