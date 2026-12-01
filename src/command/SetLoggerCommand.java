package command;

import facade.ShopFacade;

public class SetLoggerCommand extends Command {
    private final String loggerType;

    public SetLoggerCommand(ShopFacade facade, String loggerType) {
        super(facade);
        this.loggerType = loggerType;
    }

    @Override
    public void execute() {
        facade.setLogger(loggerType);
    }

    @Override
    public boolean isLoggable() { return false;}
}