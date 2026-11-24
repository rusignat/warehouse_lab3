package mediator;

import mediator.delivery.Delivery;
import mediator.order.Order;
import mediator.order.OrderStatus;
import mediator.warehouse.Warehouse;
import mediator.warehouse.product.Product;

import java.util.ArrayList;
import java.util.Map;

public interface Mediator {
    void notifyProductAdded(Warehouse warehouse, Product product);
    void notifyProductRemoving(Warehouse warehouse, Product product);
    void notifyProductMoved(Warehouse fromWarehouse, Warehouse toWarehouse, Product product);
    Order createOrder(String customer, Map<Integer, Integer> items, String deliveryName);
    void notifyOrderCreated(Order order);
    void notifyPaymentConfirmed(Order order);
    void notifyOrderShipped(Order order);
    void notifyPriceChanged(Product updatedPriceProduct, int delta);
    void notifyOrderCancelled(Order order, OrderStatus oldStatus);
    ArrayList<Delivery> getAvailableDeliveries(Order order);
    void selectDelivery(Order order, int choiceNumber);
    void selectDelivery(Order order, String deliveryName);
    void moveProduct(int fromWarehouseId, int toWarehouseId, int productId);
}