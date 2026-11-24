package command.commandType;

import command.Command;
import facade.ShopFacade;
import mediator.order.Order;

import java.util.HashMap;
import java.util.Map;

public class CreateOrderCommand extends Command {
    private final String customer;
    private final Map<Integer, Integer> items;
    private final String deliveryName;
    private Order createdOrder;

    public CreateOrderCommand(ShopFacade facade, String customer, Map<Integer, Integer> items, String deliveryName) {
        super(facade);
        this.customer = customer;
        this.items = new HashMap<>(items);
        this.deliveryName = deliveryName;
    }

    @Override
    public void execute() {
        createdOrder = facade.createOrder(customer, items, deliveryName);
    }

    @Override
    public boolean isUndoable() { return true;}

    @Override
    public void undo() {
        facade.cancelOrder(createdOrder.getId());
    }
}
