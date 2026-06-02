package wildlife.environment;

import java.util.ArrayList;
import java.util.List;
import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.util.Vector2D;

public abstract class Environment {
	private GameClock Clock;
    private final List<Entity> entities = new ArrayList<>();
    protected int width;
    protected int height;

    public Environment(int width, int height) {
        this.width = width;
        this.height = height;
        this.Clock=new GameClock();
    }
    
    public GameClock getClock() {
		return Clock;
	}

	public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
    public void spawnEntity(Entity e) {
        this.entities.add(e);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public List<Entity> getEntitiesInRadius(double x, double y, double radius) {
        List<Entity> foundEntities = new ArrayList<>();
        for (Entity e : entities) {
            if (!e.isAlive()) {
                continue;
            }
            double dx = e.getX() - x;
            double dy = e.getY() - y;
            double distanceSquared = (dx * dx) + (dy * dy);
            double radiusSquared = radius * radius;
            if (distanceSquared <= radiusSquared) {
                foundEntities.add(e);
            }
        }
        return foundEntities;
    }

    public void applySurvivalRules(Animal animal) {
        // Override in concrete environments (e.g. Map).
    }

    public double getTotalArea() {
        return width * height;
    }

    /**
     * True when the sampled map pixel is not water (walkable for terrestrial animals).
     * Out-of-bounds coordinates return false.
     */
    public boolean isTerrestrialTerrainAt(double worldX, double worldY) {
        int px = (int) Math.round(worldX);
        int py = (int) Math.round(worldY);
        if (px < 0 || px >= width || py < 0 || py >= height) {
            return false;
        }
        return onLand(px, py);
    }

    public abstract boolean onLand(int x, int y);

    public abstract double getPercentLake();

    /**
     * Repulsion from water/lake tiles near (worldX, worldY), same idea as steering away from obstacles.
     * Default: no contribution. Map overrides using terrain pixels.
     */
    public Vector2D getWaterAvoidanceVector(double worldX, double worldY, double radarRadius) {
        return new Vector2D(0, 0);
    }
}
