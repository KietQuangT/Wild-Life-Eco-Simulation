package Entity;
import Environment.Environment;
import SurvivalStrategy.PassiveStrategy;
public class Wolf extends Carnivore{

	public Wolf(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);
		this.buffLake=0.25;
		this.buffForest=0.75;
		this.speed=3;
		this.thirst=5;
		this.hunger=5;
		this.size=17;
		this.setCurrentStrategy(new PassiveStrategy());
	}

}
