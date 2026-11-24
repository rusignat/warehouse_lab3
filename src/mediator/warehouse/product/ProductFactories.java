package mediator.warehouse.product;

import mediator.warehouse.product.factory.ProductFactory;

import java.util.HashMap;
import java.util.Map;

public class ProductFactories {
    private final Map<String, ProductFactory> productFactories = new HashMap<>();

    public void addProductFactories(String type, ProductFactory productFactory) {
        if (type == null || productFactory == null) throw new IllegalArgumentException("type или фабрика не могут быть null");

        String typeLower = type.toLowerCase().trim();
        if (productFactories.containsKey(typeLower)) throw new IllegalArgumentException("Ошибка: Данный type уже есть в списке фабрик");
        if (productFactories.containsValue(productFactory)) throw new IllegalArgumentException("Ошибка: Данная фабрика уже существует под другим type");

        productFactories.put(typeLower, productFactory);
    }

    public ProductFactory getFactory(String type) {
        if (type == null) throw new IllegalArgumentException("Ошибка: type не может быть null");

        String typeLower = type.toLowerCase().trim();
        if (!productFactories.containsKey(typeLower)) throw new IllegalArgumentException("Ошибка: такого type нет в списке фабрик");

        return productFactories.get(typeLower);
    }

}
