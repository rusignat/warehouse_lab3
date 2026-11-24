package command.commandType;

import command.Command;
import facade.ShopFacade;

public class ChangeQuantityCommand extends Command {
    private int productID, delta;

    public ChangeQuantityCommand(ShopFacade facade, int productID, int delta) {
        super(facade);
        this.productID = productID;
        this.delta = delta;
    }
    @Override
    public void execute() {
        facade.changeQuantity(productID, delta);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() { facade.changeQuantity(productID, -delta); }
}
