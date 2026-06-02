package wildlife.entity.animal;

import java.util.List;

import wildlife.entity.Entity;
import wildlife.environment.Environment;

/**
 * Land animals share safe terrestrial spawn logic for offspring.
 */
public abstract class TerrestrialAnimal extends Animal {

    @FunctionalInterface
    public interface OffspringFactory {
        Animal create(double x, double y, Environment env);
    }

    protected TerrestrialAnimal(double x, double y, Environment env) {
        super(x, y, env);
    }

    protected Animal trySpawnTerrestrialOffspring(
            Environment env,
            double babySize,
            int attempts,
            double spawnRadius,
            OffspringFactory factory) {

        double halfSize = babySize / 2.0;
        double babyX = getX();
        double babyY = getY();

        for (int i = 0; i < attempts; i++) {
            double tempX = getX() + (Math.random() * spawnRadius * 2 - spawnRadius);
            double tempY = getY() + (Math.random() * spawnRadius * 2 - spawnRadius);

            tempX = clamp(tempX, halfSize, env.getWidth() - halfSize);
            tempY = clamp(tempY, halfSize, env.getHeight() - halfSize);

            if (!env.isTerrestrialTerrainAt(tempX, tempY)) {
                continue;
            }

            if (!collidesWithEntitiesAt(env, tempX, tempY, babySize)) {
                babyX = tempX;
                babyY = tempY;
                Animal baby = factory.create(babyX, babyY, env);
                baby.setHasBredThisSeason(true);
                env.spawnEntity(baby);
                onBirth(baby);
                return baby;
            }
        }
        return null;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private boolean collidesWithEntitiesAt(Environment env, double x, double y, double babySize) {
        double halfSize = babySize / 2.0;
        List<Entity> nearby = env.getEntitiesInRadius(x, y, babySize * 2);
        if (nearby == null) {
            return false;
        }
        for (Entity e : nearby) {
            if (e != this && e.isAlive()) {
                double dist = Math.hypot(x - e.getX(), y - e.getY());
                if (dist < halfSize + e.getSize() / 2.0 + 2) {
                    return true;
                }
            }
        }
        return false;
    }
}
