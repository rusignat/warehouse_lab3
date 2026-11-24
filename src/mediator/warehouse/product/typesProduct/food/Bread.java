package mediator.warehouse.product.typesProduct.food;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Food;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class Bread extends Food {
    public Bread(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private Bread(Bread other) {
        super(other);
    }

    @Override
    public Product copy() {
        return new Bread(this);
    }
}
