package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ShowProductsCommand extends Command {

    public ShowProductsCommand(ShopFacade facade) {
        super(facade);
    }

    @Override
    public void execute() {
        facade.listProduct();
    }
}
