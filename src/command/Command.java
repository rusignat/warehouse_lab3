package command;

import facade.ShopFacade;

public abstract class Command {
    protected final ShopFacade facade;

    public Command(ShopFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("Ошибка: Фасад не может быть null");
        }
        this.facade = facade;
    }

    public abstract void execute();

    public boolean isLoggable() { return true;}
    public boolean isUndoable() { return false;}
    public void undo() {
        throw new UnsupportedOperationException("Эту команду нельзя отменить");
    }
}