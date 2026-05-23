package Entity.Plant;

import java.awt.Color;

import Environment.Environment;

public abstract class Tree extends Plant {

	public static final int MATURE_SIZE = 20;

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

	@Override
	public void update(Environment env) {
		if (!isAlive()) return;
	}
}
