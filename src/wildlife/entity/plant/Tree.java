package wildlife.entity.plant;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import wildlife.environment.Environment;

public abstract class Tree extends Plant {

	public static final int MATURE_SIZE = 20;
    private final List<Apple> apples = new ArrayList<>();
    private int appleRespawnTimer = 0;
    private int nextAppleRespawnFrames = 1200 + (int) (Math.random() * 200);

	protected Tree(double x, double y, Environment env, int size, Color color) {
		super(x, y, env);
		this.size = size;
		this.growthRate = 15;
		this.color = color;
	}

	/**
	 * Seedlings return false so animals can walk through them.
	 */
	public boolean isSolidObstacle() {
		return true;
	}

    public int getAppleCount() {
        int count = 0;
        for (Apple apple : apples) {
            if (apple.isAlive()) {
                count++;
            }
        }
        return count;
    }

	@Override
	public void update(Environment env) {
		if (!isAlive()) return;

        apples.removeIf(apple -> !apple.isAlive());

        boolean isBreedingSeason = env.getClock() != null && env.getClock().isBreedingSeason();
        int maxApples = isBreedingSeason ? 3 : 2;

        while (apples.size() > maxApples) {
            Apple removedApple = apples.remove(apples.size() - 1);
            removedApple.setAlive(false);
        }

        if (apples.size() >= maxApples) {
            appleRespawnTimer = 0;
            return;
        }

        appleRespawnTimer++;
        if (appleRespawnTimer >= nextAppleRespawnFrames) {
            appleRespawnTimer = 0;
            nextAppleRespawnFrames = 1200 + (int) (Math.random() * 200);
            spawnApple(env);
        }
	}

    private void spawnApple(Environment env) {
        double radius = this.getSize() / 2.0 - 5;
        double offsetX = (Math.random() * 2 - 1) * radius;
        double offsetY = (Math.random() * 2 - 1) * radius;

        Apple newApple = new Apple(this.x + offsetX, this.y + offsetY, env);
        apples.add(newApple);
        env.spawnEntity(newApple);
    }
}
