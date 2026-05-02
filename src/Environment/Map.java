package Environment;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import Entity.Animal;
import Entity.Rabbit;
import Entity.Wolf;

public class Map extends Environment {
    private BufferedImage mapImage;
    private double percentForest;
    private double percentLake;
    private final Color FOREST = new Color(45, 106, 79);
    private final Color MEADOW = new Color(116, 195, 101);
    private final Color LAKE = new Color(72, 202, 228);

    public Map(int width, int height,double percentForest,double percentLake) {
        super(width, height);
        this.percentForest=percentForest;
        this.percentLake=percentLake;
        this.mapImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        generateOrganicPixelMap();
    }

    private void generateOrganicPixelMap() {
        int totalPixels = width * height;

        // 1. Phủ nền Đồng cỏ cho toàn bộ ảnh
        int meadowRGB = MEADOW.getRGB();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mapImage.setRGB(x, y, meadowRGB);
            }
        }

        // 2. Loang Rừng (chiếm 30% bản đồ)
        growBiome(FOREST, (int)(totalPixels * percentForest));

        // 3. Loang Hồ (chiếm 15% bản đồ)
        growBiome(LAKE, (int)(totalPixels * percentLake));
    }

    
 // --- THUẬT TOÁN LOANG MÀU (ĐÃ SỬA LỖI MẤT HỒ) ---
    private void growBiome(Color biomeColor, int targetArea) {
        int meadowRGB = MEADOW.getRGB();
        int targetRGB = biomeColor.getRGB();
        List<Integer> edges = new ArrayList<>();
        int currentArea = 0;

        // ĐỔI THÀNH: Vòng lặp chạy cho đến khi nào ĐỦ DIỆN TÍCH thì thôi
        while (currentArea < targetArea) {
            
            // NẾU DANH SÁCH TRỐNG (Lúc mới chạy, hoặc do loang bị kẹt) -> TẠO HẠT GIỐNG MỚI
            if (edges.isEmpty()) {
                int startX, startY;
                // Bắt máy tính random liên tục cho đến khi tìm ĐÚNG bãi Đồng Cỏ
                do {
                    startX = (int) (Math.random() * width);
                    startY = (int) (Math.random() * height);
                } while (mapImage.getRGB(startX, startY) != meadowRGB);
                
                // Tìm được đất ngon rồi thì ném vào danh sách chờ
                edges.add(startY * width + startX);
            }

            // --- Lấy pixel ra vẽ (Logic giữ nguyên) ---
            int randIndex = (int) (Math.random() * edges.size());
            int pixelIndex = edges.get(randIndex);
            
            int lastElement = edges.remove(edges.size() - 1);
            if (randIndex < edges.size()) {
                edges.set(randIndex, lastElement);
            }

            int px = pixelIndex % width;
            int py = pixelIndex / width;

            // Đổ màu và lây lan
            if (mapImage.getRGB(px, py) == meadowRGB) {
                mapImage.setRGB(px, py, targetRGB);
                currentArea++;

                if (px > 0) edges.add(py * width + (px - 1));
                if (px < width - 1) edges.add(py * width + (px + 1));
                if (py > 0) edges.add((py - 1) * width + px);
                if (py < height - 1) edges.add((py + 1) * width + px);
            }
        }
    }
    public BufferedImage getMapImage() { return mapImage; }
    public void applySurvivalRules(Animal animal) {
        // 1. Lấy tọa độ hiện tại của con vật
        int x = (int) animal.getX(); // Nếu tọa độ là double thì ép kiểu về int
        int y = (int) animal.getY();

        // KIỂM TRA AN TOÀN: Tránh lỗi văng game nếu con vật đi ra ngoài màn hình
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return; 
        }

        // 2. Lấy mã màu của vùng đất dưới chân con vật
        int currentRGB = mapImage.getRGB(x, y);

        // 3. LOGIC ON-ENTER / ON-EXIT: Phát hiện bước sang vùng màu mới
        if (currentRGB != animal.getLastBiomeColor()) {
            
            int oldRGB = animal.getLastBiomeColor();

            // --- TRẢ LẠI CHỈ SỐ KHI BƯỚC RA KHỎI VÙNG CŨ ---
            if (oldRGB == FOREST.getRGB()) {
                if (animal instanceof Rabbit) {
                	animal.setSpeed(animal.getSpeed() / animal.getBuffForest());
                	System.out.println("Trả lại tốc độ cho thỏ");
                }
                else if (animal instanceof Wolf) { 
                	animal.setSpeed(animal.getSpeed() / animal.getBuffForest());
                	System.out.println("Trả lại tốc độ cho sói");
                }
            } 
            else if (oldRGB == LAKE.getRGB()) {
                // Ví dụ: Bơi dưới hồ chậm, lên bờ phải trả lại tốc độ
                animal.setSpeed(animal.getSpeed() / animal.getBuffLake()); 
                System.out.println("Trả lại tốc độ");
            }

            // --- ÁP DỤNG BUFF/DEBUFF KHI BƯỚC VÀO VÙNG MỚI ---
            if (currentRGB == FOREST.getRGB()) {
                if (animal instanceof Rabbit) {
                	animal.setSpeed(animal.getSpeed() * animal.getBuffForest());
                	System.out.println("Thỏ đã vào rừng: Tốc độ +50% (Quen thuộc địa hình)");
                }
                else if (animal instanceof Wolf) {
                	animal.setSpeed(animal.getSpeed() * animal.getBuffForest());
                	System.out.println("Sói đã vào rừng: Tốc độ -25% (Bị vướng cây cối)");
                }
            } 
            else if (currentRGB == LAKE.getRGB()) {
                // Ai xuống nước bơi cũng bị chậm đi 50%
                animal.setSpeed(animal.getSpeed() * animal.getBuffLake());
                System.out.println("1 Entity vào hồ: Tốc độ -75%");
            } 
            // MEADOW (Đồng cỏ) là địa hình chuẩn, không buff không debuff tốc độ nên ta bỏ qua

            // Cập nhật trí nhớ cho con vật: "Mình đã sang vùng mới rồi nhé"
            animal.setLastBiomeColor(currentRGB);
        }
    }
    public boolean onLand(int x, int y) {
    	if (mapImage.getRGB(x, y)== LAKE.getRGB())
    		return false;
    	else return true;
    }

	public double getPercentLake() {
		return percentLake;
	}
    public int getRGB(int x,int y) {
    	return mapImage.getRGB(x, y);
    }

	public Color getFOREST() {
		return FOREST;
	}

	public Color getMEADOW() {
		return MEADOW;
	}

	public Color getLAKE() {
		return LAKE;
	}
    
}