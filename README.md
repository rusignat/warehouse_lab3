# Лабораторные работы №4. Магазин и подсистема логирования

Интернет-магазин на Java: склад, каталог товаров, заказы, оплата и доставка, объединённые в одну систему с помощью четырёх основных паттернов проектирования: **Фасад**, **Посредник**, **Команда**, **Цепочка обязанностей**, а также вспомогательных паттернов **Фабричный метод**, **Прототип**, **Заместитель** и **Адаптер **.
Управление идёт текстовыми командами из консоли.

Сначала автоматически выполняются демонстрационные сценарии, затем программа переходит в интерактивный режим.
Команда `help` выводит список команд, `exit` завершает работу.

## Структура проекта

```text
src/
├── Main.java                                # Точка входа, инициализация подсистем, сценарии и консольный цикл
├── command/                                 # Паттерн «Команда» (Command)
│   ├── Command.java                         # Абстрактная базовая команда
│   ├── CommandHistory.java                  # Стек истории выполненных команд для undo
│   ├── CommandInvoker.java                  # Инициатор: запускает команду и сохраняет её в историю
│   ├── SetFormatCommand.java
│   ├── SetLoggerCommand.java
│   └── commandType/                         # Конкретные команды
│       ├── AddProductCommand.java
│       ├── CancelOrderCommand.java
│       ├── ChangePriceCommand.java
│       ├── ChangeQuantityCommand.java
│       ├── ConfirmPaymentCommand.java
│       ├── CreateOrderCommand.java
│       ├── DepositCustomerCommand.java
│       ├── HelpCommand.java
│       ├── MoveProductCommand.java
│       ├── RemoveProductCommand.java
│       ├── ShipOrderCommand.java
│       ├── ShowOrdersCommand.java
│       ├── ShowProductsCommand.java
│       ├── ShowStatisticsCommand.java
│       └── UndoCommand.java
├── facade/                                  # Паттерн «Фасад» (Facade)
│   └── ShopFacade.java                      # Единая точка входа для команд и координации сценариев
├── handler/                                 # Паттерн «Цепочка обязанностей» (Chain of Responsibility)
│   ├── Handler.java                         # Абстрактное звено цепочки
│   ├── InputParse.java                      # Утилита разбора строки на токены (с поддержкой кавычек)
│   ├── InputProcessor.java                 # Выполнение команд и журналирование ошибок
│   ├── SetFormatHandler.java
│   ├── SetLoggerHandler.java
│   └── handlerType/                         # Конкретные обработчики команд
│       ├── AddProductHandler.java
│       ├── CancelOrderHandler.java
│       ├── ChangePriceHandler.java
│       ├── ChangeQuantityHandler.java
│       ├── ConfirmPaymentHandler.java
│       ├── CreateOrderHandler.java
│       ├── DepositHandler.java
│       ├── HelpHandler.java
│       ├── MoveProductHandler.java
│       ├── RemoveProductHandler.java
│       ├── ShipOrderHandler.java
│       ├── ShowOrdersHandler.java
│       ├── ShowProductsHandler.java
│       ├── ShowStatisticsHandler.java
│       └── UndoHandler.java
├── logger/                                  # Подсистема логирования ЛР4
│   ├── ILogFormatter.java
│   ├── ILogger.java
│   ├── Level.java
│   ├── LogEvent.java
│   ├── LoggingProxy.java
│   ├── Source.java
│   ├── formatter/                           # Форматы журнала
│   │   ├── CsvFormatter.java
│   │   ├── JsonFormatter.java
│   │   └── TextFormatter.java
│   └── loggerType/                          # Способы записи журнала
│       ├── ConsoleLogger.java
│       ├── FileLogger.java
│       └── NullLogger.java
└── mediator/                                # Паттерн «Посредник» (Mediator) и подсистемы магазина
    ├── Mediator.java                        # Интерфейс посредника
    ├── ShopMediator.java                    # Координатор взаимодействия склада, заказов, оплаты и доставки
    ├── delivery/                            # Подсистема доставки + паттерн «Заместитель» (Proxy)
    │   ├── Delivery.java
    │   ├── DeliveryProxy.java
    │   ├── DeliveryService.java
    │   └── deliveryType/
    │       ├── CourierDelivery.java
    │       ├── PickupDelivery.java
    │       └── PostDelivery.java
    ├── order/                               # Подсистема заказов и статистики
    │   ├── Order.java
    │   ├── OrderManager.java
    │   ├── OrderStatistic.java
    │   └── OrderStatus.java
    ├── payment/                             # Подсистема счетов и оплаты
    │   └── PaymentService.java
    ├── valueProject/                        # Объекты-значения (Value Objects)
    │   ├── Price.java
    │   ├── Quantity.java
    │   └── Weight.java
    └── warehouse/                           # Подсистема складов и товаров
        ├── Warehouse.java
        ├── WarehouseRegistry.java
        └── product/
            ├── Product.java                 # Базовый класс товара с поддержкой клонирования (Prototype)
            ├── ProductFactories.java        # Реестр фабрик товаров
            ├── core/                        # Категории товаров
            │   ├── Clothing.java
            │   ├── Electronics.java
            │   └── Food.java
            ├── factory/                     # Паттерн «Фабричный метод» (Factory Method)
            │   ├── ProductFactory.java
            │   ├── BreadFactory.java
            │   ├── JacketFactory.java
            │   ├── LaptopFactory.java
            │   ├── MilkFactory.java
            │   ├── SmartphoneFactory.java
            │   └── TShirtFactory.java
            └── typesProduct/                # Конкретные модели товаров
                ├── clothing/
                │   ├── Jacket.java
                │   └── TShirt.java
                ├── electronics/
                │   ├── Laptop.java
                │   └── Smartphone.java
                └── food/
                    ├── Bread.java
                    └── Milk.java
```

