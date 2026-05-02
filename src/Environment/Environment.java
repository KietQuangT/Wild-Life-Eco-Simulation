package Environment;
import Entity.*;
import java.util.List;
import java.awt.Color;
import java.util.ArrayList;
public abstract class Environment {
	private List<Entity> entities = new ArrayList<>();
	protected int width;
    protected int height;
    public Environment(int width, int height) {
        this.width = width;
        this.height = height;
    }
	public double getWidth() {
		return width;
	}
	public double getHeight() {
		return height;
	}
	public void spawnEntity(Entity e) {
		this.entities.add(e);
	}
	public List<Entity> getEntities() {
		return entities;
	}
	public List<Entity> getEntitiesInRadius(double x,double y,double radius){
		List<Entity> foundEntities= new ArrayList<>();
		for (Entity e:entities) {
			if (!e.isAlive()) continue;
			double dx=e.getX()-x;
			double dy=e.getY()-y;
			double distanceSquared=(dx*dx)+(dy*dy);
			double radiusSquared=radius*radius;
			if (distanceSquared<=radiusSquared) {
				foundEntities.add(e);
			}
		}
		return foundEntities;
	}
	public void applySurvivalRules(Animal animal) {
		
	}
	public double getTotalArea() {
		return width*height;
	}
	public abstract boolean onLand(int x,int y); 
	public abstract double getPercentLake();
}
