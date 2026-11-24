package command.commandType;

import command.Command;
import facade.ShopFacade;
import mediator.warehouse.product.Product;

public class AddProductCommand extends Command {
    private final String type, name;
    private final int price, quantity;
    private final double weight;
    private Product addProduct;

    public AddProductCommand(ShopFacade facade, String type, String name, int price, int quantity, double weight) {
        super(facade);
        this.type = type;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.weight = weight;
    }

    @Override
    public void execute() {
        addProduct = facade.addProduct(type, name, price, quantity, weight);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() {
        facade.removeProduct(addProduct.getId());
    }
}
