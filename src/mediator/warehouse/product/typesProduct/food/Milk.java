package mediator.warehouse.product.typesProduct.food;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Food;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class Milk extends Food {
    public Milk(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private Milk(Milk other) {
        super(other);
    }

    @Override
    public Product copy() {
        return new Milk(this);
    }
}
