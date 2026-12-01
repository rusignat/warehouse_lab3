package command.commandType;

import command.Command;
import facade.ShopFacade;

public class HelpCommand extends Command {
    public HelpCommand(ShopFacade facade) {
        super(facade);
    }

    @Override
    public void execute() {
        System.out.println("Доступные команды:");
        System.out.println("  add product <тип> \"<название>\" <цена> <количество> <вес>");
        System.out.println("  change price <ID товара> <изменение цены>");
        System.out.println("  change quantity <ID товара> <изменение количества>");
        System.out.println("  move product to <ID товара> <ID старого склада> <ID нового склада>");
        System.out.println("  remove product <ID товара> <ID склада>");
        System.out.println("  create order <клиент> <ID товара>:<количество> ... <доставка>");
        System.out.println("  cancel order <ID заказа>");
        System.out.println("  confirm payment <ID заказа>");
        System.out.println("  ship order <ID заказа>");
        System.out.println("  deposit <клиент> <сумма>");
        System.out.println("  show products | show orders | show statistics");
        System.out.println("  set_logger <console|file|null> [имя файла]");
        System.out.println("  set_format <text|json|csv>");
        System.out.println("  undo | help | exit");
    }
}