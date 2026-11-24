package handler;

import command.Command;
import facade.ShopFacade;

public abstract class Handler {
    private Handler next;
    protected final ShopFacade facade;

    public Handler(ShopFacade facade) {
        if (facade == null) throw new IllegalArgumentException("Ошибка: фасад не должен быть null");
        this.facade = facade;
    }

    public Command handle(String input) {
        if (input == null || input.isBlank()) throw new IllegalArgumentException("Ошибка: строка ввода не может быть пустая");

        if (canHandle(input)) {
            return  createCommand(input);
        }
        if (next != null) {
            return next.handle(input);
        }
        throw new IllegalArgumentException("Неизвестная команда: " + input);
    }

    public Handler setNext(Handler next) {
        this.next = next;
        return next;
    }

    protected abstract boolean canHandle(String input);
    protected abstract Command createCommand(String input);
}
