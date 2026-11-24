package mediator;

import mediator.delivery.Delivery;
import mediator.delivery.DeliveryService;
import mediator.order.Order;
import mediator.order.OrderManager;
import mediator.order.OrderStatus;
import mediator.payment.PaymentService;
import mediator.valueProject.Weight;
import mediator.warehouse.Warehouse;
import mediator.warehouse.WarehouseRegistry;
import mediator.warehouse.product.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShopMediator implements Mediator{
    private final WarehouseRegistry warehouseRegistry;
    private final OrderManager orderManager;
    private final DeliveryService deliveryService;
    private final PaymentService paymentService;

    public ShopMediator(WarehouseRegistry warehouseRegistry, OrderManager orderManager, DeliveryService deliveryService, PaymentService paymentService) {
        if (warehouseRegistry == null || warehouseRegistry.getAllWarehouse().isEmpty()) {
            throw new IllegalArgumentException("Ошибка: нужен хотя бы один склад");
        }
        this.warehouseRegistry = warehouseRegistry;
        this.deliveryService = deliveryService;
        this.orderManager = orderManager;
        this.paymentService = paymentService;

        for (Warehouse warehouse : warehouseRegistry.getAllWarehouse()) {
            warehouse.setMediator(this);
        }
        this.orderManager.setMediator(this);
        this.deliveryService.setMediator(this);
        this.paymentService.setMediator(this);
    }

    private Warehouse findWarehouseWithProduct(int productId) {
        for (Warehouse warehouse : warehouseRegistry.getAllWarehouse()) {
            if (warehouse.findById(productId) != null) return warehouse;
        }
        return null;
    }

    private Warehouse findWarehouseHoldingProduct(int productId) {
        for (Warehouse warehouse : warehouseRegistry.getAllWarehouse()) {
            if (warehouse.contains(productId)) return warehouse;
        }
        return null;
    }

    @Override
    public void notifyProductAdded(Warehouse warehouse, Product product) {
        System.out.println("Товар " + product.getName() + " добавлен на склад " + warehouse.getNameWarehouse());
    }

    @Override
    public void notifyProductRemoving(Warehouse warehouse, Product product) {
        for (Order order : orderManager.getActiveOrders()) {
            boolean canStillBeCancelled = order.getStatus() == OrderStatus.Pending || order.getStatus() == OrderStatus.Paid;
            if (order.isReserved() && canStillBeCancelled && order.findById(product.getId()) != null) {
                throw new IllegalStateException("Ошибка: нельзя удалить товар " + product.getName() + " (ID " + product.getId()
                        + "): он зарезервирован в заказе #" + order.getId());
            }
        }
    }

    @Override
    public void notifyProductMoved(Warehouse fromWarehouse, Warehouse toWarehouse, Product product) {
        System.out.println("Товар " + product.getName() + " перемещен со склада " + fromWarehouse.getNameWarehouse() + " на склад " + toWarehouse.getNameWarehouse());
    }

    @Override
    public void moveProduct(int fromWarehouseId, int toWarehouseId, int productId) {
        Warehouse from = warehouseRegistry.getWarehouse(fromWarehouseId);
        Warehouse to = warehouseRegistry.getWarehouse(toWarehouseId);
        from.moveProduct(to, productId);
    }

    @Override
    public Order createOrder(String customer, Map<Integer, Integer> items, String deliveryName) {
        if (customer == null || customer.isBlank()) {
            throw new IllegalArgumentException("Ошибка: Имя клиента не может быть пустым");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: Список товаров в заказе не может быть пустым");
        }
        if (deliveryName == null || deliveryName.isBlank()) {
            throw new IllegalArgumentException("Ошибка: Способ доставки не указан");
        }

        Map<Product, Integer> foundProducts = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            Warehouse holder = findWarehouseHoldingProduct(entry.getKey());
            if (holder == null) {
                throw new IllegalArgumentException("Ошибка: товара с ID " + entry.getKey() + " нет на складах");
            }
            foundProducts.put(holder.findById(entry.getKey()), entry.getValue());
        }

        paymentService.ensureAccount(customer);

        Order order = orderManager.createOrder(customer);
        try {
            for (Map.Entry<Product, Integer> entry : foundProducts.entrySet()) {
                order.addItem(entry.getKey(), entry.getValue());
            }

            selectDelivery(order, deliveryName);
            orderManager.submitOrder(order.getId());
            return order;

        } catch (RuntimeException e) {
            orderManager.cancelOrder(order.getId());
            throw e;
        }
    }

    @Override
    public void notifyOrderCreated(Order order) {
        if (order.isReserved()) throw new IllegalStateException("Ошибка: Товары для этого заказа уже зарезервированы!");
        if (order.getItems().isEmpty()) throw new IllegalStateException("Ошибка: Нельзя оформить пустой заказ!");

        for (Product item : order.getItems()) {
            Warehouse source = findWarehouseWithProduct(item.getId());
            if (source == null || source.findById(item.getId()).getQuantity().getValue() < item.getQuantity().getValue()) {
                throw new IllegalStateException("Ошибка: Недостаточно товара " + item.getName() + " на складах");
            }
        }

        System.out.println("Заказ c ID " + order.getId() + " оформлен. Резервируем товары на складах");

        for (Product item : order.getItems()) {
            Warehouse source = findWarehouseWithProduct(item.getId());
            source.changeQuantity(item.getId(), -item.getQuantity().getValue());
            System.out.println("Товар " + item.getName() + " зарезервирован на складе " + source.getNameWarehouse());
        }
        order.setReserved(true);
    }

    @Override
    public void notifyPaymentConfirmed(Order order) {
        if (!order.isReserved()) {
            throw new IllegalStateException("Ошибка: Товары заказа не зарезервированы. Сначала оформите заказ!");
        }
        if (order.getDeliveryType() == null) {
            throw new IllegalStateException("Ошибка: Перед оплатой необходимо выбрать способ доставки!");
        }

        double amountOrder = order.getTotalPrice() + order.getDeliveryType().calculateCost();
        paymentService.processPayment(order.getCustomer(), amountOrder);
    }

    @Override
    public void notifyOrderShipped(Order order) {
        if (order.getDeliveryType() == null) {
            throw new IllegalStateException("Ошибка: Перед отгрузкой необходимо выбрать способ доставки!");
        }

        deliveryService.scheduleDelivery(order.getId(), new Weight(order.getTotalWeight()), order.getDeliveryType());
    }

    @Override
    public void notifyPriceChanged(Product updatedPriceProduct, int delta) {
        for (Order order : orderManager.getActiveOrders()) {
            if (order.getStatus() == OrderStatus.Pending && !order.isReserved()) {
                Product orderProduct = order.findById(updatedPriceProduct.getId());
                if (orderProduct != null) orderProduct.changePrice(delta);
            }
        }
    }

    @Override
    public void notifyOrderCancelled(Order order, OrderStatus oldStatus) {
        if (order.isReserved()) {
            for (Product item : order.getItems()) {
                Warehouse holder = findWarehouseHoldingProduct(item.getId());
                if (holder == null) {
                    System.out.println("Товар " + item.getName() + " (ID " + item.getId() + ") уже удалён со складов, вернуть его в остаток нельзя");
                } else {
                    holder.changeQuantity(item.getId(), item.getQuantity().getValue());
                }
            }
            order.setReserved(false);
        }

        if (oldStatus.isOpportunityCancel()) {
            double refundAmount = order.getTotalPrice() + order.getDeliveryType().calculateCost();
            paymentService.refund(order.getCustomer(), refundAmount);
            System.out.println("Возврат средств " + refundAmount + "$ клиенту " + order.getCustomer());
        }
    }

    @Override
    public ArrayList<Delivery> getAvailableDeliveries(Order order) {
        return deliveryService.getAvailableDelivery(new Weight(order.getTotalWeight()));
    }

    @Override
    public void selectDelivery(Order order, String deliveryName) {
        Delivery chosen = deliveryService.choiceAvailableDelivery(order.getId(), new Weight(order.getTotalWeight()), deliveryName);
        order.setDeliveryType(chosen);
    }

    @Override
    public void selectDelivery(Order order, int choiceNumber) {
        Delivery chosen = deliveryService.choiceAvailableDelivery(order.getId(), new Weight(order.getTotalWeight()), choiceNumber);
        order.setDeliveryType(chosen);
    }
}