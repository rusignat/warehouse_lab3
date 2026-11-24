package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ShowOrdersCommand extends Command {

    public ShowOrdersCommand(ShopFacade facade) {
        super(facade);
    }

    @Override
    public void execute() {
        facade.listOrder();
    }
}
