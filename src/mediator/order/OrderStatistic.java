package mediator.order;

import java.util.Collection;

public class OrderStatistic {
    public void printReportOrderStatistic(Collection<Order> activeOrders, Collection<Order> archiveOrders) {
        int countOrderCancelled = 0;
        int countOrderDelivery = 0;
        int countOrderPending = 0;
        int countOrderPaidOrShipped = 0;
        double turnover = 0;

        for (Order order : activeOrders) {
            if (order.getStatus() == OrderStatus.Pending) {
                countOrderPending++;
            }
            else if (order.getStatus() == OrderStatus.Paid || order.getStatus() == OrderStatus.Shipped) {
                turnover += order.getTotalPrice();
                countOrderPaidOrShipped++;
            }
        }

        for (Order order : archiveOrders) {
            if (order.getStatus() == OrderStatus.Delivered) {
                turnover += order.getTotalPrice();
                countOrderDelivery++;
            }
            else if (order.getStatus() == OrderStatus.Cancelled) {
                countOrderCancelled++;
            }
        }

        System.out.println("=========== СТАТИСТИКА ЗАКАЗОВ ===========");
        System.out.println("Всего заказов: " + (activeOrders.size() + archiveOrders.size()));
        System.out.println("Активных заказов : " + activeOrders.size());
        System.out.println("Заказы в ожидании: " + countOrderPending);
        System.out.println("Оплаченные заказы: " + countOrderPaidOrShipped);
        System.out.println("Доставленные заказы: " + countOrderDelivery);
        System.out.println("Отмененные заказы: " + countOrderCancelled);
        System.out.println("Общая выручка: " + turnover + " рублей");
    }
}
