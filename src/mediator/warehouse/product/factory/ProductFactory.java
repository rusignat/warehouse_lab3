package mediator.warehouse.product.factory;

import mediator.warehouse.product.Product;

public abstract class ProductFactory {
    public abstract Product createProduct(String name, int price, int quantity, double weight);
}
