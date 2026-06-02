package wildlife.environment;

import wildlife.entity.animal.Animal;
import wildlife.entity.animal.carnivore.Wolf;
import wildlife.entity.animal.herbivore.Rabbit;
import wildlife.util.Vector2D;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Map extends Environment {

    public static final int TILE_SIZE = 16;
    
    // Các ID đại diện cho địa hình trong mảng 2D
    public static final int MEADOW_ID = 0;
    public static final int FOREST_ID = 1;
    public static final int LAKE_ID = 2;

    private final BufferedImage mapImage;
    private final int cols;
    private final int rows;
    private final int[][] grid; // Ma trận lưu ID của Tile
    private final List<Vector2D> lakeTiles = new ArrayList<>();
    
    private final double percentForest;
    private final double percentLake;
    private final Color forestColor = new Color(45, 106, 79);
    private final Color meadowColor = new Color(116, 195, 101);
    private final Color lakeColor = new Color(72, 202, 228);

    public Map(int widthPixels, int heightPixels, double percentForest, double percentLake) {
        super(widthPixels, heightPixels);
        
        if (percentForest + percentLake > 1.0) {
            throw new IllegalArgumentException("Tổng tỉ lệ Forest và Lake không được vượt quá 100%");
        }

        this.percentForest = percentForest;
        this.percentLake = percentLake;
        
        // Tính toán số lượng cột và hàng dựa trên TILE_SIZE
        this.cols = widthPixels / TILE_SIZE;
        this.rows = heightPixels / TILE_SIZE;
        this.grid = new int[cols][rows];
        
        this.mapImage = new BufferedImage(widthPixels, heightPixels, BufferedImage.TYPE_INT_RGB);
        
        generateOrganicTileMap();
        renderMapImage();
    }

    private void generateOrganicTileMap() {
        int totalTiles = cols * rows;
        
        // 1. Phủ toàn bộ bằng Meadow (ID = 0)
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                grid[c][r] = MEADOW_ID;
            }
        }

        // 2. Mọc ngẫu nhiên (Lúc này viền vẫn đang rất lởm chởm)
        growBiome(FOREST_ID, (int) (totalTiles * percentForest));
        growBiome(LAKE_ID, (int) (totalTiles * percentLake));

        // 3. GỌI HÀM LÀM MỊN Ở ĐÂY (Chạy 3 vòng là viền sẽ bo tròn đẹp)
        smoothMap(3);

        // 4. Lấy lại toạ độ Nước CHUẨN XÁC sau khi đã làm mịn xong
        lakeTiles.clear(); // Xóa danh sách cũ đi
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                if (grid[c][r] == LAKE_ID) {
                    lakeTiles.add(new Vector2D(c, r));
                }
            }
        }
    }
    private void growBiome(int biomeId, int targetArea) {
        if (targetArea <= 0) return;

        List<Integer> edges = new ArrayList<>();
        int currentArea = 0;

        while (currentArea < targetArea) {
            if (edges.isEmpty()) {
                int startCol, startRow;
                do {
                    startCol = (int) (Math.random() * cols);
                    startRow = (int) (Math.random() * rows);
                } while (grid[startCol][startRow] != MEADOW_ID);

                edges.add(startRow * cols + startCol);
            }

            int randIndex = (int) (Math.random() * edges.size());
            int tileIndex = edges.get(randIndex);

            // O(1) Remove optimization
            int lastElement = edges.remove(edges.size() - 1);
            if (randIndex < edges.size()) {
                edges.set(randIndex, lastElement);
            }

            int c = tileIndex % cols;
            int r = tileIndex / cols;

            if (grid[c][r] == MEADOW_ID) {
                grid[c][r] = biomeId;
                currentArea++;
                
                if (biomeId == LAKE_ID) {
                    lakeTiles.add(new Vector2D(c, r));
                }

                // Thêm các ô lân cận vào danh sách phát triển
                if (c > 0) edges.add(r * cols + (c - 1));
                if (c < cols - 1) edges.add(r * cols + (c + 1));
                if (r > 0) edges.add((r - 1) * cols + c);
                if (r < rows - 1) edges.add((r + 1) * cols + c);
            }
        }
    }

    /**
     * Chuyển dữ liệu từ mảng 2D sang hình ảnh.
     * Tương lai chèn ảnh (drawImage) thì bạn sửa ở hàm này.
     */
    private void renderMapImage() {
        Graphics2D g2d = mapImage.createGraphics();
        
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                int biomeId = grid[c][r];
                
                if (biomeId == FOREST_ID) {
                    g2d.setColor(forestColor);
                } else if (biomeId == LAKE_ID) {
                    g2d.setColor(lakeColor);
                } else {
                    g2d.setColor(meadowColor);
                }
                
                // Vẽ 1 ô vuông 16x16
                g2d.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        g2d.dispose();
    }

    public BufferedImage getMapImage() {
        return mapImage;
    }
    
    // Lấy ID địa hình tại vị trí pixel X, Y
    private int getBiomeIdAtPixel(int pixelX, int pixelY) {
        int c = pixelX / TILE_SIZE;
        int r = pixelY / TILE_SIZE;
        
        // Tránh lỗi Out of Bounds nếu entity đi nhẹ ra ngoài map
        if (c < 0) c = 0;
        if (c >= cols) c = cols - 1;
        if (r < 0) r = 0;
        if (r >= rows) r = rows - 1;
        
        return grid[c][r];
    }

    @Override
    public void applySurvivalRules(Animal animal) {
        int x = (int) animal.getX();
        int y = (int) animal.getY();

        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        int currentBiomeId = getBiomeIdAtPixel(x, y);
        int currentRgb = getRgbByBiomeId(currentBiomeId); // Ánh xạ lại RGB để Animal vẫn hiểu

        if (currentRgb != animal.getLastBiomeColor()) {
            int oldRgb = animal.getLastBiomeColor();

            if (oldRgb == forestColor.getRGB()) {
                if (animal instanceof Rabbit || animal instanceof Wolf) {
                    animal.setSpeed(animal.getSpeed() / animal.getBuffForest());
                }
            }
            if (currentRgb == forestColor.getRGB()) {
                if (animal instanceof Rabbit || animal instanceof Wolf) {
                    animal.setSpeed(animal.getSpeed() * animal.getBuffForest());
                }
            }
            animal.setLastBiomeColor(currentRgb);
        }
    }

    @Override
    public boolean onLand(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return getBiomeIdAtPixel(x, y) != LAKE_ID;
    }

    @Override
    public Vector2D getWaterAvoidanceVector(double worldX, double worldY, double radarRadius) {
        Vector2D avoidance = new Vector2D(0, 0);
        
        // Chuyển radar radius từ pixel sang đơn vị Tile
        int centerCol = (int) worldX / TILE_SIZE;
        int centerRow = (int) worldY / TILE_SIZE;
        int tileRadius = (int) Math.ceil(radarRadius / TILE_SIZE) + 1;

        int minC = Math.max(0, centerCol - tileRadius);
        int maxC = Math.min(cols - 1, centerCol + tileRadius);
        int minR = Math.max(0, centerRow - tileRadius);
        int maxR = Math.min(rows - 1, centerRow + tileRadius);

        Vector2D myPos = new Vector2D(worldX, worldY);
        double radiusSq = radarRadius * radarRadius;

        for (int r = minR; r <= maxR; r++) {
            for (int c = minC; c <= maxC; c++) {
                if (grid[c][r] != LAKE_ID) {
                    continue;
                }
                
                // Lấy tọa độ pixel của tâm Tile nước để tính lực đẩy
                double tileCenterX = (c * TILE_SIZE) + (TILE_SIZE / 2.0);
                double tileCenterY = (r * TILE_SIZE) + (TILE_SIZE / 2.0);
                
                double dx = worldX - tileCenterX;
                double dy = worldY - tileCenterY;
                
                if (dx * dx + dy * dy > radiusSq) {
                    continue;
                }
                
                Vector2D lakeCenter = new Vector2D(tileCenterX, tileCenterY);
                Vector2D pushDir = myPos.subtract(lakeCenter);
                double distance = pushDir.length();
                
                if (distance < 0.5) continue;
                
                double pushForce = radarRadius / distance;
                avoidance = avoidance.add(pushDir.normalize().multiply(pushForce));
            }
        }
        return avoidance;
    }

    public Vector2D getRandomWaterPixel() {
        if (lakeTiles.isEmpty()) return null;
        
        int randomIndex = (int) (Math.random() * lakeTiles.size());
        Vector2D tileCoordinates = lakeTiles.get(randomIndex);
        
        // Trả về Pixel thực tế nằm ở giữa Tile nước đó để con vật di chuyển tới
        double pixelX = (tileCoordinates.x * TILE_SIZE) + (TILE_SIZE / 2.0);
        double pixelY = (tileCoordinates.y * TILE_SIZE) + (TILE_SIZE / 2.0);
        
        return new Vector2D(pixelX, pixelY);
    }
    
    // Helper để Animal có thể giữ lại cơ chế nhận diện cũ dựa trên màu (nếu cần thiết)
    private int getRgbByBiomeId(int biomeId) {
        if (biomeId == FOREST_ID) return forestColor.getRGB();
        if (biomeId == LAKE_ID) return lakeColor.getRGB();
        return meadowColor.getRGB();
    }

    public double getPercentLake() { return percentLake; }
    public Color getForestColor() { return forestColor; }
    public Color getMeadowColor() { return meadowColor; }
    public Color getLakeColor() { return lakeColor; }
    /**
     * Hàm hỗ trợ tương thích ngược cho các class cũ đang dùng getRGB.
     * Chuyển đổi tọa độ pixel thành ID của Tile, sau đó trả về mã màu tương ứng.
     */
    public int getRGB(int x, int y) {
        int biomeId = getBiomeIdAtPixel(x, y);
        return getRgbByBiomeId(biomeId);
    }
    /**
     * Thuật toán làm mịn bản đồ (Cellular Automata)
     * @param iterations Số vòng lặp làm mịn (thường 2-4 là đẹp nhất)
     */
    private void smoothMap(int iterations) {
        for (int i = 0; i < iterations; i++) {
            int[][] newGrid = new int[cols][rows];

            // Quét qua toàn bộ bản đồ
            for (int c = 0; c < cols; c++) {
                for (int r = 0; r < rows; r++) {
                    newGrid[c][r] = getMostCommonNeighbor(c, r);
                }
            }

            // Cập nhật lại bản đồ gốc sau khi làm mịn
            for (int c = 0; c < cols; c++) {
                for (int r = 0; r < rows; r++) {
                    grid[c][r] = newGrid[c][r];
                }
            }
        }
    }

    /**
     * Tìm loại địa hình áp đảo nhất trong vùng 3x3 xung quanh 1 ô
     */
    /**
     * Tìm loại địa hình áp đảo nhất trong vùng 3x3 xung quanh 1 ô
     * Đã khắc phục lỗi sinh ra block lạc lõng khi hòa (tie-breaker)
     */
    private int getMostCommonNeighbor(int col, int row) {
        int meadowCount = 0;
        int forestCount = 0;
        int lakeCount = 0;

        // Quét 8 ô xung quanh và chính nó
        for (int c = col - 1; c <= col + 1; c++) {
            for (int r = row - 1; r <= row + 1; r++) {
                // Nếu vượt ra ngoài viền map, tính nó như địa hình hiện tại của ô đó
                if (c < 0 || c >= cols || r < 0 || r >= rows) {
                    int currentBiome = grid[col][row];
                    if (currentBiome == FOREST_ID) forestCount++;
                    else if (currentBiome == LAKE_ID) lakeCount++;
                    else meadowCount++;
                    continue;
                }

                int neighborBiome = grid[c][r];
                if (neighborBiome == FOREST_ID) forestCount++;
                else if (neighborBiome == LAKE_ID) lakeCount++;
                else meadowCount++;
            }
        }

        // Tìm số lượng áp đảo nhất
        int maxCount = Math.max(meadowCount, Math.max(forestCount, lakeCount));

        // Lấy thông tin biome hiện tại
        int currentBiome = grid[col][row];
        int currentBiomeCount = (currentBiome == FOREST_ID) ? forestCount :
                                (currentBiome == LAKE_ID) ? lakeCount : meadowCount;

        // Nếu biome hiện tại đã thuộc nhóm chiếm đa số (hoặc đồng hạng nhất), ưu tiên giữ nguyên
        // Điều này giúp viền map ổn định và không bị giật/nhiễu qua các vòng lặp
        if (currentBiomeCount == maxCount) {
            return currentBiome;
        }

        // Nếu bị bao vây bởi đa số loại địa hình khác (kẹt 1 block), ép đồng hóa
        // Ưu tiên thứ tự Lake > Forest > Meadow nếu có sự hòa nhau giữa các biome bao vây
        if (lakeCount == maxCount) return LAKE_ID;
        if (forestCount == maxCount) return FOREST_ID;
        return MEADOW_ID;
    }
}