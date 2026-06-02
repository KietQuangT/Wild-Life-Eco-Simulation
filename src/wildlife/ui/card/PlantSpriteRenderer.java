package wildlife.ui.card;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import wildlife.entity.Entity;
import wildlife.entity.obstacle.Stone;
import wildlife.entity.plant.Alga;
import wildlife.entity.plant.Grass;
import wildlife.entity.plant.MatureTree;
import wildlife.entity.plant.Plant;
import wildlife.entity.plant.SeedlingTree;
import wildlife.entity.plant.Tree;
import wildlife.entity.plant.YoungTree;
import wildlife.environment.Environment;

public class PlantSpriteRenderer extends AbstractSpriteSheetRenderer implements EntityVisualRenderer {
    private static final SpriteSpec SEEDLING_TREE_SPEC = SpriteSpec.manual("treespritesheet.png",
            rect(289, 251, 306, 184));

    private static final SpriteSpec YOUNG_TREE_SPEC = SpriteSpec.manual("treespritesheet.png",
            rect(606, 187, 307, 250));

    @Override
    public boolean supports(Entity entity) {
        return entity instanceof Plant;
    }

    @Override
    public int getLayer() {
        return 10;
    }

    @Override
    public int getLayer(Entity entity, Environment env) {
        Plant plant = (Plant) entity;
        if (plant instanceof MatureTree) {
            return 30;
        }
        return 10;
    }

    @Override
    public int getVisualRadius(Entity entity) {
        return getVisualRadius((Plant) entity);
    }

    @Override
    public void draw(Graphics2D g2, Entity entity, Environment env) {
        draw(g2, (Plant) entity, env);
    }

    public void draw(Graphics2D g2, Plant plant, Environment env) {
        List<SpriteFrame> frames = loadFrames(getSpriteSpec(plant, env));

        if (frames.isEmpty()) {
            drawFallback(g2, plant);
            return;
        }

        SpriteFrame frame = frames.get(getFrameIndex(plant, frames.size()));
        int drawLongSide = getVisualLongSide(plant);
        if (isBottomAnchored(plant)) {
            drawFrameBottomCentered(g2, plant.getX(), getPlantGroundY(plant), drawLongSide, frame);
        } else {
            drawFrameCentered(g2, plant.getX(), plant.getY(), drawLongSide, frame);
        }
    }

    public int getVisualRadius(Plant plant) {
        return (int) Math.ceil(getVisualLongSide(plant) / 2.0);
    }

    private int getVisualLongSide(Plant plant) {
        if (plant instanceof MatureTree) return 88;
        if (plant instanceof YoungTree) return 48;
        if (plant instanceof SeedlingTree) return 28;
        if (plant instanceof Stone) return Math.max(34, plant.getSize());
        if (plant instanceof Alga) return 20;
        if (plant instanceof Grass) return 15;
        if (plant instanceof Tree) return 72;
        return Math.max(plant.getSize(), 14);
    }

    @Override
    public double getSortY(Entity entity, Environment env) {
        Plant plant = (Plant) entity;
        if (isBottomAnchored(plant)) {
            return getPlantGroundY(plant);
        }
        return plant.getY();
    }

    private SpriteSpec getSpriteSpec(Plant plant, Environment env) {
        if (plant instanceof MatureTree) {
            boolean breedingSeason = env != null
                    && env.getClock() != null
                    && env.getClock().isBreedingSeason();
            return SpriteSpec.auto(breedingSeason ? "treerainseason.png" : "treedryseason.png");
        }
        if (plant instanceof SeedlingTree) {
            return SEEDLING_TREE_SPEC;
        }
        if (plant instanceof YoungTree) {
            return YOUNG_TREE_SPEC;
        }
        if (plant instanceof Stone) {
            return SpriteSpec.auto("rock.png");
        }
        if (plant instanceof Alga) {
            return SpriteSpec.manual("alga.png",
                    rect(720, 40, 360, 310),
                    rect(1110, 350, 460, 360),
                    rect(700, 710, 390, 350));
        }
        if (plant instanceof Grass) {
            return SpriteSpec.auto("grass.png");
        }
        if (plant instanceof Tree) {
            return SpriteSpec.auto("treerainseason.png");
        }
        return null;
    }

    private int getFrameIndex(Plant plant, int frameCount) {
        if (plant instanceof MatureTree) {
            Tree tree = (Tree) plant;
            int appleCount = tree.getAppleCount();
            if (frameCount >= 4) {
                int clamped = Math.max(0, Math.min(3, appleCount));
                return Math.min(3 - clamped, frameCount - 1);
            }
            int clamped = Math.max(0, Math.min(2, appleCount));
            return Math.min(2 - clamped, frameCount - 1);
        }

        if (plant instanceof SeedlingTree) {
            return 0;
        }

        if (plant instanceof YoungTree) {
            return 0;
        }

        int hash = 17;
        hash = 31 * hash + plant.getClass().getName().hashCode();
        hash = 31 * hash + (int) Math.round(plant.getX() * 10);
        hash = 31 * hash + (int) Math.round(plant.getY() * 10);
        return Math.floorMod(hash, frameCount);
    }

    private boolean isBottomAnchored(Plant plant) {
        return plant instanceof Tree;
    }

    private double getPlantGroundY(Plant plant) {
        if (plant instanceof MatureTree) {
            return plant.getY() + 20;
        }
        if (plant instanceof YoungTree) {
            return plant.getY() + 10;
        }
        if (plant instanceof SeedlingTree) {
            return plant.getY() + 6;
        }
        return plant.getY() + Math.max(6, plant.getSize() * 0.45);
    }

    private void drawFallback(Graphics2D g2, Plant plant) {
        int ex = (int) Math.round(plant.getX());
        int ey = (int) Math.round(plant.getY());
        int r = getVisualLongSide(plant) / 2;

        Color oldColor = g2.getColor();
        g2.setColor(plant.getColor());
        g2.fillOval(ex - r, ey - r, r * 2, r * 2);
        g2.setColor(oldColor);
    }
}
