package mediator.warehouse.product.core;

import mediator.warehouse.product.Product;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public abstract class Electronics extends Product {
    public Electronics(String name, Quantity quantity, Price price, Weight weight) {
        super(name, "Electronics", quantity, price, weight);
    }

    protected Electronics(Electronics other) {
        super(other);
    }
}
