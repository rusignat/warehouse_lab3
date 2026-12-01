package mediator.warehouse;

import logger.*;
import logger.loggerType.NullLogger;
import mediator.Mediator;
import mediator.warehouse.product.Product;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Warehouse {
    private Mediator mediator;
    private final Map<Integer, Product> activeProducts = new HashMap<>();
    private final Map<Integer, Product> archiveProducts = new HashMap<>();
    private final int warehouseId;
    private final int maxSize;
    private final String nameWarehouse;
    private ILogger logger = new NullLogger();

    private static int nextId = 1;

    public Warehouse(int maxSize, String nameWarehouse) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("Ошибка: Склад не может иметь размер меньше 1");
        }
        this.warehouseId = nextId;
        nextId++;
        this.maxSize = maxSize;
        this.nameWarehouse = nameWarehouse;
    }

    public void addProduct (Product product) {
        putProduct(product);
        if (mediator != null) mediator.notifyProductAdded(this, product);
        log(Source.WAREHOUSE, "Товар " + product.getName() + " (ID " + product.getId() + ") добавлен на склад " + nameWarehouse + ", остаток " + product.getQuantity().getValue());
    }

    private void putProduct(Product product) {
        if (activeProducts.size() >= maxSize) {
            throw new IllegalArgumentException("Ошибка: Склад уже заполнен");
        }
        if (activeProducts.containsKey(product.getId())) {
            throw new IllegalArgumentException("Ошибка: Товар с таким ID уже есть на складе");
        }
        activeProducts.put(product.getId(), product);
    }

    public void removeProduct (Product product) {
        if (product == null) throw new IllegalArgumentException("Ошибка: товар не может быть null");
        if (!contains(product.getId())) {
            throw new IllegalArgumentException("Ошибка: данного товара нет на складе");
        }
        if (mediator != null) mediator.notifyProductRemoving(this, product);
        removeProductOfWarehouse(product);
        log(Source.WAREHOUSE, "Товар " + product.getName() + " (ID " + product.getId() + ") удалён со склада " + nameWarehouse);
    }

    public Product findById (int id) {
        Product product = activeProducts.get(id);
        if (product == null) product = archiveProducts.get(id);
        return product;
    }

    public Product findByName (String name) {
        for (Product product : activeProducts.values()) {
            if (product.getName().equalsIgnoreCase(name.trim())) {
                return product;
            }
        }
        return null;
    }

    public boolean contains(int productId) {
        return activeProducts.containsKey(productId) || archiveProducts.containsKey(productId);
    }

    public void changePrice(int productId, int delta) {
        Product product = activeProducts.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Ошибка: Товар с ID " + productId + " не найден на складе");
        }
        int oldPrice = product.getPrice().getValue();
        product.changePrice(delta);
        if (mediator != null) mediator.notifyPriceChanged(product, delta);
        log(Source.PRICE, "цена продукта: " + product.getName() + "изменилась с " + oldPrice + " на " + product.getPrice().getValue());
    }

    public void changeQuantity(int id, int delta) {
        Product product = activeProducts.get(id);
        if (product == null && archiveProducts.containsKey(id)) {
            product = archiveProducts.get(id);
            activeProducts.put(id, product);
            archiveProducts.remove(id);
            if (activeProducts.size() > maxSize) {
                System.out.println("Из-за отмены заказа с ID " + id + " склад перегружен");
            }
        }
        if (product == null) {
            throw new IllegalArgumentException("Ошибка: Товар с ID " + id + " не найден на складе");
        }
        product.changeQuantity(delta);
        log(Source.WAREHOUSE, "Остаток товара " + product.getName() + " на складе " + nameWarehouse + " изменён на " + delta + ", теперь " + product.getQuantity().getValue());

        if (product.getQuantity().getValue() == 0) {
            archiveProducts.put(id, product);
            activeProducts.remove(id);
        }
    }

    public void moveProduct(Warehouse other, int id) {
        if (other == this) return;
        Product product = this.activeProducts.get(id);
        if (product == null) throw new IllegalArgumentException("Ошибка: товара с таким ID нет на складе");
        other.putProduct(product);
        this.removeProductOfWarehouse(product);
        if (mediator != null) mediator.notifyProductMoved(this, other, product);
        log(Source.WAREHOUSE, "Товар " + product.getName() + " (ID " + product.getId() + ") перемещён со склада " + nameWarehouse + " на склад " + other.getNameWarehouse());
    }

    private void removeProductOfWarehouse(Product product) {
        activeProducts.remove(product.getId());
        archiveProducts.remove(product.getId());
    }

    public void setLogger(ILogger logger) {
        if (logger == null) throw new IllegalArgumentException("Ошибка: logger не может быть null");
        this.logger = logger;
    }

    private void log(Source source, String message) {
        logger.log(new LogEvent(Level.INFO, source, message));
    }

    public int getWarehouseId() {return warehouseId;}
    public String getNameWarehouse() {return nameWarehouse;}

    public void setMediator(Mediator mediator) {this.mediator = mediator;}

    public Collection<Product> getActiveProducts() {return Collections.unmodifiableCollection(activeProducts.values());}
    public Collection<Product> getArchiveProducts() {return Collections.unmodifiableCollection(archiveProducts.values());}

    @Override
    public String toString() {
        return "ID: " + warehouseId + " name: " + nameWarehouse + " max size: " + maxSize
                + " active products: " + getActiveProducts() + " archive products: " + getArchiveProducts();
    }
}