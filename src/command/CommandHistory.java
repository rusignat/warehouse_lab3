package command;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> history = new ArrayDeque<>();
    private int maxSizeHistory = 20;

    public void push(Command command) {
        if (history.size() == maxSizeHistory) {
            history.pollLast();
        }
        history.push(command);
    }

    public void undo() {
        if (history.isEmpty()) {
            System.out.println("Отмена действия невозможна, так как не было еще действий");
            return;
        }
        history.pop().undo();
    }

    public Command getLastCommand() {
        return history.peek();
    }

    public void setMaxSizeHistory(int maxSizeHistory) {this.maxSizeHistory = maxSizeHistory;}
    public int getMaxSizeHistory() {return maxSizeHistory;}
}
