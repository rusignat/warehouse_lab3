package mediator.warehouse.product.factory;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.typesProduct.clothing.TShirt;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class TShirtFactory extends ProductFactory {
    @Override
    public Product createProduct(String name, int price, int quantity, double weight) {
        return new TShirt(name, new Quantity(quantity), new Price(price), new Weight(weight));
    }
}