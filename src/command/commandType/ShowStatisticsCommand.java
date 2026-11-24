package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ShowStatisticsCommand extends Command {

    public ShowStatisticsCommand(ShopFacade facade) {
        super(facade);
    }

    @Override
    public void execute() {
        facade.getStatistic();
    }
}
