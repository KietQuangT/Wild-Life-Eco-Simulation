package Environment;

public class GameClock {
    private int days = 1;
    private int hours = 0;
    private int minutes = 0;
    private long lastUpdateTime;

    public GameClock() {
        this.lastUpdateTime = System.currentTimeMillis();
    }

    public void update() {
        long currentTime = System.currentTimeMillis();
        // Nếu đã trôi qua 1000ms (1 giây thực)
        if (currentTime - lastUpdateTime >= 1000) {
            minutes++; // Tăng 1 phút game
            lastUpdateTime = currentTime;

            if (minutes >= 60) {
                minutes = 0;
                hours++;
            }
            if (hours >= 24) {
                hours = 0;
                days++;
            }
        }
    }

    // Trả về chuỗi định dạng Day: 01 - 00:00
    public String getTimeString() {
        return String.format("Day: %02d | %02d:%02d", days, hours, minutes);
    }
}