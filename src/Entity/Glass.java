package Entity;

import java.awt.Color;

import Environment.Environment;

public class Glass extends Plant {
	public Glass(double x,double y,Environment env){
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
