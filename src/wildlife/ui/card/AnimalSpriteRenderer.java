package wildlife.ui.card;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.entity.animal.carnivore.Carnivore;
import wildlife.environment.Environment;
import wildlife.strategy.ScaredStrategy;

public class AnimalSpriteRenderer extends AbstractSpriteSheetRenderer implements EntityVisualRenderer {
    private static final int FRAME_DURATION_MS = 90;
    private static final int MOVEMENT_HOLD_MS = 180;
    private static final double MOVEMENT_EPSILON = 0.15;
    private static final double FACING_EPSILON = 0.05;
    private static final double DIRECTION_SWITCH_EPSILON = 0.08;
    private static final VisualScale DEFAULT_VISUAL_SCALE = new VisualScale(1.7, 24, 72);
    private static final SpriteSpec RABBIT_UP_MOVE_SPEC = SpriteSpec.manual("rabbitwalk.png",
            rect(190, 90, 250, 260),
            rect(510, 90, 250, 260),
            rect(830, 90, 250, 260),
            rect(1150, 90, 250, 260),
            rect(1470, 90, 250, 260));
    private static final SpriteSpec WOLF_UP_MOVE_SPEC = SpriteSpec.manual("wolfrun.png",
            rect(535, 120, 110, 150),
            rect(725, 120, 110, 150),
            rect(920, 120, 110, 150),
            rect(1110, 120, 110, 150),
            rect(1300, 120, 110, 150));
    private static final SpriteSpec ELEPHANT_UP_MOVE_SPEC = SpriteSpec.manual("elephantwalk.png",
            rect(280, 35, 250, 220),
            rect(540, 35, 250, 220),
            rect(800, 35, 250, 220),
            rect(1060, 35, 250, 220),
            rect(1320, 35, 250, 220));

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
        List<SpriteFrame> frames = loadFrames(getSpriteSpec(animal, state, tracker));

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
        rabbit.put(AnimalAnimationState.IDLE, SpriteSpec.manual("rabbitwalk.png",
                rect(200, 420, 230, 240)));
        rabbit.put(AnimalAnimationState.WALK, SpriteSpec.manual("rabbitwalk.png",
                rect(180, 415, 250, 255),
                rect(500, 415, 250, 255),
                rect(820, 415, 250, 255),
                rect(1135, 415, 250, 255),
                rect(1455, 415, 250, 255)));
        rabbit.put(AnimalAnimationState.RUN, SpriteSpec.auto("rabbitrun.png", false));
        rabbit.put(AnimalAnimationState.EAT, SpriteSpec.manual("rabbiteat.png",
                rect(55, 340, 420, 290),
                rect(480, 340, 430, 290),
                rect(930, 340, 410, 290),
                rect(1340, 340, 430, 290)));
        rabbit.put(AnimalAnimationState.DRINK, SpriteSpec.auto("rabbitdrink.png", false));
        registry.put("rabbit", rabbit);

        EnumMap<AnimalAnimationState, SpriteSpec> wolf = new EnumMap<>(AnimalAnimationState.class);
        wolf.put(AnimalAnimationState.IDLE, SpriteSpec.manual("wolfrun.png",
                rect(480, 500, 200, 140)));
        wolf.put(AnimalAnimationState.WALK, SpriteSpec.manual("wolfrun.png",
                rect(480, 500, 188, 140),
                rect(670, 500, 193, 140),
                rect(865, 500, 188, 140),
                rect(1055, 500, 195, 140),
                rect(1245, 500, 195, 140)));
        wolf.put(AnimalAnimationState.RUN, SpriteSpec.manual("wolfrun.png",
                rect(480, 500, 188, 140),
                rect(670, 500, 193, 140),
                rect(865, 500, 188, 140),
                rect(1055, 500, 195, 140),
                rect(1245, 500, 195, 140)));
        wolf.put(AnimalAnimationState.EAT, SpriteSpec.auto("wolfeat.png", false));
        wolf.put(AnimalAnimationState.DRINK, SpriteSpec.fixed("wolfdrink.png",
                rect(70, 400, 390, 330),
                rect(500, 400, 390, 330),
                rect(950, 400, 390, 330),
                rect(1390, 400, 390, 330)));
        registry.put("wolf", wolf);

