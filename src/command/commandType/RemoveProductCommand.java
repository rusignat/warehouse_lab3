package command.commandType;

import command.Command;
import facade.ShopFacade;
import mediator.warehouse.product.Product;

public class RemoveProductCommand extends Command {
    private final int productID, warehouseID;
    private Product removeProduct;

    public RemoveProductCommand(ShopFacade facade, int productID, int warehouseID) {
        super(facade);
        this.productID = productID;
        this.warehouseID = warehouseID;
    }

    @Override
    public void execute() {
        removeProduct = facade.removeProduct(productID, warehouseID);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() {
        facade.returnProduct(removeProduct, warehouseID);
    }
}
