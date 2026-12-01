package taxi.patterns.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RideCommandInvoker {
    private final Deque<RideCommand> history = new ArrayDeque<>();

    public boolean execute(RideCommand command) {
        try {
            command.execute();
            history.push(command);
            return true;
        } catch (IllegalStateException e) {
            System.out.println("[REJECTED] " + command.describe() + " -> " + e.getMessage());
            return false;
        }
    }

    public boolean undoLast() {
        if (history.isEmpty()) {
            return false;
        }
        RideCommand command = history.pop();
        command.undo();
        System.out.println("[UNDONE] " + command.describe());
        return true;
    }

    /** Newest first. */
    public List<String> getHistory() {
        List<String> result = new ArrayList<>();
        for (RideCommand command : history) {
            result.add(command.describe());
        }
        return result;
    }
}