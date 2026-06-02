package wildlife.ui.sound;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SoundManager {
    private static Clip backgroundClip;
    private static String currentPlayingFile = "";
    private static float volumeLevel = 0.5f;
    
    // CopyOnWriteArrayList để bất tử trước lỗi đa luồng
    private static List<Clip> activeClickSounds = new CopyOnWriteArrayList<>();

    public static float getCurrentVolume() { return volumeLevel; }

    // --- THÊM HÀM NÀY: Hàm dùng chung để set volume cho 1 clip bất kỳ ---
    private static void applyVolumeToClip(Clip clip, float volume) {
        if (clip != null && clip.isOpen()) {
            try {
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(volume <= 0.0001 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            } catch (Exception e) {
                // Bỏ qua nếu clip không hỗ trợ MASTER_GAIN
                // System.err.println("Không thể chỉnh volume cho clip: " + e.getMessage());
            }
        }
    }

    // --- SỬA HÀM NÀY: Cập nhật âm lượng cho cả nhạc nền VÀ các tiếng động đang chạy ---
    public static void setVolume(float volume) {
        volumeLevel = volume;
        
        // Cập nhật nhạc nền
        applyVolumeToClip(backgroundClip, volumeLevel);
        
        // Cập nhật tất cả các tiếng động vật/click đang phát
        for (Clip clip : activeClickSounds) {
            applyVolumeToClip(clip, volumeLevel);
        }
    }

    public static void playMusic(String soundFileName) {
        if (soundFileName.equals(currentPlayingFile) && backgroundClip != null && backgroundClip.isRunning()) {
            return;
        }
        try {
            if (backgroundClip != null) {
                backgroundClip.stop();
                backgroundClip.close();
            }
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            if (audioSrc == null) return;
            
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc)));
            
            // Áp dụng âm lượng
            applyVolumeToClip(backgroundClip, volumeLevel); 
            
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.start();
            currentPlayingFile = soundFileName;
        } catch (Exception e) {
            System.err.println("Lỗi nhạc nền: " + e.getMessage());
        }
    }

    public static void pauseAll() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
        }
        for (Clip clip : activeClickSounds) {
            if (clip.isRunning()) clip.stop();
        }
    }

    public static void resumeAll() {
        try {
            if (backgroundClip != null) {
                if (!backgroundClip.isRunning()) {
                    if (backgroundClip.getFramePosition() >= backgroundClip.getFrameLength()) {
                        backgroundClip.setFramePosition(0);
                    }
                    backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
                    if (!backgroundClip.isRunning()) {
                        backgroundClip.flush();
                        backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
            } else if (!currentPlayingFile.isEmpty()) {
                playMusic(currentPlayingFile);
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi tiếp tục nhạc nền: " + e.getMessage());
        }
    }

    public static void stopMusic() {
        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
            backgroundClip = null;
            currentPlayingFile = "";
        }
    }
    
    // --- SỬA HÀM NÀY: Áp dụng âm lượng trước khi phát tiếng mới ---
    public static void playClickSound(String soundFileName) {
        try {
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            if (audioSrc == null) return;
            
            Clip clickClip = AudioSystem.getClip();
            clickClip.open(AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc)));
            
            // QUAN TRỌNG: Gán âm lượng hiện tại cho tiếng động vật/click trước khi phát
            applyVolumeToClip(clickClip, volumeLevel);
            
            activeClickSounds.add(clickClip);
            clickClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    activeClickSounds.remove(clickClip);
                    clickClip.close();
                }
            });
            clickClip.start();
        } catch (Exception e) {
            System.err.println("Lỗi click sound: " + e.getMessage());
        }
    }
}