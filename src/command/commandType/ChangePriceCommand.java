package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ChangePriceCommand extends Command {
    private int productID, delta;

    public ChangePriceCommand(ShopFacade facade, int productID, int delta) {
        super(facade);
        this.productID = productID;
        this.delta = delta;
    }
    @Override
    public void execute() {
        facade.changePrice(productID, delta);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() { facade.changePrice(productID, -delta); }
}
