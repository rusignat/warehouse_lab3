package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ConfirmPaymentCommand extends Command {
    private final int orderID;

    public ConfirmPaymentCommand(ShopFacade facade, int orderID) {
        super(facade);
        this.orderID = orderID;
    }

    @Override
    public void execute() {
        facade.confirmPayment(orderID);
    }
}
