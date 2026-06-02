package wildlife.util;

public class Vector2D {
    public final double x;
    public final double y;
    
    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // 1. Tính độ dài của vector (Khoảng cách thực tế)
    public double length() {
        return Math.sqrt((x * x) + (y * y));
    }

    // 2. Chuẩn hoá vector (Normalize) - Đưa độ dài về đúng bằng 1
    public Vector2D normalize() {
        double len = length();
        if (len == 0) {
            return new Vector2D(0, 0); // Tránh lỗi chia cho 0
        }
        return new Vector2D(x / len, y / len);
    }

    // 3. Phép nhân với 1 số vô hướng (Dùng để nhân với tốc độ)
    public Vector2D multiply(double scalar) {
        return new Vector2D(x * scalar, y * scalar);
    }

    // 4. Phép trừ 2 vector (Dùng để tìm hướng từ điểm A đến điểm B)
    // Ví dụ: hướng từ Kẻ thù -> Mình = Mình.subtract(Kẻ thù)
    public Vector2D subtract(Vector2D other) {
        return new Vector2D(this.x - other.x, this.y - other.y);
    }
    
    // 5. Phép cộng 2 vector (Dùng để tính toạ độ mới)
    public Vector2D add(Vector2D other) {
        return new Vector2D(this.x + other.x, this.y + other.y);
    }

    @Override
    public String toString() {
        return String.format("Vector2D(%.2f, %.2f)", x, y);
    }
}