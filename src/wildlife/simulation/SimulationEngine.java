package wildlife.simulation;

import java.util.List;
import java.util.function.BiFunction;

import wildlife.entity.Entity;
import wildlife.entity.animal.carnivore.Wolf;
import wildlife.entity.animal.herbivore.Elephant;
import wildlife.entity.animal.Fish;
import wildlife.entity.animal.herbivore.Rabbit;
import wildlife.entity.obstacle.Stone;
import wildlife.entity.plant.Alga;
import wildlife.entity.plant.Grass;
import wildlife.entity.plant.MatureTree;
import wildlife.entity.plant.SeedlingTree;
import wildlife.environment.Environment;
import wildlife.environment.Map;
import wildlife.ui.card.IRenderer;
import wildlife.ui.dashboard.DashboardPanel; // Để engine nhận diện kiểu dữ liệu của dashboard
import wildlife.config.SimulationBalance;
import wildlife.ui.sound.SoundManager;


public class SimulationEngine {
	private int timer = 0;
    private Environment env;
    private IRenderer renderer;
    private boolean isRunning = true;
    private boolean isPaused = false;
    private int speedMultiplier = 1;
    private int lastSnapshotMinute = -1;
    private int grassRespawnTimerMs = 0;
    private final int targetGrassCount;