        EnumMap<AnimalAnimationState, SpriteSpec> elephant = new EnumMap<>(AnimalAnimationState.class);
        elephant.put(AnimalAnimationState.IDLE, SpriteSpec.manual("elephantwalk.png",
                rect(290, 315, 230, 210)));
        elephant.put(AnimalAnimationState.WALK, SpriteSpec.manual("elephantwalk.png",
                rect(290, 315, 230, 210),
                rect(545, 315, 235, 210),
                rect(795, 315, 240, 210),
                rect(1050, 315, 240, 210),
                rect(1305, 315, 240, 210)));
        elephant.put(AnimalAnimationState.RUN, SpriteSpec.manual("elephantwalk.png",
                rect(290, 315, 230, 210),
                rect(545, 315, 235, 210),
                rect(795, 315, 240, 210),
                rect(1050, 315, 240, 210),
                rect(1305, 315, 240, 210)));
        elephant.put(AnimalAnimationState.EAT, SpriteSpec.manual("elephanteat.png",
                rect(80, 350, 440, 280),
                rect(520, 350, 420, 280),
                rect(950, 350, 430, 290),
                rect(1390, 350, 480, 290)));
        elephant.put(AnimalAnimationState.DRINK, SpriteSpec.fixed("elephantdrink.png",
                rect(20, 390, 450, 340),
                rect(450, 390, 500, 340),
                rect(900, 390, 480, 340),
                rect(1360, 390, 500, 340)));
        registry.put("elephant", elephant);

        EnumMap<AnimalAnimationState, SpriteSpec> fish = new EnumMap<>(AnimalAnimationState.class);
        fish.put(AnimalAnimationState.IDLE, SpriteSpec.auto("fish.png", true));
        fish.put(AnimalAnimationState.WALK, SpriteSpec.auto("fish.png", false));
        fish.put(AnimalAnimationState.RUN, SpriteSpec.auto("fish.png", false));
        registry.put("fish", fish);

        return registry;
    }

    private static Map<String, VisualScale> createVisualScales() {
        Map<String, VisualScale> scales = new HashMap<>();
        scales.put("rabbit", new VisualScale(2.05, 26, 34));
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
            if (Math.abs(dy) > Math.abs(dx) + DIRECTION_SWITCH_EPSILON && dy < -FACING_EPSILON) {
                tracker.moveDirection = MoveDirection.UP;
            } else if (Math.abs(dy) > Math.abs(dx) + DIRECTION_SWITCH_EPSILON && dy > FACING_EPSILON) {
                tracker.moveDirection = MoveDirection.DOWN;
            } else {
                tracker.moveDirection = MoveDirection.HORIZONTAL;
            }
        }
        if (Math.abs(dx) > FACING_EPSILON) {
            tracker.facingRight = dx > 0;
        }

        tracker.lastX = animal.getX();
        tracker.lastY = animal.getY();

        if (animal.isEatingInProgress()) {
            return AnimalAnimationState.EAT;
        }
        if (animal.isDrinking()) {
            return AnimalAnimationState.DRINK;
        }
        if (animal.getCurrentStrategy() instanceof ScaredStrategy
                && now - tracker.lastMovedAtMs <= MOVEMENT_HOLD_MS) {
            return AnimalAnimationState.RUN;
        }
        if (now - tracker.lastMovedAtMs <= MOVEMENT_HOLD_MS) {
            return AnimalAnimationState.WALK;
        }
        return AnimalAnimationState.IDLE;
    }

    private SpriteSpec getSpriteSpec(Animal animal, AnimalAnimationState state, AnimationTracker tracker) {
        SpriteSpec directionalSpec = getDirectionalMoveSpec(animal, state, tracker.moveDirection);
        if (directionalSpec != null) {
            return directionalSpec;
        }

        EnumMap<AnimalAnimationState, SpriteSpec> animalSprites =
                SPRITE_REGISTRY.get(getAnimalKey(animal));
        if (animalSprites == null) {
            return null;
        }
        return animalSprites.getOrDefault(state, animalSprites.get(AnimalAnimationState.IDLE));
    }

    private SpriteSpec getDirectionalMoveSpec(Animal animal, AnimalAnimationState state, MoveDirection direction) {
        if (direction == MoveDirection.HORIZONTAL) {
            return null;
        }
        if (state != AnimalAnimationState.WALK && state != AnimalAnimationState.RUN) {
            return null;
        }

        String animalKey = getAnimalKey(animal);
        if ("wolf".equals(animalKey) && direction == MoveDirection.UP) {
            return WOLF_UP_MOVE_SPEC;
        }
        if ("rabbit".equals(animalKey) && direction == MoveDirection.UP) {
            return RABBIT_UP_MOVE_SPEC;
        }
        if ("elephant".equals(animalKey) && direction == MoveDirection.UP) {
            return ELEPHANT_UP_MOVE_SPEC;
        }
        return null;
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
        drawFrameCentered(g2, animal.getX(), animal.getY(), getVisualLongSide(animal), frame,
                !tracker.facingRight && tracker.moveDirection != MoveDirection.UP);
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
        private boolean facingRight = true;
        private MoveDirection moveDirection = MoveDirection.HORIZONTAL;

        private AnimationTracker(double initialX, double initialY) {
            this.lastX = initialX;
            this.lastY = initialY;
        }
    }

    private enum MoveDirection {
        HORIZONTAL,
        UP,
        DOWN
    }
}
