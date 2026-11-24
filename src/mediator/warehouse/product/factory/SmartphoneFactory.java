package mediator.warehouse.product.factory;

import mediator.warehouse.product.Product;
import mediator.warehouse.product.typesProduct.electronics.Smartphone;
import mediator.valueProject.Price;
import mediator.valueProject.Quantity;
import mediator.valueProject.Weight;

public class SmartphoneFactory extends ProductFactory {
    @Override
    public Product createProduct(String name, int price, int quantity, double weight) {
        return new Smartphone(name, new Quantity(quantity), new Price(price), new Weight(weight));
    }
}
