package mediator.warehouse.product.typesProduct.clothing;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Clothing;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class Jacket extends Clothing {
    public Jacket(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private Jacket(Jacket other) {
        super(other);
    }
    @Override
    public Product copy() {
        return new Jacket(this);
    }
}

