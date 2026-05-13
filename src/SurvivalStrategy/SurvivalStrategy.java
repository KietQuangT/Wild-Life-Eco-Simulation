package SurvivalStrategy;
import Environment.Environment;
import Vector2D.Vector2D;
import Entity.Animal;
public interface SurvivalStrategy {
	public void executeAction(Animal animal,Environment env);	
}
