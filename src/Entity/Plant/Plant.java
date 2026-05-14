package Entity.Plant;

import Entity.Entity;
import Environment.Environment;

/**
 * Plant — lớp trừu tượng cho tất cả thực vật trong hệ sinh thái.
 *
 * Thuộc tính mới so với bản cũ:
 *  - age / maxAge      : tuổi cây, khi đủ già thì chết tự nhiên
 *  - spreadRadius      : bán kính lan giống (dùng cho SimulationEngine)
 *  - spreadCooldown    : đếm ngược giữa 2 lần lan giống
 *  - isEdible          : có thể ăn được không (Grass=true, Tree=false)
 *  - nutritionValue    : giá trị dinh dưỡng khi bị ăn
 *  - growthRate        : giữ lại từ bản cũ (tốc độ phát triển)
 */
public abstract class Plant extends Entity {

    // ── Tuổi cây ─────────────────────────────────────────────────────────────
    protected int age    = 0;      // tuổi hiện tại (tính theo tick)
    protected int maxAge = 10000;  // tuổi tối đa, override ở subclass

    // ── Sinh sản / lan giống ─────────────────────────────────────────────────
    protected double spreadRadius  = 0;    // bán kính có thể rải hạt giống
    protected int    spreadCooldown = 0;   // đếm ngược ticks giữa 2 lần lan

    // ── Ăn được không ────────────────────────────────────────────────────────
    protected boolean isEdible       = false;
    protected int     nutritionValue = 0;  // lượng hunger phục hồi khi bị ăn

    // ── Tốc độ sinh trưởng (giữ từ bản cũ) ──────────────────────────────────
    protected int growthRate = 0;

    public Plant(double x, double y, Environment env) {
        super(x, y, env);
    }

    // ── Update chung: tăng tuổi, chết già ────────────────────────────────────
    protected void ageTick() {
    	if (!isAlive()) return;
        age++;
        if (age >= maxAge) {
            this.isAlive = false;
        }
        if (spreadCooldown > 0) spreadCooldown--;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int     getAge()            { return age; }
    public int     getMaxAge()         { return maxAge; }
    public double  getSpreadRadius()   { return spreadRadius; }
    public int     getSpreadCooldown() { return spreadCooldown; }
    public boolean isEdible()          { return isEdible; }
    public int     getNutritionValue() { return nutritionValue; }
    public int     getGrowthRate()     { return growthRate; }

    /** Gọi khi lan giống thành công — reset cooldown. */
    public void triggerSpread() {
        spreadCooldown = 3000 + (int)(Math.random() * 2000);
    }

    /** Gọi khi bị ăn — trả về giá trị dinh dưỡng rồi chết. */
    public int consumedByAnimal() {
        this.isAlive = false;
        return nutritionValue;
    }
}