package wildlife.entity.animal;
import java.awt.Color;

import wildlife.entity.Entity;
import wildlife.entity.animal.Animal;
import wildlife.environment.Environment;
import wildlife.strategy.PassiveStrategy;

public class Fish extends Animal {

    // Khai báo khoảng cách an toàn so với bờ
    private static final double SHORE_MARGIN = 20.0;

    public Fish(double x, double y, Environment env) {
        super(x,y,env);	

        this.speed  = 1;   // Bơi chậm trong nước
        this.vision = 60;    // Tầm nhìn vừa phải dưới nước
        this.hunger = 100;
        this.thirst = 100;     // Cá không cần uống nước
        this.size   = 12;
        this.color  = new Color(0, 150, 255); // Xanh biển
        this.buffForest = 0.1;

        this.setCurrentStrategy(new PassiveStrategy());
    }

     @Override
    public boolean canTraverseWater() {
        return true; // Cá vào ô nước
    }

    // Cập nhật hàm kiểm tra: Đảm bảo tâm và vùng xung quanh 20px đều là nước
    private boolean isAquaticTerrainAt(double worldX, double worldY) {
        // 1. Kiểm tra vị trí tâm
        if (this.env.isTerrestrialTerrainAt(worldX, worldY)) return false;

        // 2. Kiểm tra 4 hướng chính (Bắc, Nam, Đông, Tây) cách tâm 20px
        if (this.env.isTerrestrialTerrainAt(worldX, worldY - SHORE_MARGIN)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX, worldY + SHORE_MARGIN)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX - SHORE_MARGIN, worldY)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX + SHORE_MARGIN, worldY)) return false;

        // 3. Kiểm tra 4 góc chéo để tạo thành hình tròn xấp xỉ bán kính 20px
        // Khoảng cách theo trục x và y ở góc chéo: margin * sin(45) ≈ margin * 0.7071
        double diag = SHORE_MARGIN * 0.7071; 
        if (this.env.isTerrestrialTerrainAt(worldX - diag, worldY - diag)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX + diag, worldY - diag)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX - diag, worldY + diag)) return false;
        if (this.env.isTerrestrialTerrainAt(worldX + diag, worldY + diag)) return false;

        return true; // Nếu tất cả các điểm kiểm tra đều không phải đất liền -> an toàn
    }

    @Override
    public boolean move(double dx, double dy) {
        if (dx == 0 && dy == 0) return true;
 
        double len = Math.hypot(dx, dy);
        if (len < 1e-9) return true;
 
        double nx = dx / len;
        double ny = dy / len;

        // Thử bước đầy đủ
        if (tryAquaticMoveTo(this.x + dx, this.y + dy)) return true;
 
        // Thử bước rút dần (0.5x, 0.25x, 0.125x)
        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryAquaticMoveTo(this.x + nx * step, this.y + ny * step)) return true;
        }
 
        // Trượt theo từng trục (đối xứng với đoạn slide của thỏ/sói)
        if (tryAquaticMoveTo(this.x + dx, this.y))       return true;
        if (tryAquaticMoveTo(this.x,       this.y + dy)) return true;
        
        for (double frac = 0.5; frac >= 0.125; frac *= 0.5) {
            double step = len * frac;
            if (tryAquaticMoveTo(this.x + nx * step, this.y))       return true;
            if (tryAquaticMoveTo(this.x,              this.y + ny * step)) return true;
        }
 
        return false;
    }

    private boolean tryAquaticMoveTo(double nextX, double nextY) {
        if (!isAquaticTerrainAt(nextX, nextY)) return false;
        this.x = nextX;
        this.y = nextY;
        return true;
    }

    @Override
    public void updateStrategy(Environment env) {
    }

    @Override public boolean canEat(Entity food)  { return false; }
    @Override public boolean eat(Entity food)      { return false; }
    @Override public void    finishEating()        {}

    @Override public void reproduce(Environment env) {}
}