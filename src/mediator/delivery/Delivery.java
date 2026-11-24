package mediator.delivery;

import mediator.valueProject.Weight;

public interface Delivery {
    public boolean isAvailable(Weight weight);
    public  double calculateCost();
    public  void scheduleDelivery(int orderId, Weight weight);
    public String getCode();
}