## Архитектура

```mermaid
classDiagram
    direction LR
    class Handler {
        <<abstract>>
        +handle(input) Command
        +setNext(Handler)
    }
    class Command {
        <<abstract>>
        #facade ShopFacade
        +execute()
        +isUndoable()
        +undo()
    }
    class CommandInvoker {
        +executeCommand(Command)
    }
    class CommandHistory {
        +push(Command)
        +undo()
    }
    class ShopFacade
    class ShopMediator
    class Mediator {
        <<interface>>
    }
    class Warehouse
    class OrderManager
    class DeliveryService
    class PaymentService

    Handler ..> Command : создаёт
    CommandInvoker --> CommandHistory
    CommandInvoker ..> Command : execute()
    Command --> ShopFacade : вызывает
    ShopFacade --> ShopMediator : составные операции
    ShopFacade --> Warehouse : товары
    ShopFacade --> OrderManager
    ShopFacade --> PaymentService
    ShopMediator ..|> Mediator
    ShopMediator --> Warehouse : координирует
    ShopMediator --> OrderManager : координирует
    ShopMediator --> DeliveryService : координирует
    ShopMediator --> PaymentService : координирует
    Warehouse ..> Mediator : уведомляет
    OrderManager ..> Mediator : уведомляет
```

Путь одной команды: строка из консоли → цепочка обработчиков → обработчик создаёт команду → `CommandInvoker` выполняет её и кладёт в историю (если команда откатываемая) → команда вызывает метод `ShopFacade` → фасад обращается к подсистеме или к посреднику → подсистемы сообщают посреднику о событиях.

## Подсистема логирования ЛР4

`LoggingProxy` — общий журнал для фасада, складов, менеджера заказов и обработчика ввода. Прокси передаёт события выбранному логгеру и закрывает предыдущий при смене. Консольный и файловый логгеры форматируют события общим интерфейсом. Файловый логгер пишет в UTF-8, а `NullLogger` отключает запись.

`InputProcessor` регистрирует команды пользователя и ошибки. `Warehouse` пишет события склада и изменения цен, а `OrderManager` — создание заказов и смену их статусов.

- `set_logger console`, `set_logger file <имя файла>`, `set_logger null` переключают место записи.
- `set_format text`, `set_format json`, `set_format csv` переключают формат. В JSON файл записывается по одному объекту на строку.

