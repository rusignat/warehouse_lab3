package mediator.order;

import mediator.delivery.Delivery;
import mediator.valueProject.Weight;
import mediator.warehouse.product.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final int id;
    private final String customer;
    private final ArrayList<Product> items;
    private OrderStatus status;
    private Delivery deliveryType;
    private boolean isReserved = false;

    private static int nextId = 1;

    public Order (String customer) {
        id = nextId;
        nextId++;
        this.customer = customer;
        items = new ArrayList<>();
        status = OrderStatus.Pending;
    }

    public void addItem (Product product, int count) {
        checkCompositionCanChange();
        if (count <= 0) {
            throw new IllegalArgumentException("Ошибка: Количество товара в заказе должно быть больше 0");
        }
        if (product.getQuantity().getValue() < count) {
            throw new IllegalArgumentException("Ошибка: Количество товара в заказе не должно быть больше чем на складе");
        }
        Product existProduct = findById(product.getId());
        if (existProduct != null) {
            existProduct.changeQuantity(count);
        } else {
            Product orderProduct = product.copy();
            orderProduct.changeQuantity(count - product.getQuantity().getValue());
            items.add(orderProduct);
        }
    }

    public void removeItem(int productId) {
        checkCompositionCanChange();
        Product itemToRemove = findById(productId);
        if (itemToRemove == null) {
            throw new IllegalArgumentException("Ошибка: Товар с ID " + productId + " не найден в заказе");
        }
        items.remove(itemToRemove);
    }
    public double getTotalWeight() {
        double totalWeight = 0.0;
        for (Product item : items) {
            totalWeight +=  item.getWeight().getValue()*item.getQuantity().getValue();
        }
        return totalWeight;
    }

    public double getTotalPrice() {
        double totalPrice = 0;
        for (Product item: items) {
            totalPrice += item.getPrice().getValue()*item.getQuantity().getValue();
        }
        return totalPrice;
    }

    public Product findById(int id) {
        for (Product product : items) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    private void checkCompositionCanChange() {
        if (status != OrderStatus.Pending || isReserved) {
            throw new IllegalStateException("Ошибка: Состав заказа #" + id + " нельзя изменить после оформления");
        }
    }

    public List<Product> getItems() {return Collections.unmodifiableList(items);}
    public Delivery getDeliveryType() {return deliveryType;}
    public String getCustomer() {return customer;}
    public int getId() {return id;}
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) {this.status = status;}
    public boolean isReserved() { return isReserved; }
    public void setReserved(boolean reserved) { isReserved = reserved; }

    public void setDeliveryType(Delivery deliveryType) {
        if (!deliveryType.isAvailable(new Weight(this.getTotalWeight()))) {
            throw new IllegalArgumentException("Ошибка: Данный способ доставки недоступен для этого заказа!");
        }
        this.deliveryType = deliveryType;
    }

    @Override
    public String toString() {
        return "ID order: " + id + " name customer: " + customer + " status: " + status
                + " total price: " + getTotalPrice() + "$";
    }


}