    // Khởi tạo delay lần đầu tiên random từ 5s - 8s (5000ms - 8000ms)
    private int nextGrassRespawnDelayMs = SimulationBalance.GRASS_INITIAL_DELAY_MIN_MS
            + (int) (Math.random() * (SimulationBalance.GRASS_INITIAL_DELAY_MAX_MS - SimulationBalance.GRASS_INITIAL_DELAY_MIN_MS));
    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }

    public int getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(int speed) {
        this.speedMultiplier = Math.max(1, Math.min(4, speed));
    }
    public void setRenderer(IRenderer newRenderer) {
        this.renderer = newRenderer;
    }
    private DashboardPanel dashboard;

    public void setDashboard(DashboardPanel dashboard) {
        this.dashboard = dashboard;
    }

    public SimulationEngine(IRenderer currentRenderer,int Weight,int Height, double forestRatio, double lakeRatio, int numRabbits,
            int numWolves, int numTrees, int numGrass, int numFish, int numAlga, int numElephants,int numStones) {
        EcologyStats.startNewSession();
        env = new Map(Weight, Height, forestRatio / 100, lakeRatio / 100);
        this.renderer = currentRenderer;
        this.targetGrassCount = numGrass;

        // Sinh sản ngẫu nhiên với thuật toán an toàn
        spawnRandom(numRabbits, (x, y) -> new Rabbit(x, y, env), true);
        spawnRandom(numWolves, (x, y) -> new Wolf(x, y, env), true);
        int seedlings = Math.min(SimulationBalance.SEEDLING_TREES_AT_START, numTrees);
        spawnRandom(seedlings, (x, y) -> new SeedlingTree(x, y, env), true);
        spawnRandom(Math.max(0, numTrees - seedlings), (x, y) -> new MatureTree(x, y, env), true);
        spawnRandom(targetGrassCount, (x, y) -> new Grass(x, y, env), true);
        spawnRandom(numFish, (x, y) -> new Fish(x, y, env), false);
        spawnRandom(numAlga, (x, y) -> new Alga(x, y, env), false);
        spawnRandom(numElephants, (x, y) -> new Elephant(x, y, env), true);
        spawnRandom(numStones, (x, y) -> new Stone(x, y, env), true);

        EcologyStats stats = EcologyStats.get();
        if (stats != null) {
            stats.recordPopulationSnapshot(env);
            lastSnapshotMinute = env.getClock().getElapsedGameMinutes();
        }
    }

    public void gameLoop() {
        while (isRunning) {

            if (!isPaused) {
                env.getClock().update(speedMultiplier);
                for (int step = 0; step < speedMultiplier; step++) {
                    runSimulationTick();
                }
            }

            // 2. LUÔN LUÔN VẼ
            renderer.drawMap(env);
            renderer.drawEntities(env.getEntities());
            renderer.updateFrame();
            
            // --- ĐẶT VÀO ĐÂY: Bảng sẽ luôn cập nhật dù game có đang Pause hay không ---
            if (dashboard != null && dashboard.isVisible()) {
                dashboard.repaint();
            }

            // 3. LUÔN LUÔN SLEEP
            try {
                Thread.sleep(SimulationBalance.LOOP_SLEEP_MS); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void runSimulationTick() {
        List<Entity> list = env.getEntities();

        for (int i = list.size() - 1; i >= 0; i--) {
            list.get(i).update(env);
        }

        list.removeIf(e -> !e.isAlive());
        triggerRandomlynhieu();
        triggerRandomlywolf();
        triggerRandomlyElephant();

        int currentGrassCount = 0;
        for (Entity e : list) {
            if (e instanceof Grass) {
                currentGrassCount++;
            }
        }

        if (currentGrassCount < targetGrassCount) {
            grassRespawnTimerMs += SimulationBalance.LOOP_SLEEP_MS;

            if (grassRespawnTimerMs >= nextGrassRespawnDelayMs) {
                spawnRandom(1, (x, y) -> new Grass(x, y, env), true);
                grassRespawnTimerMs = 0;
                int span = SimulationBalance.GRASS_RESPAWN_MAX_MS - SimulationBalance.GRASS_RESPAWN_MIN_MS;
                nextGrassRespawnDelayMs = SimulationBalance.GRASS_RESPAWN_MIN_MS + (int) (Math.random() * span);
            }
        }

        int minute = env.getClock().getElapsedGameMinutes();
        if (minute != lastSnapshotMinute) {
            lastSnapshotMinute = minute;
            EcologyStats stats = EcologyStats.get();
            if (stats != null) {
                stats.recordPopulationSnapshot(env);
            }
        }
    }

    // =========================================================================
    // HỆ THỐNG SPAWN AN TOÀN CHỐNG KẸT
    // =========================================================================

    // Hàm Mắt Thần: Quét xem tọa độ (x,y) dự tính có bị đè lên con nào đã đẻ trước đó không
    private boolean isValidSpawnSpot(double x, double y, int newSize) {
        for (Entity e : env.getEntities()) {
            double dx = x - e.getX();
            double dy = y - e.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // Khoảng cách an toàn = Bán kính con mới + Bán kính con cũ + 2 pixel nhô ra cho thoáng
            double safeDistance = (newSize / 2.0) + (e.getSize() / 2.0) + 2;
            
            if (distance < safeDistance) {
                return false; // Bị đè lên con khác rồi!
            }
        }
        return true; // Chỗ này trống trải, an toàn!
    }

    // Hàm Spawn chính
    private void spawnRandom(int count, BiFunction<Double, Double, Entity> entityFactory, boolean targetOnLand) {
        
        // Tính toán diện tích khả dụng
        double requiredArea = targetOnLand ? (1 - env.getPercentLake()) * env.getTotalArea() 
                                           : env.getPercentLake() * env.getTotalArea();

        if (requiredArea >= count) {
            
            // --- THỦ THUẬT LẤY SIZE ĐỘNG ---
            // Tạo một con "nháp" ở toạ độ (0,0) tạm thời để đo kích thước
            Entity dummy = entityFactory.apply(0.0, 0.0);
            int size = dummy.getSize(); 
            int radius = size / 2;
            // -------------------------------

            for (int i = 0; i < count; i++) {
                double randX = 0;
                double randY = 0;
                boolean validSpot = false;
                int attempts = 0; // Bộ đếm chống treo máy (Infinite Loop)

                // Cố gắng tìm chỗ trống (tối đa 100 lần thử cho mỗi con)
                while (!validSpot && attempts < 100) {
                    randX = radius + Math.random() * (env.getWidth() - size);
                    randY = radius + Math.random() * (env.getHeight() - size);

                    // Kiểm tra ĐIỀU KIỆN 1: Có đúng loại địa hình (Đất/Nước) không?
                    boolean correctTerrain = (env.onLand((int) randX, (int) randY) == targetOnLand);
                    
                    // Kiểm tra ĐIỀU KIỆN 2: Có bị đè lên con nào không?
                    boolean noOverlap = false;
                    if (correctTerrain) { // Chỉ kiểm tra đè khi địa hình đã đúng để tiết kiệm CPU
                        noOverlap = isValidSpawnSpot(randX, randY, size);
                    }

                    // Nếu thỏa mãn cả 2 điều kiện -> Chốt tọa độ!
                    if (correctTerrain && noOverlap) {
                        validSpot = true;
                    } else {
                        attempts++; // Tìm thất bại, thử lại lần nữa
                    }
                }

                // Có tọa độ chuẩn rồi thì đẻ thật và ném vào môi trường
                if (validSpot) {
                    Entity newEntity = entityFactory.apply(randX, randY);
                    env.spawnEntity(newEntity);
                } else {
                    // Nếu tìm 100 lần vẫn không ra chỗ trống (Map quá chật)
                    System.err.println("Bản đồ quá chật! Không tìm được chỗ trống cho sinh vật thứ " + (i + 1));
                }
            }
        }
    }

    // Hàm gọi khi muốn dọn dẹp Engine
    public void stopEngine() {
        this.isRunning = false;
    }
    


    // =========================================================================
    // SPAWN THỦ CÔNG TẠI VỊ TRÍ CHỈ ĐỊNH (dùng cho nút bấm spawn seedling/stone)
    // =========================================================================

    /**
     * Spawn 1 entity tại toạ độ world (worldX, worldY).
     * Trả về true nếu thành công, false nếu vị trí bị trùng hoặc sai địa hình.
     *
     * @param worldX       toạ độ X trên bản đồ
     * @param worldY       toạ độ Y trên bản đồ
     * @param factory      lambda tạo entity: (x, y) -> Entity
     * @param requireLand  true = phải là đất; false = phải là nước
     */
    public boolean spawnEntityAt(double worldX, double worldY,
                                  BiFunction<Double, Double, Entity> factory,
                                  boolean requireLand) {
        // Tạo entity nháp để lấy kích thước
        Entity dummy = factory.apply(worldX, worldY);
        int size = dummy.getSize();
        int radius = size / 2;

        // Giới hạn trong bản đồ
        if (worldX - radius < 0 || worldX + radius > env.getWidth()
                || worldY - radius < 0 || worldY + radius > env.getHeight()) {
            return false;
        }

        // Kiểm tra địa hình
        boolean onLand = env.onLand((int) worldX, (int) worldY);
        if (onLand != requireLand) {
            return false;
        }

        // Kiểm tra va chạm với các entity đang sống
        if (!isValidSpawnSpot(worldX, worldY, size)) {
            return false;
        }

        // Tất cả hợp lệ → spawn thật
        Entity newEntity = factory.apply(worldX, worldY);
        env.spawnEntity(newEntity);
        return true;
    }

    public Environment getEnvironment() {
        return env;
    }
    private void triggerRandomlynhieu() {
        if (timer > 0) {
            timer--;
        } else {
            SoundManager.playClickSound("nhieu.wav");

            // Tự reset thời gian ngẫu nhiên
            timer = 480 + (int)(Math.random() * 750);
        }
    }
    private void triggerRandomlywolf() {
        if (timer > 0) {
            timer--;
        } else {
            SoundManager.playClickSound("wolf.wav");

            // Tự reset thời gian ngẫu nhiên
            timer = 380 + (int)(Math.random() * 700);
        }
    }
    private void triggerRandomlyElephant() {
        if (timer > 0) {
            timer--;
        } else {
            SoundManager.playClickSound("elephant.wav");

            // Tự reset thời gian ngẫu nhiên
            timer = 470 + (int)(Math.random() * 760);
        }
    }
}