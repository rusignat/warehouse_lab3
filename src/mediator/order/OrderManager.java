package mediator.order;

import mediator.Mediator;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class OrderManager {
    private Mediator mediator;
    private final Map<Integer, Order> activeOrders = new HashMap<>();
    private final Map<Integer, Order> archivedOrders = new HashMap<>();

    public Order createOrder(String customer) {
        Order order = new Order(customer);
        activeOrders.put(order.getId(), order);
        return order;
    }

    public void submitOrder(int orderID) {
        Order order = findOrderByListOrders(orderID);
        if (mediator != null) mediator.notifyOrderCreated(order);

    }

    public void confirmPayment(int orderID) {
        Order order = findOrderByListOrders(orderID);
        if (order.getStatus() != OrderStatus.Pending) {
            throw new IllegalStateException("Ошибка: Оплатить можно только заказ в ожидании (текущий статус: " + order.getStatus().getTitle() + ")");
        }
        if (mediator != null) mediator.notifyPaymentConfirmed(order);
        changeStatus(order, OrderStatus.Paid);
    }

    public void shipOrder(int orderID) {
        Order order = findOrderByListOrders(orderID);
        if (order.getStatus() != OrderStatus.Paid) {
            throw new IllegalStateException("Ошибка: Нельзя отгрузить неоплаченный заказ с ID " + orderID);
        }
        if (mediator != null) mediator.notifyOrderShipped(order);
        changeStatus(order, OrderStatus.Shipped);
    }

    public void cancelOrder(int orderID) {
        Order order = activeOrders.get(orderID);
        if (order == null) {
            order = archivedOrders.get(orderID);
        }
        if (order == null) {
            throw new IllegalArgumentException("Ошибка: Заказ #" + orderID + " не найден");
        }

        if (order.getStatus() == OrderStatus.Cancelled) {
            throw new IllegalStateException("Ошибка: Заказ #" + orderID + " уже отменен");
        }
        if (order.getStatus() == OrderStatus.Shipped || order.getStatus() == OrderStatus.Delivered) {
            throw new IllegalStateException("Ошибка: Заказ #" + orderID + " уже отправлен, отменить его нельзя");
        }
        OrderStatus oldStatus = order.getStatus();
        if (mediator != null) mediator.notifyOrderCancelled(order, oldStatus);
        changeStatus(order, OrderStatus.Cancelled);
    }

    public void deliveryOrder(int orderID) {
        Order order = findOrderByListOrders(orderID);
        if (order.getStatus() != OrderStatus.Shipped) {
            throw new IllegalArgumentException("Ошибка: Нельзя доставить не отгруженный заказ с ID " + orderID);
        }
        changeStatus(order, OrderStatus.Delivered);
    }

    public Order findOrderByListOrders(int orderID) {
        Order order = activeOrders.get(orderID);
        if (order == null) {
            Order archived = archivedOrders.get(orderID);
            if (archived != null) {
                throw new IllegalStateException("Ошибка: Заказ #" + orderID + " уже закрыт (статус: " + archived.getStatus().getTitle() + ")");
            }
            throw new IllegalArgumentException("Ошибка: Заказ #" + orderID + " не найден");
        }
        return order;
    }

    public void changeStatus(Order order, OrderStatus newStatus) {
        if (order.getStatus() == OrderStatus.Cancelled) {
            throw new IllegalArgumentException("Ошибка: заказ уже отменен, смена статуса запрещена");
        }
        if (order.getStatus().getPriority() >= newStatus.getPriority()) {
            throw new IllegalArgumentException("Ошибка: смена статуса невозможна с " + order.getStatus().getTitle() + " на " + newStatus.getTitle());
        }
        if (newStatus.isFinal() && activeOrders.containsKey(order.getId())) {
            archivedOrders.put(order.getId(), order);
            activeOrders.remove(order.getId());
        }
        order.setStatus(newStatus);
    }

    public Collection<Order> getActiveOrders() {
        return Collections.unmodifiableCollection(activeOrders.values());
    }

    public Collection<Order> getArchivedOrders() {
        return Collections.unmodifiableCollection(archivedOrders.values());
    }

    public void setMediator(Mediator mediator) {this.mediator = mediator;}
}