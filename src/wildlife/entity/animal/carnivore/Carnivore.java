package wildlife.entity.animal.carnivore;

import wildlife.entity.animal.TerrestrialAnimal;
import wildlife.environment.Environment;

/**
 * Marker for land predators. Hunting AI is implemented in {@link Wolf}.
 */
public abstract class Carnivore extends TerrestrialAnimal {

    public Carnivore(double x, double y, Environment env) {
        super(x, y, env);
    }
}
