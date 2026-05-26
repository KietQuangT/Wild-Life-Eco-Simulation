package Environment;

import Entity.Animal.Animal;
import Entity.Animal.Carnivore.Wolf;
import Entity.Animal.Herbivore.Rabbit;
import Vector2D.Vector2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Map extends Environment {

    private final BufferedImage mapImage;
    private final List<Vector2D> lakePixels = new ArrayList<>();
    private final double percentForest;
    private final double percentLake;
    private final Color forest = new Color(45, 106, 79);
    private final Color meadow = new Color(116, 195, 101);
    private final Color lake = new Color(72, 202, 228);

    public Map(int width, int height, double percentForest, double percentLake) {
        super(width, height);
        this.percentForest = percentForest;
        this.percentLake = percentLake;
        this.mapImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        generateOrganicPixelMap();
    }

    private void generateOrganicPixelMap() {
        int totalPixels = width * height;
        int meadowRgb = meadow.getRGB();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mapImage.setRGB(x, y, meadowRgb);
            }
        }

        growBiome(forest, (int) (totalPixels * percentForest));
        growBiome(lake, (int) (totalPixels * percentLake));
    }

    private void growBiome(Color biomeColor, int targetArea) {
        int meadowRgb = meadow.getRGB();
        int targetRgb = biomeColor.getRGB();
        List<Integer> edges = new ArrayList<>();
        int currentArea = 0;

        while (currentArea < targetArea) {
            if (edges.isEmpty()) {
                int startX;
                int startY;
                do {
                    startX = (int) (Math.random() * width);
                    startY = (int) (Math.random() * height);
                } while (mapImage.getRGB(startX, startY) != meadowRgb);

                edges.add(startY * width + startX);
            }

            int randIndex = (int) (Math.random() * edges.size());
            int pixelIndex = edges.get(randIndex);

            int lastElement = edges.remove(edges.size() - 1);
            if (randIndex < edges.size()) {
                edges.set(randIndex, lastElement);
            }

            int px = pixelIndex % width;
            int py = pixelIndex / width;

            if (mapImage.getRGB(px, py) == meadowRgb) {
                mapImage.setRGB(px, py, targetRgb);
                currentArea++;
                if (targetRgb == lake.getRGB()) {
                    lakePixels.add(new Vector2D(px, py));
                }
                if (px > 0) {
                    edges.add(py * width + (px - 1));
                }
                if (px < width - 1) {
                    edges.add(py * width + (px + 1));
                }
                if (py > 0) {
                    edges.add((py - 1) * width + px);
                }
                if (py < height - 1) {
                    edges.add((py + 1) * width + px);
                }
            }
        }
    }

    public BufferedImage getMapImage() {
        return mapImage;
    }

    @Override
    public void applySurvivalRules(Animal animal) {
        int x = (int) animal.getX();
        int y = (int) animal.getY();

        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        int currentRgb = mapImage.getRGB(x, y);

        if (currentRgb != animal.getLastBiomeColor()) {
            int oldRgb = animal.getLastBiomeColor();

            if (oldRgb == forest.getRGB()) {
                if (animal instanceof Rabbit || animal instanceof Wolf) {
                    animal.setSpeed(animal.getSpeed() / animal.getBuffForest());
                }
            } else if (oldRgb == lake.getRGB()) {
                animal.setSpeed(animal.getSpeed() / animal.getBuffLake());
            }

            if (currentRgb == forest.getRGB()) {
                if (animal instanceof Rabbit || animal instanceof Wolf) {
                    animal.setSpeed(animal.getSpeed() * animal.getBuffForest());
                }
            } else if (currentRgb == lake.getRGB()) {
                animal.setSpeed(animal.getSpeed() * animal.getBuffLake());
            }

            animal.setLastBiomeColor(currentRgb);
        }
    }

    @Override
    public boolean onLand(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return mapImage.getRGB(x, y) != lake.getRGB();
    }

    public double getPercentLake() {
        return percentLake;
    }

    public int getRGB(int x, int y) {
        return mapImage.getRGB(x, y);
    }

    public Color getForestColor() {
        return forest;
    }

    public Color getMeadowColor() {
        return meadow;
    }

    public Color getLakeColor() {
        return lake;
    }

    /**
     * Gom lực đẩy từ các ô nước trong radar: mỗi pixel hồ đóng góp vector hướng ra khỏi nước (giống tránh cây).
     */
    @Override
    public Vector2D getWaterAvoidanceVector(double worldX, double worldY, double radarRadius) {
        Vector2D avoidance = new Vector2D(0, 0);
        int lakeRgb = lake.getRGB();
        int r = (int) Math.ceil(radarRadius);
        int minX = Math.max(0, (int) worldX - r);
        int maxX = Math.min(width - 1, (int) worldX + r);
        int minY = Math.max(0, (int) worldY - r);
        int maxY = Math.min(height - 1, (int) worldY + r);
        int step = Math.max(2, (int) (radarRadius / 8));
        Vector2D myPos = new Vector2D(worldX, worldY);
        double minDist = 0.5;
        double radiusSq = radarRadius * radarRadius;

        for (int py = minY; py <= maxY; py += step) {
            for (int px = minX; px <= maxX; px += step) {
                if (mapImage.getRGB(px, py) != lakeRgb) {
                    continue;
                }
                double dx = worldX - px;
                double dy = worldY - py;
                if (dx * dx + dy * dy > radiusSq) {
                    continue;
                }
                Vector2D lakeCell = new Vector2D(px + 0.5, py + 0.5);
                Vector2D pushDir = myPos.subtract(lakeCell);
                double distance = pushDir.length();
                if (distance < minDist) {
                    continue;
                }
                double pushForce = radarRadius / distance;
                avoidance = avoidance.add(pushDir.normalize().multiply(pushForce));
            }
        }
        return avoidance;
    }
    /**
     * Lấy 1 pixel nước ngẫu nhiên từ danh sách đã lưu.
     * Chắc chắn trúng 100% và cực kỳ nhẹ (O(1)).
     */
    public Vector2D getRandomWaterPixel() {
        if (lakePixels.isEmpty()) {
            return null; // Trả về null nếu map khô cằn hoàn toàn không có nước
        }
        
        int randomIndex = (int) (Math.random() * lakePixels.size());
        return lakePixels.get(randomIndex);
    }
}
