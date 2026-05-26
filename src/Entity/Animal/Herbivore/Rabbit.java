package Entity.Animal.Herbivore;
import java.awt.Color;

import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
public class Rabbit extends Herbivore {
	public Rabbit(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);	
		this.buffForest=1.5;
		this.buffLake=0.25;
		this.speed=2;
		this.thirst=100;
		this.hunger=100;
		this.size=15;
		this.color=Color.WHITE;
		this.setCurrentStrategy(new PassiveStrategy());
	}
	
	
}
