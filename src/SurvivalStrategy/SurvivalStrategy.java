package SurvivalStrategy;
import Entity.Animal.Animal;
import Environment.Environment;
import Vector2D.Vector2D;
public interface SurvivalStrategy {
	public void executeAction(Animal animal,Environment env);	
}
