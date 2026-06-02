package wildlife.event;

public class GameEvent {

    private EventType type;
    private String message;

    public GameEvent(EventType type, String message) {
        this.type = type;
        this.message = message;
    }

    public EventType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}