package mediator.warehouse.product.typesProduct.electronics;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Electronics;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class Smartphone extends Electronics {
    public Smartphone(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private Smartphone(Smartphone other) {
        super(other);
    }

    @Override
    public Product copy() {
        return new Smartphone(this);
    }
}

