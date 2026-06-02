package wildlife.entity.obstacle;

import java.awt.Color;

import wildlife.entity.plant.Plant;
import wildlife.environment.Environment;

public class Stone extends Plant {

	public Stone(double x, double y, Environment env) {
		// TODO Auto-generated constructor stub
		super(x, y, env);
		this.size = 30+(int)(Math.random()*6);
		this.growthRate = 0; 
		this.color = new Color(64, 64, 64); // Màu xám đá
	}

	@Override
	public void update(Environment env) {
		// TODO Auto-generated method stub
		if (!isAlive()) return;
	}
}