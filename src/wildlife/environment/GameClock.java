package wildlife.environment;

import wildlife.config.SimulationBalance;

public class GameClock {
    private int days = 1;
    private int hours = 0;
    private int minutes = 0;

    private long virtualMsAccumulator = 0;
    private int seasonMinutesInPhase = 0;
    private boolean isBreedingSeason = false;

    private int minutesAdvancedThisFrame = 0;

    /**
     * Tiến đồng hồ và mùa theo tốc độ tua (1x–4x).
     * Mỗi frame gọi một lần với {@code speedScale} = hệ số pause menu.
     */
    public void update(int speedScale) {
        minutesAdvancedThisFrame = 0;
        if (speedScale <= 0) {
            return;
        }

        virtualMsAccumulator += (long) SimulationBalance.LOOP_SLEEP_MS * speedScale;
        while (virtualMsAccumulator >= SimulationBalance.MS_PER_GAME_MINUTE) {
            virtualMsAccumulator -= SimulationBalance.MS_PER_GAME_MINUTE;
            advanceOneGameMinute();
            minutesAdvancedThisFrame++;
        }
    }

    private void advanceOneGameMinute() {
        minutes++;
        seasonMinutesInPhase++;

        if (seasonMinutesInPhase >= SimulationBalance.SEASON_TOGGLE_EVERY_GAME_MINUTES) {
            isBreedingSeason = !isBreedingSeason;
            seasonMinutesInPhase = 0;
        }

        if (minutes >= 60) {
            minutes = 0;
            hours++;
        }
        if (hours >= 30) {
            hours = 0;
            days++;
        }
    }

    /** Số phút game vừa nhảy trong lần {@link #update(int)} gần nhất (cho thống kê). */
    public int drainMinutesAdvanced() {
        int n = minutesAdvancedThisFrame;
        minutesAdvancedThisFrame = 0;
        return n;
    }

    public String getTimeString() {
        return String.format("Month: %02d | %02d:%02d", days, hours, minutes);
    }

    public boolean isBreedingSeason() {
        return isBreedingSeason;
    }

    public String getSeasonName() {
        return isBreedingSeason ? "Breeding" : "Normal";
    }

    public int getElapsedGameMinutes() {
        return (days - 1) * 24 * 60 + hours * 60 + minutes;
    }
}
