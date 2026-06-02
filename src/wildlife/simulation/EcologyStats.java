package wildlife.simulation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.event.EventType;

/**
 * Ghi nhận quần thể theo thời gian, sự kiện ăn/uống/chết và chết theo chiến lược.
 */
public class EcologyStats {

    private static EcologyStats current;

    public static EcologyStats get() {
        return current;
    }

    public static void startNewSession() {
        current = new EcologyStats();
    }

    public static final String[] TRACKED_SPECIES = {
            "Rabbit", "Wolf", "Elephant", "Fish"
    };

    public static final String[] TRACKED_STRATEGIES = {
            "PassiveStrategy", "AggressiveStrategy", "FindFoodStrategy",
            "FindWaterStrategy", "HunterStrategy", "ScaredStrategy", "Unknown"
    };

    public record PopulationSnapshot(
            int gameMinute,
            Map<String, Integer> aliveCounts,
            Map<String, Integer> cumulativeDeaths) {}

    private final Map<String, Integer> eatCounts = new ConcurrentHashMap<>();
    private final Map<String, Integer> drinkCounts = new ConcurrentHashMap<>();
    private final Map<String, Integer> deathCounts = new ConcurrentHashMap<>();
    private final Map<String, Integer> deathsByStrategy = new ConcurrentHashMap<>();

    private final Map<String, Integer> cumulativeDeaths = new ConcurrentHashMap<>();

    private final List<PopulationSnapshot> timeline = Collections.synchronizedList(new ArrayList<>());

    public void recordEvent(EventType type, String message) {
        if (type == EventType.DEATH) {
            return;
        }
        String species = parseSpecies(message);
        if (species == null) {
            return;
        }
        switch (type) {
            case EAT -> increment(eatCounts, species);
            case DRINK -> increment(drinkCounts, species);
            case BIRTH -> { /* optional */ }
            default -> { }
        }
    }

    public void recordDeath(String species, String strategy) {
        increment(deathCounts, species);
        increment(cumulativeDeaths, species);
        String key = strategy != null && !strategy.isEmpty() ? strategy : "Unknown";
        increment(deathsByStrategy, key);
    }

    public void recordPopulationSnapshot(Environment env) {
        Map<String, Integer> alive = new LinkedHashMap<>();
        for (String s : TRACKED_SPECIES) {
            alive.put(s, 0);
        }
        synchronized (env.getEntities()) {
            for (Entity e : env.getEntities()) {
                if (!e.isAlive()) {
                    continue;
                }
                String name = e.getClass().getSimpleName();
                if (alive.containsKey(name)) {
                    alive.merge(name, 1, Integer::sum);
                }
            }
        }
        int minute = env.getClock().getElapsedGameMinutes();
        timeline.add(new PopulationSnapshot(minute, alive, new LinkedHashMap<>(cumulativeDeaths)));
        if (timeline.size() > 500) {
            timeline.remove(0);
        }
    }

    private static String parseSpecies(String message) {
        if (message == null || message.isBlank()) {
            return null;
        }
        String first = message.trim().split("\\s+")[0];
        for (String s : TRACKED_SPECIES) {
            if (s.equals(first)) {
                return s;
            }
        }
        return null;
    }

    private static void increment(Map<String, Integer> map, String key) {
        map.merge(key, 1, Integer::sum);
    }

    public int getEatCount(String species) {
        return eatCounts.getOrDefault(species, 0);
    }

    public int getDrinkCount(String species) {
        return drinkCounts.getOrDefault(species, 0);
    }

    public int getDeathCount(String species) {
        return deathCounts.getOrDefault(species, 0);
    }

    public int getDeathsByStrategy(String strategy) {
        return deathsByStrategy.getOrDefault(strategy, 0);
    }

    public List<PopulationSnapshot> getTimeline() {
        synchronized (timeline) {
            return new ArrayList<>(timeline);
        }
    }

    public Map<String, Integer> getDeathsByStrategyMap() {
        return new LinkedHashMap<>(deathsByStrategy);
    }

    public int getAliveNow(Environment env, String species) {
        int count = 0;
        synchronized (env.getEntities()) {
            for (Entity e : env.getEntities()) {
                if (e.isAlive() && species.equals(e.getClass().getSimpleName())) {
                    count++;
                }
            }
        }
        return count;
    }
}
