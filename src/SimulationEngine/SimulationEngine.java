package SimulationEngine;

import Environment.*;
import java.util.function.BiFunction;
import java.util.List;
import UIandRender.*;
import Entity.*;
import Entity.Animal.Rabbit;
import Entity.Animal.Wolf;
import Entity.Plant.Grass;
import Entity.Plant.Tree;

public class SimulationEngine {
    private Environment env;
    private IRenderer renderer;
    private boolean isRunning = true;
    private boolean isPaused = false;
    private int grassRespawnTimerMs = 0;
    private final int targetGrassCount;
    private int nextGrassRespawnDelayMs = 5000 + (int) (Math.random() * 3000);

    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }

    // Constructor nhận kích thước bản đồ linh hoạt
    public SimulationEngine(IRenderer currentRenderer, int mapWidth, int mapHeight, 
                            double forestRatio, double lakeRatio, int numRabbits,
                            int numWolves, int numTrees, int numGrass) {
        
        // Tạo môi trường với kích thước hệ thống truyền từ Main vào
        env = new Map(mapWidth, mapHeight, forestRatio / 100.0, lakeRatio / 100.0);
        
        this.renderer = currentRenderer;
        this.targetGrassCount = numGrass;

        // Sinh sản các thực thể ban đầu
        spawnRandom(numRabbits, (x, y) -> new Rabbit(x, y, env), true);
        spawnRandom(numWolves, (x, y) -> new Wolf(x, y, env), true);
        spawnRandom(numTrees, (x, y) -> new Tree(x, y, env), true);
        spawnRandom(targetGrassCount, (x, y) -> new Grass(x, y, env), true);
    }

    public void gameLoop() {
        while (isRunning) {
            if (!isPaused) {
                env.getClock().update();
                List<Entity> list = env.getEntities();
                
                // Cập nhật logic từng thực thể
                for (int i = list.size() - 1; i >= 0; i--) {
                    list.get(i).update(env);
                }

                // Dọn dẹp xác sinh vật đã chết
                list.removeIf(e -> !e.isAlive());

                // Logic hồi phục tài nguyên (Cỏ)
                int currentGrassCount = 0;
                for (Entity e : list) {
                    if (e instanceof Grass) currentGrassCount++;
                }

                if (currentGrassCount < targetGrassCount) {
                    grassRespawnTimerMs += 30;
                    if (grassRespawnTimerMs >= nextGrassRespawnDelayMs) {
                        spawnRandom(1, (x, y) -> new Grass(x, y, env), true);
                        grassRespawnTimerMs = 0;
                        nextGrassRespawnDelayMs = 5000 + (int) (Math.random() * 3000);
                    }
                }
            }
            
            // Luôn vẽ lại giao diện
            renderer.drawMap(env);
            renderer.drawEntities(env.getEntities());
            renderer.updateFrame();

            try {
                Thread.sleep(30); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean isValidSpawnSpot(double x, double y, int newSize) {
        for (Entity e : env.getEntities()) {
            double dx = x - e.getX();
            double dy = y - e.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            double safeDistance = (newSize / 2.0) + (e.getSize() / 2.0) + 2;
            if (distance < safeDistance) return false;
        }
        return true;
    }

    private void spawnRandom(int count, BiFunction<Double, Double, Entity> entityFactory, boolean targetOnLand) {
        Entity dummy = entityFactory.apply(0.0, 0.0);
        int size = dummy.getSize(); 
        int radius = size / 2;

        for (int i = 0; i < count; i++) {
            boolean validSpot = false;
            int attempts = 0;
            while (!validSpot && attempts < 100) {
                double randX = radius + Math.random() * (env.getWidth() - size);
                double randY = radius + Math.random() * (env.getHeight() - size);

                if (env.onLand((int) randX, (int) randY) == targetOnLand) {
                    if (isValidSpawnSpot(randX, randY, size)) {
                        env.spawnEntity(entityFactory.apply(randX, randY));
                        validSpot = true;
                    }
                }
                attempts++;
            }
        }
    }

    public void stopEngine() {
        this.isRunning = false;
    }
}