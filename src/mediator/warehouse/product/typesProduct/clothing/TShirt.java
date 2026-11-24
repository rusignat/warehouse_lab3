package mediator.warehouse.product.typesProduct.clothing;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.core.Clothing;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class TShirt extends Clothing {
    public TShirt(String name, Quantity quantity, Price price, Weight weight) {
        super(name, quantity, price, weight);
    }

    private TShirt(TShirt other) {
        super(other);
    }

    @Override
    public Product copy() {
        return new TShirt(this);
    }
}
