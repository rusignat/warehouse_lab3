import command.CommandHistory;
import command.CommandInvoker;
import facade.ShopFacade;
import handler.*;
import handler.handlerType.*;
import mediator.ShopMediator;
import mediator.delivery.DeliveryService;
import mediator.delivery.deliveryType.CourierDelivery;
import mediator.delivery.deliveryType.PickupDelivery;
import mediator.delivery.deliveryType.PostDelivery;
import mediator.order.OrderManager;
import mediator.payment.PaymentService;
import mediator.warehouse.Warehouse;
import mediator.warehouse.WarehouseRegistry;
import mediator.warehouse.product.Product;
import mediator.warehouse.product.ProductFactories;
import mediator.warehouse.product.factory.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static Handler chain;
    private static CommandInvoker invoker;

    private static void runScenario(String title, String... lines) {
        System.out.println("\n=== " + title + " ===");
        for (String line : lines) {
            process(line);
        }
    }

    private static void process(String line) {
        System.out.println("> " + line);
        try {
            invoker.executeCommand(chain.handle(line));
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) {
        Warehouse mainWarehouse = new Warehouse(50, "Основной склад");
        Warehouse reserveWarehouse = new Warehouse(50, "Резервный склад");
        WarehouseRegistry registry = new WarehouseRegistry();
        registry.addWarehouses(List.of(mainWarehouse, reserveWarehouse));

        OrderManager orderManager = new OrderManager();
        DeliveryService deliveryService = new DeliveryService(new ArrayList<>(List.of(
                new CourierDelivery(), new PostDelivery(), new PickupDelivery())));
        PaymentService paymentService = new PaymentService();
        ShopMediator mediator = new ShopMediator(registry, orderManager, deliveryService, paymentService);

        ProductFactories factories = new ProductFactories();
        factories.addProductFactories("smartphone", new SmartphoneFactory());
        factories.addProductFactories("laptop", new LaptopFactory());
        factories.addProductFactories("tshirt", new TShirtFactory());
        factories.addProductFactories("jacket", new JacketFactory());
        factories.addProductFactories("bread", new BreadFactory());
        factories.addProductFactories("milk", new MilkFactory());

        ShopFacade facade = new ShopFacade(registry, orderManager, paymentService, factories, mediator);
        CommandHistory history = new CommandHistory();
        invoker = new CommandInvoker(history);

        Handler[] handlers = {
                new AddProductHandler(facade), new ChangePriceHandler(facade), new ChangeQuantityHandler(facade),
                new MoveProductHandler(facade), new RemoveProductHandler(facade), new CreateOrderHandler(facade),
                new CancelOrderHandler(facade), new ConfirmPaymentHandler(facade), new ShipOrderHandler(facade),
                new DepositHandler(facade), new ShowProductsHandler(facade), new ShowOrdersHandler(facade),
                new ShowStatisticsHandler(facade), new UndoHandler(facade, history), new HelpHandler(facade)
        };
        for (int i = 0; i + 1 < handlers.length; i++) {
            handlers[i].setNext(handlers[i + 1]);
        }
        chain = handlers[0];

        runScenario("Сценарий 1: добавление товаров и просмотр склада",
                "add product smartphone \"iPhone 15\" 100000 5 0.3",
                "add product laptop \"MacBook Pro\" 200000 3 2",
                "show products");

        runScenario("Сценарий 2: создание заказа с доставкой и оплатой",
                "deposit Иван 1000000",
                "create order Иван 1:1 2:1 courier",
                "confirm payment 1",
                "show orders");

        runScenario("Сценарий 3: изменение цены и остатка, откат изменений",
                "change price 1 -10000",
                "change quantity 1 -2",
                "show products",
                "undo",
                "undo",
                "show products");

        runScenario("Сценарий 4: отмена и отправка заказа",
                "create order Иван 1:1 pickup",
                "cancel order 2",
                "ship order 1",
                "show statistics");

        runScenario("Сценарий 5: координация через посредника (резерв, защита от удаления, возврат на склад, статистика)",
                "create order Иван 2:2 courier",
                "show products",
                "remove product 2 1",
                "cancel order 3",
                "show products",
                "show statistics");

        runScenario("Проверка ошибок ввода",
                "add product smartphone \"iPhone 15 100000 5 0.3",
                "add product smartphone Pixel abc 5 0.3",
                "change quantity 1 -100",
                "fly to moon");

        System.out.println("\n=== Проверка присваивания (владение объектами) ===");
        Product original = mainWarehouse.findById(1);
        Product secondLink = original;      
        Product copy = original.copy();         
        secondLink.changePrice(1);
        System.out.println("original == secondLink: " + (original == secondLink));
        System.out.println("original == copy:       " + (original == copy));
        System.out.println("Цена через original: " + original.getPrice().getValue()
                + ", через secondLink: " + secondLink.getPrice().getValue()
                + ", в независимой копии: " + copy.getPrice().getValue());
        secondLink.changePrice(-1);             

        System.out.println("\nВведите команду (help - список команд, exit - выход)");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.trim().equalsIgnoreCase("exit")) break;
            process(line);
        }
    }
}
