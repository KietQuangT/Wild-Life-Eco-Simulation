package wildlife.entity.animal.herbivore;

import wildlife.entity.animal.TerrestrialAnimal;
import wildlife.environment.Environment;

/**
 * Marker / extension point for plant-eating land animals.
 * Species-specific AI lives in {@link Rabbit} and {@link Elephant}.
 */
public abstract class Herbivore extends TerrestrialAnimal {

    public Herbivore(double x, double y, Environment env) {
        super(x, y, env);
    }
}
