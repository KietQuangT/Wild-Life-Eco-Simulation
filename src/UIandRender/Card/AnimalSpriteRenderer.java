package UIandRender.Card;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import Entity.Entity;
import Entity.Animal.Animal;
import Entity.Animal.Carnivore.Carnivore;
import Environment.Environment;

public class AnimalSpriteRenderer extends AbstractSpriteSheetRenderer implements EntityVisualRenderer {
    private static final int FRAME_DURATION_MS = 120;
    private static final int MOVEMENT_HOLD_MS = 120;
    private static final double MOVEMENT_EPSILON = 0.15;
    private static final VisualScale DEFAULT_VISUAL_SCALE = new VisualScale(1.7, 24, 72);

    private static final Map<String, EnumMap<AnimalAnimationState, SpriteSpec>> SPRITE_REGISTRY =
            createSpriteRegistry();
    private static final Map<String, VisualScale> VISUAL_SCALES = createVisualScales();

    private final Map<Animal, AnimationTracker> trackers = new WeakHashMap<>();

    @Override
    public boolean supports(Entity entity) {
        return entity instanceof Animal;
    }

    @Override
    public int getLayer() {
        return 30;
    }

    @Override
    public int getVisualRadius(Entity entity) {
        return getVisualRadius((Animal) entity);
    }

    @Override
    public double getSortY(Entity entity, Environment env) {
        Animal animal = (Animal) entity;
        return animal.getY() + getFootOffset(animal);
    }

    @Override
    public void draw(Graphics2D g2, Entity entity, Environment env) {
        draw(g2, (Animal) entity);
    }

    public void draw(Graphics2D g2, Animal animal) {
        AnimationTracker tracker = trackers.computeIfAbsent(animal, a -> new AnimationTracker(a.getX(), a.getY()));
        AnimalAnimationState state = determineState(animal, tracker);
        List<SpriteFrame> frames = loadFrames(getSpriteSpec(animal, state));

        if (frames.isEmpty()) {
            drawFallback(g2, animal);
            return;
        }

        drawSpriteFrame(g2, animal, frames, tracker, state);
    }

    public int getVisualLongSide(Animal animal) {
        VisualScale scale = VISUAL_SCALES.getOrDefault(getAnimalKey(animal), DEFAULT_VISUAL_SCALE);
        int scaledSize = (int) Math.round(animal.getSize() * scale.factor);
        return Math.max(scale.minSize, Math.min(scale.maxSize, scaledSize));
    }

    public int getVisualRadius(Animal animal) {
        return (int) Math.ceil(getVisualLongSide(animal) / 2.0);
    }

    private double getFootOffset(Animal animal) {
        return getVisualLongSide(animal) * 0.42;
    }

    private static Map<String, EnumMap<AnimalAnimationState, SpriteSpec>> createSpriteRegistry() {
        Map<String, EnumMap<AnimalAnimationState, SpriteSpec>> registry = new HashMap<>();

        EnumMap<AnimalAnimationState, SpriteSpec> rabbit = new EnumMap<>(AnimalAnimationState.class);
        rabbit.put(AnimalAnimationState.IDLE, SpriteSpec.auto("rabbitwalk.png", true));
        rabbit.put(AnimalAnimationState.WALK, SpriteSpec.auto("rabbitwalk.png", false));
        rabbit.put(AnimalAnimationState.EAT, SpriteSpec.manual("rabbiteat.png",
                rect(55, 340, 420, 290),
                rect(480, 340, 430, 290),
                rect(930, 340, 410, 290),
                rect(1340, 340, 430, 290)));
        rabbit.put(AnimalAnimationState.DRINK, SpriteSpec.auto("rabbitwalk.png", true));
        registry.put("rabbit", rabbit);

        EnumMap<AnimalAnimationState, SpriteSpec> wolf = new EnumMap<>(AnimalAnimationState.class);
        wolf.put(AnimalAnimationState.IDLE, SpriteSpec.auto("wolfrun.png", true));
        wolf.put(AnimalAnimationState.WALK, SpriteSpec.auto("wolfrun.png", false));
        wolf.put(AnimalAnimationState.EAT, SpriteSpec.auto("wolfeat.png", false));
        wolf.put(AnimalAnimationState.DRINK, SpriteSpec.auto("wolfdrink.png", false));
        registry.put("wolf", wolf);

        EnumMap<AnimalAnimationState, SpriteSpec> elephant = new EnumMap<>(AnimalAnimationState.class);
        elephant.put(AnimalAnimationState.IDLE, SpriteSpec.auto("elephantwalk.png", true));
        elephant.put(AnimalAnimationState.WALK, SpriteSpec.auto("elephantwalk.png", false));
        elephant.put(AnimalAnimationState.EAT, SpriteSpec.manual("elephanteat.png",
                rect(80, 350, 440, 280),
                rect(520, 350, 420, 280),
                rect(950, 350, 430, 290),
                rect(1390, 350, 480, 290)));
        elephant.put(AnimalAnimationState.DRINK, SpriteSpec.auto("elephantdrink.png", false));
        registry.put("elephant", elephant);

        EnumMap<AnimalAnimationState, SpriteSpec> fish = new EnumMap<>(AnimalAnimationState.class);
        fish.put(AnimalAnimationState.IDLE, SpriteSpec.auto("fish.png", true));
        fish.put(AnimalAnimationState.WALK, SpriteSpec.auto("fish.png", false));
        registry.put("fish", fish);

        return registry;
    }

