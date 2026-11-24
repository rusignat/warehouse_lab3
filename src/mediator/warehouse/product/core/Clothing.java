package mediator.warehouse.product.core;

import mediator.warehouse.product.Product;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;


public abstract class Clothing extends Product {
    public Clothing(String name, Quantity quantity, Price price, Weight weight) {
        super(name, "Clothing", quantity, price, weight);
    }

    protected Clothing(Clothing other) {
        super(other);
    }
}
