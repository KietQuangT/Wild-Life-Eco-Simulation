package Entity.Plant;

import java.awt.Color;

import Environment.Environment;

public class Stone extends Plant {

	public Stone(double x, double y, Environment env) {
		// TODO Auto-generated constructor stub
		super(x, y, env);
		this.size = 12;
		this.growthRate = 0; 
		this.color = new Color(120, 120, 120); // Màu xám đá
	}

	@Override
	public void update(Environment env) {
		// TODO Auto-generated method stub
		if (!isAlive()) return;
	}
}