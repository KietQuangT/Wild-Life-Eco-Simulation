package wildlife.entity.plant;

import java.awt.Color;

import wildlife.environment.Environment;

public class Grass extends Plant {
	public Grass(double x,double y,Environment env){
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.size=7;
		this.growthRate=15;
		this.color=Color.GREEN;
	}

	@Override
	public void update(Environment env) {
		// TODO Auto-generated method stub
		if (!isAlive()) return;
	}
}
