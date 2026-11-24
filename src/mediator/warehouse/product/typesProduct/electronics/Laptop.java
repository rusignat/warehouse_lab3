package mediator.warehouse.product.typesProduct.electronics;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Electronics;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;


public class Laptop extends Electronics {
    public Laptop(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private Laptop(Laptop other) {
        super(other);
    }

    @Override
    public Product copy() {
        return new Laptop(this);
    }
}
