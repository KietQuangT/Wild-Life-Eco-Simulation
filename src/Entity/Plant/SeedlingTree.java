package Entity.Plant;

import java.awt.Color;

import Entity.Animal.Animal;
import Entity.Entity;
import Environment.Environment;

public class SeedlingTree extends Tree {
	private static final int SEEDLING_SIZE = 8;
	private static final int MIN_GROWTH_DELAY_MS = 2 * 60 * 1000;
	private static final int MAX_GROWTH_DELAY_MS = 3 * 60 * 1000;

	private final long spawnedAtMs;
	private final int growthDelayMs;

	public SeedlingTree(double x, double y, Environment env) {
		super(x, y, env, SEEDLING_SIZE, new Color(170, 220, 120));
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