```mermaid
classDiagram
    class ILogger {
        <<interface>>
    }
    class ILogFormatter {
        <<interface>>
    }
    class Level {
        <<enumeration>>
    }
    class Source {
        <<enumeration>>
    }
    ConsoleLogger ..|> ILogger
    FileLogger ..|> ILogger
    NullLogger ..|> ILogger
    LoggingProxy ..|> ILogger
    LoggingProxy --> ILogger : текущий логгер
    LoggingProxy --> ILogFormatter : текущий форматтер
    ConsoleLogger --> ILogFormatter
    FileLogger --> ILogFormatter
    TextFormatter ..|> ILogFormatter
    JsonFormatter ..|> ILogFormatter
    CsvFormatter ..|> ILogFormatter
    ILogger ..> LogEvent : log
    ILogFormatter ..> LogEvent : format
    LogEvent --> Level
    LogEvent --> Source
    ShopFacade --> ILogger
    ShopFacade ..> LoggingProxy : переключение
    Warehouse --> ILogger
    OrderManager --> ILogger
    InputProcessor --> ILogger
    InputProcessor --> Handler
    SetLoggerHandler --|> Handler
    SetFormatHandler --|> Handler
    SetLoggerHandler ..> SetLoggerCommand : создаёт
    SetFormatHandler ..> SetFormatCommand : создаёт
    SetLoggerCommand --|> Command
    SetFormatCommand --|> Command
    SetLoggerCommand --> ShopFacade : setLogger
    SetFormatCommand --> ShopFacade : setFormat
```

## Паттерны

### Фасад (`ShopFacade`)
Единая точка входа для команд. Он только делегирует и не содержит правил предметной области. Операции с товарами (добавить, изменить цену и остаток, удалить, показать) он передаёт складам (новый товар создаётся через фабрику), смену статусов заказа (`confirmPayment`, `shipOrder`, `cancelOrder`) передаёт `OrderManager`, пополнение счёта передаёт `PaymentService`, а операции, которые затрагивают несколько подсистем сразу (`createOrder`, перемещение между складами), передаёт посреднику. Проверки остатков, статусов, оплаты и доставки остаются в подсистемах.

### Посредник (`ShopMediator`)
Единственное место, где известно, как подсистемы взаимодействуют друг с другом. Подсистемы не обращаются друг к другу напрямую, а сообщают посреднику о событиях:

| Событие | Что делает посредник |
|---|---|
| создание заказа (`createOrder`) | находит товары на складах, создаёт заказ, выбирает доставку и оформляет заказ; при сбое отменяет созданный заказ |
| заказ оформлен | проверяет остатки на всех складах и резервирует товары |
| оплата подтверждена | проверяет резерв и доставку, списывает деньги через `PaymentService` |
| заказ отправлен | планирует доставку через `DeliveryService` |
| заказ отменён | возвращает товары на склад и деньги клиенту |
| товар удаляют (`notifyProductRemoving`) | отказывает, если товар зарезервирован в заказе, который ещё можно отменить (в ожидании или оплаченном); после отправки или отмены заказа удаление разрешено |
| товар добавлен или перемещён | выводит сообщение (перемещение зарезервированного товара разрешено) |
| цена товара изменена | обновляет цену в ожидающих заказах, которые ещё не зарезервированы |

### Команда (`Command`, `CommandInvoker`, `CommandHistory`)
Каждое действие пользователя это объект команды с параметрами. Команда знает только фасад. `CommandInvoker` выполняет команду и, если она откатываемая, кладёт её в `CommandHistory` (стек, по умолчанию 20 команд).
Команда `undo` достаёт последнюю команду и вызывает её `undo()`.

| Откатываются | Не откатываются |
|---|---|
| `add product`, `remove product`, `change price`, `change quantity`, `move product to`, `create order` | `confirm payment`, `ship order`, `cancel order`, `deposit`, `show ...`, `help`, `undo` |

Статус заказа движется только вперёд, поэтому оплату, отправку и отмену заказа откатить нельзя.

### Цепочка обязанностей (`Handler`)

Каждый обработчик проверяет, его ли это команда (`canHandle`), разбирает аргументы (с поддержкой кавычек и
проверкой типов) и создаёт нужную команду. Если строка ему не подходит, он передаёт её следующему. Если не
подошёл никто, выбрасывается ошибка «Неизвестная команда». Обработчик только создаёт команду и ничего не
выполняет: выполнение остаётся за `CommandInvoker`.

