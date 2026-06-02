package wildlife.entity.animal.herbivore;

import java.awt.Color;
import java.util.List;
import wildlife.entity.Entity;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.entity.plant.Grass;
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
 * Rabbit: grass diet, flees wolves, breeds on land.
 */
public class Rabbit extends Herbivore {

    private static final double PREDATOR_RELEASE_FACTOR = 1.42;
    private static final int MAX_SCARED_COOLDOWN = 120;

    private int scaredCooldownTimer = 0;

    public Rabbit(double x, double y, Environment env) {
        super(x, y, env);
        buffForest = 1.5;
        speed = 2.0;
        thirst = 100;
        hunger = 100;
        size = 15;
        color = Color.WHITE;
        reproductionRate = 0.75;
        vision = 120;
        setCurrentStrategy(new PassiveStrategy());
    }

    private static boolean listHasLiveCarnivore(List<Entity> list, Entity self) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (Entity e : list) {
            if (e != self && e instanceof Carnivore && e.isAlive()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getPredatorAwarenessRadius() {
        if (getCurrentStrategy() instanceof ScaredStrategy) {
            return vision * PREDATOR_RELEASE_FACTOR;
        }
        return vision;
    }

    @Override
    public void updateStrategy(Environment env) {
        if (thirst >= maxThirst) {
            thirst = maxThirst;
            onDrink();
            if (currentStrategy instanceof FindWaterStrategy) {
                setDrinking(false);
                setCurrentStrategy(null);
            }
        }

        List<Entity> inStrictVision = env.getEntitiesInRadius(getX(), getY(), getVision());
        List<Entity> inLooseVision = env.getEntitiesInRadius(getX(), getY(), getVision() * PREDATOR_RELEASE_FACTOR);

        boolean predatorInSight = listHasLiveCarnivore(inStrictVision, this);
        boolean predatorStillNearby = listHasLiveCarnivore(inLooseVision, this);

        boolean isActivelyThreatened = predatorInSight
                || (getCurrentStrategy() instanceof ScaredStrategy && predatorStillNearby);

        if (isActivelyThreatened) {
            scaredCooldownTimer = MAX_SCARED_COOLDOWN;
        } else if (scaredCooldownTimer > 0) {
            scaredCooldownTimer--;
        }

        boolean shouldFlee = scaredCooldownTimer > 0;

        boolean seeFood = false;
        if (inStrictVision != null && !shouldFlee) {
            for (Entity e : inStrictVision) {
                if (e != this && canEat(e) && e.isAlive()) {
                    seeFood = true;
                    break;
                }
            }
        }

        if (hunger <= 20 || thirst <= 20) {
            setDrinking(false);
            scaredCooldownTimer = 0;
            if (!(getCurrentStrategy() instanceof AggressiveStrategy)) {
                setCurrentStrategy(new AggressiveStrategy());
            }
            return;
        }

        boolean prioritizeWater = thirst <= 66.6 || currentStrategy instanceof FindWaterStrategy;
        boolean prioritizeFood = hunger <= 60;

        if (shouldFlee) {
            setDrinking(false);
            if (!(getCurrentStrategy() instanceof ScaredStrategy)) {
                setCurrentStrategy(new ScaredStrategy());
            }
        } else if (prioritizeWater) {
            if (!(getCurrentStrategy() instanceof FindWaterStrategy)) {
                setCurrentStrategy(new FindWaterStrategy());
            }
        } else if (prioritizeFood) {
            if (seeFood) {
                if (!(getCurrentStrategy() instanceof HunterStrategy)) {
                    setCurrentStrategy(new HunterStrategy());
                }
            } else if (!(getCurrentStrategy() instanceof FindFoodStrategy)) {
                setCurrentStrategy(new FindFoodStrategy());
            }
        } else if (!(getCurrentStrategy() instanceof PassiveStrategy)) {
            setCurrentStrategy(new PassiveStrategy());
        }
    }

    @Override
    public boolean eat(Entity food) {
        if (canEat(food) && food.isAlive() && isCloseEnoughToEat(food)) {
            targetFood = food;
            timeEat = 500;
            eatingTimer = timeEat;
            return true;
        }
        return false;
    }

    @Override
    public boolean canEat(Entity food) {
        return food instanceof Grass;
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
    protected void reproduce(Environment env) {
        trySpawnTerrestrialOffspring(env, 10.0, 10, 50.0, Rabbit::new);
    }
}
