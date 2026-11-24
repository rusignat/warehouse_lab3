package mediator.delivery;

import mediator.valueProject.Weight;

public class DeliveryProxy implements Delivery {
    private Delivery realDelivery;

    @Override
    public boolean isAvailable(Weight weight) {
        return realDelivery != null && realDelivery.isAvailable(weight);
    }

    @Override
    public double calculateCost() {
        if (realDelivery == null) throw new IllegalStateException("Ошибка: Служба доставки не выбрана");
        return realDelivery.calculateCost();
    }

    @Override
    public void scheduleDelivery(int orderId, Weight weight) {
        if (realDelivery == null) {
            throw new IllegalStateException("Ошибка: Служба доставки не выбрана");
        }
        if (!realDelivery.isAvailable(weight)) {
            throw new IllegalArgumentException("Ошибка: Служба '" + realDelivery + "' недоступна для заказа весом " + weight.getValue() + " кг");
        }
        realDelivery.scheduleDelivery(orderId, weight);
    }

    @Override
    public String getCode() {
        if (realDelivery == null) throw new IllegalStateException("Ошибка: Служба доставки не выбрана");
        return realDelivery.getCode();
    }

    public void setRealDelivery(Delivery realDelivery) {
        this.realDelivery = realDelivery;
    }
}
