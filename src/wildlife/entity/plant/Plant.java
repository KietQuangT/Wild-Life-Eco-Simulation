package wildlife.entity.plant;

import wildlife.entity.Entity;
import wildlife.environment.Environment;
public abstract class Plant extends Entity {
	protected int growthRate;
	public Plant(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		super(x,y,env);
	}

}