## Формат команд

```
add product <тип> "<название>" <цена> <количество> <вес>
change price <ID товара> <изменение цены>
change quantity <ID товара> <изменение количества>
move product to <ID товара> <ID старого склада> <ID нового склада>
remove product <ID товара> <ID склада>
create order <клиент> <ID товара>:<количество> ... <доставка>
cancel order <ID заказа>
confirm payment <ID заказа>
ship order <ID заказа>
deposit <клиент> <сумма>
show products | show orders | show statistics
undo | help | exit
```

Типы товаров: `smartphone`, `laptop`, `tshirt`, `jacket`, `bread`, `milk`. Доставка: `courier` (`курьер`),
`post` (`почта`), `pickup` (`самовывоз`). Счёт клиента создаётся при первом заказе, пополняется командой `deposit`.

## Демонстрационные сценарии

### Сценарий 1. Добавление товаров и просмотр склада
```
> add product smartphone "iPhone 15" 100000 5 0.3
Товар iPhone 15 добавлен на склад Основной склад
> add product laptop "MacBook Pro" 200000 3 2
Товар MacBook Pro добавлен на склад Основной склад
> show products
----------Основной склад--------------
ID: 1 name: iPhone 15 category: Electronics price: 100000$ quantity: 5 weight: 0.3 kg
ID: 2 name: MacBook Pro category: Electronics price: 200000$ quantity: 3 weight: 2.0 kg
----------Резервный склад--------------
Склад пуст
```

### Сценарий 2. Создание заказа с доставкой и оплатой
```
> deposit Иван 1000000
> create order Иван 1:1 2:1 courier
Заказ c ID 1 оформлен. Резервируем товары на складах
Товар iPhone 15 зарезервирован на складе Основной склад
Товар MacBook Pro зарезервирован на складе Основной склад
> confirm payment 1
> show orders
ID order: 1 name customer: Иван status: Paid total price: 300000.0$
ID: 1 name: iPhone 15 category: Electronics price: 100000$ quantity: 1 weight: 0.3 kg
ID: 2 name: MacBook Pro category: Electronics price: 200000$ quantity: 1 weight: 2.0 kg
```

### Сценарий 3. Изменение цены и остатка, откат изменений
Две команды `undo` возвращают количество и цену в исходное состояние.
```
> change price 1 -10000
> change quantity 1 -2
> show products
----------Основной склад--------------
ID: 1 name: iPhone 15 category: Electronics price: 90000$ quantity: 2 weight: 0.3 kg
ID: 2 name: MacBook Pro category: Electronics price: 200000$ quantity: 2 weight: 2.0 kg
----------Резервный склад--------------
Склад пуст
> undo
> undo
> show products
----------Основной склад--------------
ID: 1 name: iPhone 15 category: Electronics price: 100000$ quantity: 4 weight: 0.3 kg
ID: 2 name: MacBook Pro category: Electronics price: 200000$ quantity: 2 weight: 2.0 kg
----------Резервный склад--------------
Склад пуст
```

### Сценарий 4. Отмена и отправка заказа
```
> create order Иван 1:1 pickup
Заказ c ID 2 оформлен. Резервируем товары на складах
Товар iPhone 15 зарезервирован на складе Основной склад
> cancel order 2
> ship order 1
Курьер: Заказ #1 (2.3 кг) передан курьеру. Стоимость: 500.0$. Доставка запланирована в течение двух дней
> show statistics
=========== СТАТИСТИКА ЗАКАЗОВ ===========
Всего заказов: 2
Активных заказов : 1
Заказы в ожидании: 0
Оплаченные заказы: 1
Доставленные заказы: 0
Отмененные заказы: 1
Общая выручка: 300000.0 рублей
```

