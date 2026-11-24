package mediator.delivery.deliveryType;

import mediator.delivery.Delivery;
import mediator.valueProject.Weight;

public class PostDelivery implements Delivery {
    private static final int maxWeight = 30;

    @Override
    public boolean isAvailable(Weight weight) {
        return weight.getValue() > 0 && weight.getValue() < maxWeight;
    }

    @Override
    public double calculateCost() {
        return 300;
    }

    @Override
    public void scheduleDelivery(int orderId, Weight weight) {
        System.out.println("Почта: Заказ #" + orderId + " (" + weight.getValue() + " кг) отправлен почтой. Стоимость: " + calculateCost() + "$. Доставка запланирована в течение 10 дней");
    }

    @Override
    public String getCode() {
        return "post";
    }

    @Override
    public String toString() {
        return "Почта";
    }
}
