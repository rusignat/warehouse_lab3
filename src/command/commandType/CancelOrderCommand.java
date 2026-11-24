package command.commandType;

import command.Command;
import facade.ShopFacade;


public class CancelOrderCommand extends Command {
    private final int orderID;

    public CancelOrderCommand(ShopFacade facade, int orderID) {
        super(facade);
        this.orderID = orderID;
    }

    @Override
    public void execute() {
        facade.cancelOrder(orderID);
    }
}