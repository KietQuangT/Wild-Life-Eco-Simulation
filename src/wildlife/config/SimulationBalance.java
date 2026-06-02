package wildlife.config;

/**
 * Central balance knobs — tuned for longer-lasting populations without changing core mechanics.
 */
public final class SimulationBalance {

    private SimulationBalance() {}

    // --- Setup defaults ---
    public static final int DEFAULT_FOREST_PERCENT = 40;
    public static final int DEFAULT_LAKE_PERCENT = 20;
    public static final int DEFAULT_RABBITS = 30;
    public static final int DEFAULT_WOLVES = 5;
    public static final int DEFAULT_TREES = 28;
    public static final int DEFAULT_GRASS = 100;
    public static final int DEFAULT_FISH = 6;
    public static final int DEFAULT_ALGA = 12;
    public static final int DEFAULT_ELEPHANTS = 3;
    public static final int DEFAULT_STONES = 10;

    public static final int SEEDLING_TREES_AT_START = 3;

    // --- Metabolism (per game-minute tick when not eating) ---
    public static final double HUNGER_DECAY_PER_TICK = 0.008;
    public static final double THIRST_DECAY_NORMAL = 0.018;
    public static final double THIRST_DECAY_BREEDING = 0.013;

    // --- Reproduction ---
    public static final double BREEDING_ROLL_CHANCE = 0.002;
    public static final double BREEDING_MIN_HUNGER = 72;
    public static final double BREEDING_MIN_THIRST = 78;
    public static final int BIRTHING_FRAMES = 60;
    public static final double BIRTH_HUNGER_COST = 35;

    // --- Grass respawn (ms) ---
    public static final int GRASS_RESPAWN_MIN_MS = 1500;
    public static final int GRASS_RESPAWN_MAX_MS = 3200;
    public static final int GRASS_INITIAL_DELAY_MIN_MS = 4000;
    public static final int GRASS_INITIAL_DELAY_MAX_MS = 7000;

    // --- Game loop ---
    public static final int LOOP_SLEEP_MS = 30;

    /** Ms ảo tích lũy mỗi frame để tạo 1 phút đồng hồ (khớp ~1s thật ở 1x). */
    public static final int MS_PER_GAME_MINUTE = 1000;

    /** Đổi mùa sinh sản / bình thường theo phút game. */
    public static final int SEASON_TOGGLE_EVERY_GAME_MINUTES = 180;
}
