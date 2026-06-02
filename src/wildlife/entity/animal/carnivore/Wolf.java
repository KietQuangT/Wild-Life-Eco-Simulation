package wildlife.entity.animal.carnivore;

import java.awt.Color;
import java.util.List;
import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.entity.animal.herbivore.Elephant;
import wildlife.entity.animal.herbivore.Herbivore;
import wildlife.environment.Environment;
import wildlife.event.EventManager;
import wildlife.event.EventType;
import wildlife.strategy.AggressiveStrategy;
import wildlife.strategy.FindFoodStrategy;
import wildlife.strategy.FindWaterStrategy;
import wildlife.strategy.HunterStrategy;
import wildlife.strategy.PassiveStrategy;
import wildlife.strategy.ScaredStrategy;

/**
 * Wolf: hunts herbivores (not elephants), flees elephants.
 */
public class Wolf extends Carnivore {

    private int scaredCooldown = 0;

    public Wolf(double x, double y, Environment env) {
        super(x, y, env);
        buffForest = 0.75;
        speed = 2.3;
        thirst = 100;
        hunger = 100;
        size = 22;
        reproductionRate = 0.25;
        color = Color.RED;
        vision = 150;
        setCurrentStrategy(new PassiveStrategy());
    }

    @Override
    public boolean eat(Entity food) {
        if (canEat(food) && food.isAlive() && isCloseEnoughToEat(food)) {
            if (food instanceof Animal prey && prey.isGrabbed()) {
                return false;
            }
            if (food instanceof Animal prey) {
                prey.setGrabbed(true);
            }
            targetFood = food;
            timeEat = 5000 + (int) (Math.random() * 1000);
            eatingTimer = timeEat;
            return true;
        }
        return false;
    }

    @Override
    public void finishEating() {
        if (targetFood != null && targetFood.isAlive() && isCloseEnoughToEat(targetFood)) {
            hunger += 50;
            if (hunger > maxHunger) {
                hunger = maxHunger;
            }
            EventManager.addEvent(
                    EventType.EAT,
                    getClass().getSimpleName()
                            + " ate "
                            + targetFood.getClass().getSimpleName()
                            + " at ("
                            + (int) getX()
                            + ", "
                            + (int) getY()
                            + ")");
            targetFood.setAlive(false);
        }
        targetFood = null;
    }

    @Override
    public void updateStrategy(Environment env) {
        if (scaredCooldown > 0) {
            scaredCooldown--;
        } else if (thirst >= maxThirst) {
            thirst = maxThirst;
            onDrink();
            if (currentStrategy instanceof FindWaterStrategy) {
                setDrinking(false);
                setCurrentStrategy(null);
            }
        }

        List<Entity> inVision = env.getEntitiesInRadius(getX(), getY(), getVision());
        boolean seePrey = false;
        boolean seeElephant = false;

        if (inVision != null && !inVision.isEmpty()) {
            for (Entity e : inVision) {
                if (e != this && e instanceof Herbivore && e.isAlive()) {
                    if (e instanceof Elephant) {
                        seeElephant = true;
                        break;
                    }
                    seePrey = true;
                }
            }
        }

        if (hunger <= 20 || thirst < 20) {
            setDrinking(false);
            scaredCooldown = 0;
            if (!(currentStrategy instanceof AggressiveStrategy)) {
                setCurrentStrategy(new AggressiveStrategy());
            }
            return;
        }

        if (seeElephant) {
            setDrinking(false);
            if (targetFood != null || eatingTimer > 0) {
                if (targetFood instanceof Animal prey) {
                    prey.setGrabbed(false);
                }
                targetFood = null;
                eatingTimer = 0;
            }
            scaredCooldown = 40;
            if (!(currentStrategy instanceof ScaredStrategy)) {
                setCurrentStrategy(new ScaredStrategy());
            }
        } else {
            if (scaredCooldown > 0) {
                if (!(currentStrategy instanceof ScaredStrategy)) {
                    setCurrentStrategy(new ScaredStrategy());
                }
                return;
            }

            boolean prioritizeWater = thirst <= 66.6 || currentStrategy instanceof FindWaterStrategy;
            boolean prioritizeFood = hunger <= 70;

            if (prioritizeWater) {
                if (!(currentStrategy instanceof FindWaterStrategy)) {
                    setCurrentStrategy(new FindWaterStrategy());
                }
            } else if (prioritizeFood) {
                if (seePrey) {
                    if (!(currentStrategy instanceof HunterStrategy)) {
                        setCurrentStrategy(new HunterStrategy());
                    }
                } else if (!(currentStrategy instanceof FindFoodStrategy)) {
                    setCurrentStrategy(new FindFoodStrategy());
                }
            } else if (!(currentStrategy instanceof PassiveStrategy)) {
                setCurrentStrategy(new PassiveStrategy());
            }
        }
    }

    @Override
    public boolean canEat(Entity food) {
        if (food instanceof Herbivore prey && !(food instanceof Elephant)) {
            return !prey.isGrabbed();
        }
        return false;
    }

    @Override
    protected void reproduce(Environment env) {
        trySpawnTerrestrialOffspring(env, 12.0, 10, 50.0, Wolf::new);
    }
}
