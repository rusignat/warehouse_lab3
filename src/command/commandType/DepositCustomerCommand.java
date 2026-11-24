package command.commandType;

import command.Command;
import facade.ShopFacade;

public class DepositCustomerCommand extends Command {
    private final String customer;
    private final int deposit;

    public DepositCustomerCommand(ShopFacade facade, String customer, int deposit) {
        super(facade);
        this.customer = customer;
        this.deposit = deposit;
    }

    @Override
    public void execute() {
        facade.deposit(customer, deposit);
    }
}