### Сценарий 5. Координация через посредника
При создании заказа посредник резервирует товар на складе. Весь остаток MacBook Pro зарезервирован, поэтому
товар исчезает из списка активных. Пока заказ ждёт оплаты, посредник не даёт удалить зарезервированный товар.
После отмены заказа посредник возвращает товар на склад.
```
> create order Иван 2:2 courier
Заказ c ID 3 оформлен. Резервируем товары на складах
Товар MacBook Pro зарезервирован на складе Основной склад
> show products
----------Основной склад--------------
ID: 1 name: iPhone 15 category: Electronics price: 100000$ quantity: 4 weight: 0.3 kg
----------Резервный склад--------------
Склад пуст
> remove product 2 1
Ошибка: нельзя удалить товар MacBook Pro (ID 2): он зарезервирован в заказе #3
> cancel order 3
> show products
----------Основной склад--------------
ID: 1 name: iPhone 15 category: Electronics price: 100000$ quantity: 4 weight: 0.3 kg
ID: 2 name: MacBook Pro category: Electronics price: 200000$ quantity: 2 weight: 2.0 kg
----------Резервный склад--------------
Склад пуст
> show statistics
=========== СТАТИСТИКА ЗАКАЗОВ ===========
Всего заказов: 3
Активных заказов : 1
Заказы в ожидании: 0
Оплаченные заказы: 1
Доставленные заказы: 0
Отмененные заказы: 2
Общая выручка: 300000.0 рублей
```

### Ошибки ввода
Ошибка не завершает программу: сообщение выводится, и ввод продолжается.
```
> add product smartphone "iPhone 15 100000 5 0.3
Ошибка: в запросе пропущена кавычка "
> add product smartphone Pixel abc 5 0.3
Ошибка: цена должно быть целым числом, получено 'abc'
> change quantity 1 -100
Ошибка: такого количества товара нет на складе
> fly to moon
Неизвестная команда: fly to moon
```

## Владение объектами и копирование

Присваивание второй переменной создаёт ещё одну **ссылку** на тот же объект, а не независимую копию.
`final` запрещает только переприсваивание переменной, но не делает объект неизменяемым.
Проверка из `Main`:

```
original == secondLink: true
original == copy:       false
Цена через original: 100001, через secondLink: 100001, в независимой копии: 100000
```

`secondLink` меняет цену того же объекта, на который указывает `original`, а `copy` остаётся независимой.
Поэтому владение объектами в приложении описано явно:

| Объект | Кто им владеет | Как передаётся |
|---|---|---|
| `Product` на складе | `Warehouse` (карты активных и архивных товаров) | `findById` отдаёт ту же ссылку; `getActiveProducts` отдаёт неизменяемое представление, но товары в нём те же. Менять товар нужно через склад или фасад |
| Товар внутри заказа | `Order` | `Order.addItem` кладёт **копию** (`product.copy()`), поэтому изменения на складе заказ не затрагивают. Цену в ожидающих заказах обновляет только посредник, и только до резервирования |
| Значения `Price`, `Quantity`, `Weight` | своего товара | при копировании товара создаются новые значения, а не те же объекты |
| Параметры команды | команда | `CreateOrderCommand` копирует карту товаров в конструкторе (`new HashMap<>(items)`) |
| Удалённый товар | `RemoveProductCommand` | хранит ссылку на сам удалённый объект, чтобы `undo` вернул тот же товар с прежним ID |
| Созданный товар | `AddProductCommand` | хранит ссылку на созданный товар, чтобы `undo` смог его удалить |
| Подсистемы | создаются один раз в `Main` | фасад и посредник получают ссылки на одни и те же объекты, а не копии |

## Ограничения

- Заказ, который не удалось создать после появления в системе, остаётся в статистике как отменённый.
- `undo` для `create order` отменяет созданный заказ. Если заказ успели оплатить, он отменяется с возвратом денег,
  а если он уже отправлен или отменён, откат невозможен и выводится сообщение об ошибке.
- Идентификаторы товаров, заказов и складов выдаются статическими счётчиками и не сбрасываются в течение запуска.

## Выводы

Четыре паттерна распределяют ответственность: цепочка превращает текст в команду, команда оформляет действие
в объект с историей и откатом, фасад даёт простой вход в магазин, а посредник согласует склад, заказы, оплату и
доставку, не связывая их между собой. Благодаря этому новую команду можно добавить, не трогая подсистемы, а правила
взаимодействия подсистем меняются в одном месте.
