package mediator.warehouse.product.core;

import mediator.warehouse.product.Product;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public abstract class Food extends Product {
    public Food(String name, Quantity quantity, Price price, Weight weight) {
        super(name, "Food", quantity, price, weight);
    }

    protected Food (Food other) {
        super(other);
    }
}
