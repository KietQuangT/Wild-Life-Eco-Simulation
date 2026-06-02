package wildlife.entity.plant;

import java.awt.Color;

import wildlife.environment.Environment;

public class MatureTree extends Tree {
	public MatureTree(double x, double y, Environment env) {
		super(x, y, env, Tree.MATURE_SIZE, Color.YELLOW);
	}
}
