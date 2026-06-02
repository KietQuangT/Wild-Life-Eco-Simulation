package wildlife.strategy;
import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.util.Vector2D;
public interface SurvivalStrategy {
	public void executeAction(Animal animal,Environment env);	
}
