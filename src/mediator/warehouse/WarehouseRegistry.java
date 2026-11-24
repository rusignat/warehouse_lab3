package mediator.warehouse;

import mediator.warehouse.product.Product;

import java.util.*;

public class WarehouseRegistry {
    private final Map<Integer, Warehouse> warehouses = new LinkedHashMap<>();

    public void addWarehouses(List<Warehouse> newWarehouses) {
        for (Warehouse warehouse : newWarehouses) {
            if (warehouses.containsKey(warehouse.getWarehouseId())) {
                continue;
            }
            warehouses.put(warehouse.getWarehouseId(), warehouse);
        }
    }

    public Warehouse getWarehouse(int warehouseID) {
        Warehouse foundWarehouse = warehouses.get(warehouseID);
        if (foundWarehouse == null) {
            throw new IllegalArgumentException("Ошибка: данного склада не существует");
        }
        return foundWarehouse;
    }

    public Warehouse getDefaultWarehouse(){
        if (warehouses.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: Список склада пуст");
        }
        return warehouses.values().iterator().next();
    }

    public Collection<Warehouse> getAllWarehouse() {
        return Collections.unmodifiableCollection(warehouses.values());
    }

    public List<Warehouse> findProductWarehouses(int productID) {
        List<Warehouse> foundWarehouses = new ArrayList<>();
        for (Warehouse warehouse : warehouses.values()) {
            if (warehouse.contains(productID)) {
                foundWarehouses.add(warehouse);
            }
        }
        return foundWarehouses;
    }

    public Product findProductNameWarehouse(String name) {
        for (Warehouse warehouse: warehouses.values()) {
            Product product = warehouse.findByName(name);
            if (product != null) {
                return product;
            }
        }
        return null;
    }
}
