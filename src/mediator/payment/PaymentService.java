package mediator.payment;

import mediator.Mediator;

import java.util.HashMap;
import java.util.Map;

public class PaymentService {
    private Mediator mediator;
    private final Map<String, Double> balancesCustomers = new HashMap<>();

    public void createAccount(String customer) {
        if (balancesCustomers.containsKey(customer)) throw new IllegalArgumentException("Ошибка: аккаунт уже создан");

        balancesCustomers.put(customer, 0.0);
    }

    public void ensureAccount(String customer) {
        balancesCustomers.putIfAbsent(customer, 0.0);
    }

    public boolean hasAccount(String customer) {
        return balancesCustomers.containsKey(customer);
    }

    public void deposit(String customer, int money) {
        if (money <= 0) throw new IllegalArgumentException("Ошибка: пополнение может быть только больше 0.");

        balancesCustomers.compute(customer, (key, currentBalance) -> {
            if (currentBalance == null) throw new IllegalArgumentException("Ошибка: Такого аккаунта не существует.");

            return currentBalance + money;
        });
    }

    public double checkBalance(String customer) {
        if (!balancesCustomers.containsKey(customer)) throw new IllegalArgumentException("Ошибка: Такого аккаунта не существует.");

        return balancesCustomers.get(customer);
    }

    public void processPayment(String customer, double amountOrder) {
        if (amountOrder <= 0) throw new IllegalArgumentException("Ошибка: Сумма оплаты должна быть больше 0");

        balancesCustomers.compute(customer, (key, balance) -> {
            if (balance == null) throw new IllegalArgumentException("Ошибка: клиент не найден");
            if (balance < amountOrder) throw new IllegalArgumentException("Недостаточно средств на счете");

            return balance - amountOrder;
        });
    }

    public void refund(String customer, double amountOrder) {
        if (amountOrder <= 0) throw new IllegalArgumentException("Ошибка: Сумма возврата должна быть больше 0");

        balancesCustomers.compute(customer, (key, balance) -> {
            if (balance == null) throw new IllegalArgumentException("Ошибка: клиент не найден");

            return balance + amountOrder;
        });
    }

    public void setMediator(Mediator mediator) {this.mediator = mediator;}
}