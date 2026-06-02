package wildlife.entity.plant;

import java.awt.Color;

import wildlife.entity.animal.Animal;
import wildlife.entity.Entity;
import wildlife.environment.Environment;

public class YoungTree extends Tree {
    private static final int YOUNG_SIZE = 12;
    private static final int MIN_GROWTH_DELAY_MS = 60 * 1000;
    private static final int MAX_GROWTH_DELAY_MS = 90 * 1000;

    private final long spawnedAtMs;
    private final int growthDelayMs;

    public YoungTree(double x, double y, Environment env) {
        super(x, y, env, YOUNG_SIZE, new Color(90, 170, 90));
        this.spawnedAtMs = System.currentTimeMillis();
        this.growthDelayMs = MIN_GROWTH_DELAY_MS
                + (int) (Math.random() * (MAX_GROWTH_DELAY_MS - MIN_GROWTH_DELAY_MS + 1));
    }

    @Override
    public boolean isSolidObstacle() {
        return false;
    }

    @Override
    public void update(Environment env) {
        if (!isAlive()) return;

        long elapsed = System.currentTimeMillis() - this.spawnedAtMs;
        if (elapsed < this.growthDelayMs) return;

        if (!canGrowToMatureTree(env)) return;

        env.spawnEntity(new MatureTree(this.x, this.y, env));
        this.setAlive(false);
    }

    public double getGrowthProgress() {
        long elapsed = System.currentTimeMillis() - this.spawnedAtMs;
        return Math.max(0.0, Math.min(1.0, elapsed / (double) this.growthDelayMs));
    }

    private boolean canGrowToMatureTree(Environment env) {
        double matureRadius = Tree.MATURE_SIZE / 2.0;
        for (Entity e : env.getEntities()) {
            if (e == this || !e.isAlive() || !(e instanceof Animal)) continue;

            double dx = this.x - e.getX();
            double dy = this.y - e.getY();
            double distance = Math.hypot(dx, dy);
            double minimumSafeDistance = matureRadius + (e.getSize() / 2.0);
            if (distance < minimumSafeDistance) {
                return false;
            }
        }
        return true;
    }
}
