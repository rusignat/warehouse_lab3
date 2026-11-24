package command.commandType;

import command.Command;
import facade.ShopFacade;

public class MoveProductCommand extends Command {
    private final int productId, oldWarehouseID, newWarehouseID;

    public MoveProductCommand(ShopFacade facade, int productId, int oldWarehouseID, int newWarehouseID) {
        super(facade);
        this.productId = productId;
        this.newWarehouseID = newWarehouseID;
        this.oldWarehouseID = oldWarehouseID;

    }

    @Override
    public void execute() {
        facade.moveProduct(productId, newWarehouseID, oldWarehouseID);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() { facade.moveProduct(productId, oldWarehouseID, newWarehouseID); }
}

