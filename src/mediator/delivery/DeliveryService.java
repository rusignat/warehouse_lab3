package mediator.delivery;

import mediator.Mediator;
import mediator.valueProject.Weight;

import java.util.ArrayList;

public class DeliveryService {
    private Mediator mediator;
    private final ArrayList<Delivery> deliveries;
    private DeliveryProxy proxy;

    public DeliveryService(ArrayList<Delivery> deliveries) {
        this.deliveries = deliveries;
        proxy = new DeliveryProxy();
    }

    public ArrayList<Delivery> getAvailableDelivery(Weight weight) {
        ArrayList<Delivery> availableDelivery = new ArrayList<>();
        for (Delivery delivery : deliveries) {
            proxy.setRealDelivery(delivery);
            if (proxy.isAvailable(weight)) {
                availableDelivery.add(delivery);
            }
        }
        return availableDelivery;
    }

    public Delivery choiceAvailableDelivery(int orderID, Weight weight, int choiceIndexDelivery) {
        ArrayList<Delivery> availableDelivery = getAvailableDelivery(weight);
        if (availableDelivery.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: к заказу с ID " + orderID + "нельзя выбрать доставку");
        }
        if (choiceIndexDelivery < 1 || choiceIndexDelivery > availableDelivery.size()) {
            throw new IllegalArgumentException("Ошибка: Неверный выбор доставки");
        }
        return availableDelivery.get(choiceIndexDelivery - 1);
    }

    public Delivery choiceAvailableDelivery(int orderID, Weight weight, String deliveryName) {
        if (deliveryName == null || deliveryName.isBlank()) {
            throw new IllegalArgumentException("Ошибка: Способ доставки не указан");
        }
        String wanted = deliveryName.trim().toLowerCase();
        for (Delivery delivery : getAvailableDelivery(weight)) {
            if (delivery.getCode().equals(wanted) || delivery.toString().toLowerCase().equals(wanted)) {
                return delivery;
            }
        }
        throw new IllegalArgumentException("Ошибка: Доставка '" + deliveryName + "' недоступна для заказа с ID " + orderID);
    }

    public void scheduleDelivery(int orderID, Weight weight, Delivery choiceDelivery) {
        proxy.setRealDelivery(choiceDelivery);
        proxy.scheduleDelivery(orderID, weight);
    }

    public void setMediator(Mediator mediator) {this.mediator = mediator;}
}
