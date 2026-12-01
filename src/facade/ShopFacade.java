package facade;

import logger.ILogger;
import logger.LoggingProxy;
import mediator.Mediator;
import mediator.order.Order;
import mediator.order.OrderManager;
import mediator.order.OrderStatistic;
import mediator.payment.PaymentService;
import mediator.warehouse.Warehouse;
import mediator.warehouse.WarehouseRegistry;
import mediator.warehouse.product.Product;
import mediator.warehouse.product.ProductFactories;

import java.util.List;
import java.util.Map;

public class ShopFacade {
    private Mediator mediator;
    private WarehouseRegistry warehouseRegistry;
    private OrderManager orderManager;
    private PaymentService paymentService;
    private ProductFactories productFactories;
    private final ILogger logger;

    public ShopFacade(WarehouseRegistry warehouseRegistry, OrderManager orderManager, PaymentService paymentService, ProductFactories productFactories, Mediator mediator, ILogger logger) {
        if (logger == null) throw new IllegalArgumentException("Ошибка: logger не может быть null");
        this.warehouseRegistry = warehouseRegistry;
        this.orderManager = orderManager;
        this.paymentService = paymentService;
        this.productFactories = productFactories;
        this.mediator = mediator;
        this.logger = logger;
    }

    public Product addProduct(String type, String name, int price, int quantity, double weight) {
        Warehouse warehouse = warehouseRegistry.getDefaultWarehouse();
        Product product = productFactories.getFactory(type).createProduct(name, price, quantity, weight);
        warehouse.addProduct(product);
        return product;
    }

    public Product addProduct(int warehouseID, String type, String name, int price, int quantity, double weight) {
        Warehouse warehouse = warehouseRegistry.getWarehouse(warehouseID);
        Product product = productFactories.getFactory(type).createProduct(name, price, quantity, weight);
        warehouse.addProduct(product);
        return product;
    }

    public void returnProduct(Product product, int warehouseID) {
        warehouseRegistry.getWarehouse(warehouseID).addProduct(product);
    }

    public Product changePrice(int productID, int delta) {
        List<Warehouse> warehousesOfProduct = warehouseRegistry.findProductWarehouses(productID);
        if (warehousesOfProduct.isEmpty()) throw new IllegalArgumentException("Ошибка: товар не найден");

        for (Warehouse warehouse : warehousesOfProduct) {
            warehouse.changePrice(productID, delta);
        }

        return warehousesOfProduct.get(0).findById(productID);
    }

    public Product changeQuantity(int productID, int delta) {
        List<Warehouse> warehousesOfProduct = warehouseRegistry.findProductWarehouses(productID);
        if (warehousesOfProduct.isEmpty()) throw new IllegalArgumentException("Ошибка: товар не найден");


        for (Warehouse warehouse : warehousesOfProduct) {
            warehouse.changeQuantity(productID, delta);
        }

        return warehousesOfProduct.get(0).findById(productID);
    }

    public Product moveProduct(int productID, int newWarehouseID, int oldWarehouseID) {
        mediator.moveProduct(oldWarehouseID, newWarehouseID, productID);
        return warehouseRegistry.getWarehouse(newWarehouseID).findById(productID);
    }

    public Product removeProduct(int productID, int warehouseID) {
        Warehouse warehouse = warehouseRegistry.getWarehouse(warehouseID);
        Product product = warehouse.findById(productID);
        if (product == null) {
            throw new IllegalArgumentException("Ошибка: товара с ID " + productID + " нет на складе " + warehouse.getNameWarehouse());
        }
        warehouse.removeProduct(product);
        return product;
    }

    public void removeProduct(int productID) {
        List<Warehouse> holders = warehouseRegistry.findProductWarehouses(productID);
        if (holders.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: товара с ID " + productID + " нет на складах");
        }
        if (holders.size() > 1) {
            throw new IllegalStateException("Ошибка: товар с ID " + productID + " числится на нескольких складах, укажите склад");
        }
        removeProduct(productID, holders.get(0).getWarehouseId());
    }

    public Order createOrder(String customer, Map<Integer, Integer> items, String deliveryName) {
        return mediator.createOrder(customer, items, deliveryName);
    }

    public void deposit(String customer, int money) {
        if (customer == null || customer.isBlank()) {
            throw new IllegalArgumentException("Ошибка: Имя клиента не может быть пустым");
        }
        paymentService.ensureAccount(customer);
        paymentService.deposit(customer, money);
    }

    public void setLogger(String type) {
        if (logger instanceof LoggingProxy proxy) {
            proxy.setLoggerFromString(type);
        } else {
            throw new IllegalStateException("Ошибка: переключение журнала требует LoggingProxy");
        }
    }

    public void setFormat(String type) {
        if (logger instanceof LoggingProxy proxy) {
            proxy.setFormatterFromString(type);
        } else {
            throw new IllegalStateException("Ошибка: переключение журнала требует LoggingProxy");
        }
    }

    public void confirmPayment(int orderID) {
        orderManager.confirmPayment(orderID);
    }

    public void shipOrder(int orderID) {
        orderManager.shipOrder(orderID);
    }

    public Order cancelOrder(int orderID) {
        Order order = orderManager.findOrderByListOrders(orderID);
        orderManager.cancelOrder(orderID);
        return order;
    }

    public void getStatistic() {
        new OrderStatistic().printReportOrderStatistic(orderManager.getActiveOrders(), orderManager.getArchivedOrders());
    }

    public void listProduct() {
        for (Warehouse warehouse: warehouseRegistry.getAllWarehouse()) {
            System.out.println("----------" + warehouse.getNameWarehouse() + "--------------");
            if (warehouse.getActiveProducts().isEmpty()) {
                System.out.println("Склад пуст");
                continue;
            }

            for (Product product : warehouse.getActiveProducts()) {
                System.out.println(product);
            }
        }
    }

    public void listOrder() {
        for (Order order : orderManager.getActiveOrders()) {
            System.out.println(order);
            for (Product product: order.getItems()) {
                System.out.println(product);
            }
        }
        for (Order order : orderManager.getArchivedOrders()) {
            System.out.println(order);
            for (Product product: order.getItems()) {
                System.out.println(product);
            }
        }
    }
}