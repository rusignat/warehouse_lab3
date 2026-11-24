package mediator.delivery.deliveryType;

import mediator.delivery.Delivery;
import mediator.valueProject.Weight;

public class PickupDelivery implements Delivery {
    @Override
    public boolean isAvailable(Weight weight) {
        return weight != null && weight.getValue() > 0;
    }

    @Override
    public double calculateCost() {
        return 0;
    }

    @Override
    public void scheduleDelivery(int orderId, Weight weight) {
        System.out.println("[Самовывоз] Заказ #" + orderId + " (" + weight.getValue() + " кг) ожидает в пункте выдачи в течение 7 дней.");
    }

    @Override
    public String getCode() {
        return "pickup";
    }

    @Override
    public String toString() {
        return "Самовывоз";
    }
}
