import command.CommandHistory;
import command.CommandInvoker;
import facade.ShopFacade;
import handler.*;
import handler.handlerType.*;
import logger.LoggingProxy;
import logger.loggerType.NullLogger;
import logger.formatter.TextFormatter;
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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static InputProcessor processor;

    private static void runScenario(String title, String... lines) {
        System.out.println("\n=== " + title + " ===");
        for (String line : lines) {
            System.out.println("> " + line);
            processor.processInput(line);
        }
    }

    public static void main(String[] args) throws IOException {
        try (LoggingProxy logger = new LoggingProxy(new NullLogger(), new TextFormatter())) {

            Warehouse mainWarehouse = new Warehouse(50, "Основной склад");
            Warehouse reserveWarehouse = new Warehouse(50, "Резервный склад");
            mainWarehouse.setLogger(logger);
            reserveWarehouse.setLogger(logger);
            WarehouseRegistry registry = new WarehouseRegistry();
            registry.addWarehouses(List.of(mainWarehouse, reserveWarehouse));

            OrderManager orderManager = new OrderManager();
            orderManager.setLogger(logger);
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

            ShopFacade facade = new ShopFacade(registry, orderManager, paymentService, factories, mediator, logger);
            CommandHistory history = new CommandHistory();
            CommandInvoker invoker = new CommandInvoker(history);

            Handler[] handlers = {
                    new AddProductHandler(facade), new ChangePriceHandler(facade), new ChangeQuantityHandler(facade),
                    new MoveProductHandler(facade), new RemoveProductHandler(facade), new CreateOrderHandler(facade),
                    new CancelOrderHandler(facade), new ConfirmPaymentHandler(facade), new ShipOrderHandler(facade),
                    new DepositHandler(facade), new ShowProductsHandler(facade), new ShowOrdersHandler(facade),
                    new ShowStatisticsHandler(facade), new UndoHandler(facade, history), new HelpHandler(facade),
                    new SetLoggerHandler(facade), new SetFormatHandler(facade)
            };
            for (int i = 0; i + 1 < handlers.length; i++) {
                handlers[i].setNext(handlers[i + 1]);
            }
            processor = new InputProcessor(handlers[0], invoker, logger);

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

            runScenario("Журнал 1: консоль, текстовый формат",
                    "set_logger console",
                    "set_format text",
                    "add product smartphone Pixel 70000 3 0.2",
                    "create order Иван 3:1 courier");

            Path logPath = Path.of("logs.json");
            Files.deleteIfExists(logPath);
            runScenario("Журнал 2: файл logs.json, формат JSON (в консоль журнал не пишется)",
                    "set_logger file logs.json",
                    "set_format json",
                    "change price 3 -5000",
                    "change quantity 3 1");
            System.out.println("--- содержимое файла logs.json ---");
            try (Scanner fileScanner = new Scanner(logPath, StandardCharsets.UTF_8)) {
                while (fileScanner.hasNextLine()) {
                    System.out.println(fileScanner.nextLine());
                }
            }

            runScenario("Журнал 3: ошибка в журнале, отключение (null) и повторное включение",
                    "set_logger console",
                    "set_format text",
                    "ship order 4",
                    "set_logger null",
                    "cancel order 4",
                    "set_logger console",
                    "show orders");

            runScenario("Журнал 4: переключение формата на лету",
                    "set_format csv",
                    "show products",
                    "set_format text",
                    "show products");

            logger.setLoggerFromString("null");

            System.out.println("\n=== Глубокая и поверхностная копия списка товаров ===");
            List<Product> original = new ArrayList<>(mainWarehouse.getActiveProducts());
            original.sort(Comparator.comparingInt(Product::getId));
            List<Product> shallowCopy = new ArrayList<>(original);
            List<Product> deepCopy = new ArrayList<>();
            for (Product product : original) {
                deepCopy.add(product.copy());
            }
            int startPrice = original.get(0).getPrice().getValue();
            deepCopy.get(0).changePrice(1);
            System.out.println("Изменили товар в глубокой копии: цена в оригинале " + original.get(0).getPrice().getValue()
                    + " (была " + startPrice + "), в копии " + deepCopy.get(0).getPrice().getValue());
            shallowCopy.get(0).changePrice(2);
            System.out.println("Изменили товар в поверхностной копии: цена в оригинале " + original.get(0).getPrice().getValue()
                    + " (была " + startPrice + ")");
            shallowCopy.get(0).changePrice(-2);

            System.out.println("\n=== Проверка присваивания (владение объектами) ===");
            Product first = original.get(0);
            Product secondLink = first;
            Product copy = first.copy();
            secondLink.changePrice(1);
            System.out.println("first == secondLink: " + (first == secondLink));
            System.out.println("first == copy:       " + (first == copy));
            System.out.println("Цена через first: " + first.getPrice().getValue()
                    + ", через secondLink: " + secondLink.getPrice().getValue()
                    + ", в независимой копии: " + copy.getPrice().getValue());
            secondLink.changePrice(-1);

            System.out.println("\nВведите команду (help - список команд, exit - выход)");
            Scanner scanner = new Scanner(System.in);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().equalsIgnoreCase("exit")) break;
                processor.processInput(line);
            }
        }
    }
}