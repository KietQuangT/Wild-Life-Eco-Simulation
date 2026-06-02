package wildlife.entity;

import java.awt.Color;

import wildlife.environment.Environment;
import wildlife.event.EventManager;
import wildlife.event.EventType;

public abstract class Entity {
	protected double x;
	protected double y;
	protected boolean isAlive;
	protected int size;
	protected Environment env;
	protected Color color;
	public Color getColor() {
		return color;
	}

	public int getSize() {
		return size;
	}

	public boolean isAlive() {
		return isAlive;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}
	// thêm sự chết 
	public void setAlive(boolean alive) {

	    if (this.isAlive && !alive) {

	        EventManager.addEvent(
	            EventType.DEATH,
	            this.getClass().getSimpleName() + " died"
	        );
	    }

	    this.isAlive = alive;
	}

	public Entity(double x,double y,Environment env) {
		// TODO Auto-generated constructor stub
		this.x=x;
		this.y=y;
		this.isAlive=true;
		this.env=env;
	}
	public abstract void update(Environment env);
}
