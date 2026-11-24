package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ShipOrderCommand extends Command {
    private final int orderID;

    public ShipOrderCommand(ShopFacade facade, int orderID) {
        super(facade);
        this.orderID = orderID;
    }

    @Override
    public void execute() {
        facade.shipOrder(orderID);
    }
}
