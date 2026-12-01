package command;

import facade.ShopFacade;

public class SetFormatCommand extends Command {
    private final String formatType;

    public SetFormatCommand(ShopFacade facade, String formatType) {
        super(facade);
        this.formatType = formatType;
    }

    @Override
    public void execute() {
        facade.setFormat(formatType);
    }

    @Override
    public boolean isLoggable() { return false;}
}