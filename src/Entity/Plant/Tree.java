package Entity.Plant;

import java.awt.Color;

import Environment.Environment;

public class Tree extends Plant{

	public Tree(double x,double y,Environment env){
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.size=20;
		this.growthRate=15;
		this.color=Color.YELLOW;
	}

	@Override
	public void update(Environment env) {
		// TODO Auto-generated method stub
		if (!isAlive()) return;
	}
}