    private static Map<String, VisualScale> createVisualScales() {
        Map<String, VisualScale> scales = new HashMap<>();
        scales.put("rabbit", new VisualScale(2.6, 34, 42));
        scales.put("wolf", new VisualScale(2.15, 44, 54));
        scales.put("elephant", new VisualScale(1.8, 76, 92));
        scales.put("fish", new VisualScale(2.1, 22, 30));
        return scales;
    }

    private AnimalAnimationState determineState(Animal animal, AnimationTracker tracker) {
        long now = System.currentTimeMillis();
        double dx = animal.getX() - tracker.lastX;
        double dy = animal.getY() - tracker.lastY;

        if (Math.hypot(dx, dy) > MOVEMENT_EPSILON) {
            tracker.lastMovedAtMs = now;
        }

        tracker.lastX = animal.getX();
        tracker.lastY = animal.getY();

        if (animal.isEatingInProgress()) {
            return AnimalAnimationState.EAT;
        }
        if (animal.isDrinking()) {
            return AnimalAnimationState.DRINK;
        }
        if (now - tracker.lastMovedAtMs <= MOVEMENT_HOLD_MS) {
            return AnimalAnimationState.WALK;
        }
        return AnimalAnimationState.IDLE;
    }

    private SpriteSpec getSpriteSpec(Animal animal, AnimalAnimationState state) {
        EnumMap<AnimalAnimationState, SpriteSpec> animalSprites =
                SPRITE_REGISTRY.get(getAnimalKey(animal));
        if (animalSprites == null) {
            return null;
        }
        return animalSprites.getOrDefault(state, animalSprites.get(AnimalAnimationState.IDLE));
    }

    private String getAnimalKey(Animal animal) {
        return animal.getClass().getSimpleName().toLowerCase();
    }

    private void drawSpriteFrame(Graphics2D g2, Animal animal, List<SpriteFrame> frames,
                                 AnimationTracker tracker, AnimalAnimationState state) {
        long now = System.currentTimeMillis();
        if (state != tracker.state) {
            tracker.state = state;
            tracker.frameIndex = 0;
            tracker.lastFrameAtMs = now;
        } else if (now - tracker.lastFrameAtMs >= FRAME_DURATION_MS) {
            tracker.frameIndex++;
            tracker.lastFrameAtMs = now;
        }

        SpriteFrame frame = frames.get(tracker.frameIndex % frames.size());
        drawFrameCentered(g2, animal.getX(), animal.getY(), getVisualLongSide(animal), frame);
    }

    private void drawFallback(Graphics2D g2, Animal animal) {
        int ex = (int) Math.round(animal.getX());
        int ey = (int) Math.round(animal.getY());
        int r = getVisualLongSide(animal) / 2;

        Color oldColor = g2.getColor();
        g2.setColor(animal.getColor());
        if (animal instanceof Carnivore) {
            g2.fillRect(ex - r, ey - r, r * 2, r * 2);
        } else {
            g2.fillOval(ex - r, ey - r, r * 2, r * 2);
        }
        g2.setColor(oldColor);
    }

    private static class VisualScale {
        private final double factor;
        private final int minSize;
        private final int maxSize;

        private VisualScale(double factor, int minSize, int maxSize) {
            this.factor = factor;
            this.minSize = minSize;
            this.maxSize = maxSize;
        }
    }

    private static class AnimationTracker {
        private double lastX;
        private double lastY;
        private long lastMovedAtMs = Long.MIN_VALUE;
        private long lastFrameAtMs = 0;
        private int frameIndex = 0;
        private AnimalAnimationState state = AnimalAnimationState.IDLE;

        private AnimationTracker(double initialX, double initialY) {
            this.lastX = initialX;
            this.lastY = initialY;
        }
    }
}
