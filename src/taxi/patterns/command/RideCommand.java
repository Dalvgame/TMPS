package taxi.patterns.command;

public interface RideCommand {
    void execute();
    void undo();
    String describe();
}