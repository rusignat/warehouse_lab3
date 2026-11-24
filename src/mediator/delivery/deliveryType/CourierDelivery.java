package mediator.delivery.deliveryType;

import mediator.delivery.Delivery;
import mediator.valueProject.Weight;

public class CourierDelivery implements Delivery {
    private static final int maxWeight = 20;

    @Override
    public boolean isAvailable(Weight weight) {
        return weight.getValue() > 0 && weight.getValue() < maxWeight;
    }

    @Override
    public double calculateCost() {
        return 500;
    }

    @Override
    public void scheduleDelivery(int orderId, Weight weight) {
        System.out.println("Курьер: Заказ #" + orderId + " (" + weight.getValue() + " кг) передан курьеру. Стоимость: " + calculateCost() + "$. Доставка запланирована в течение двух дней");
    }

    @Override
    public String getCode() {
        return "courier";
    }

    @Override
    public String toString() {
        return "Курьер";
    }
}

