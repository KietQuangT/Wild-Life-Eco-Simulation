package Entity.Animal.Carnivore;
import java.awt.Color;

import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
public class Wolf extends Carnivore{

	public Wolf(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.buffLake=0.25;
		this.buffForest=0.75;
		this.speed=2.5;
		this.thirst=100;
		this.hunger=100;
		this.size=17;
		this.color=Color.RED;
		this.setCurrentStrategy(new PassiveStrategy());
	}

}
