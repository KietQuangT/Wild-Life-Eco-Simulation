package Event;

import java.util.ArrayList;
import java.util.List;

public class EventManager {

    private static final int MAX_EVENTS = 50;

    private static final List<GameEvent> events = new ArrayList<>();

    private EventManager() {
    }

    public static void addEvent(EventType type, String message) {
        events.add(new GameEvent(type, message));

        if (events.size() > MAX_EVENTS) {
            events.remove(0);
        }
    }

    public static List<GameEvent> getEvents() {
        return events;
    }

    public static void clearEvents() {
        events.clear();
    }
}