package UIandRenderer.Sounds;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundManager {
    private static Clip backgroundClip;
    private static String currentPlayingFile = "";
    private static float volumeLevel = 0.0f; // Mặc định 0.0f

    public static float getCurrentVolume() { return volumeLevel; }

    public static void setVolume(float volume) {
        volumeLevel = volume;
        if (backgroundClip != null && backgroundClip.isOpen()) {
            try {
                FloatControl gainControl = (FloatControl) backgroundClip.getControl(FloatControl.Type.MASTER_GAIN);
                // Đảm bảo không để giá trị log quá nhỏ gây lỗi
                float dB = (float) (Math.log(volume <= 0.0001 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            } catch (Exception e) {
                System.err.println("Không thể chỉnh volume: " + e.getMessage());
            }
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
            
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioStream);
            
            // --- QUAN TRỌNG: Áp dụng volume ngay khi mở clip, TRƯỚC KHI start ---
            setVolume(volumeLevel); 
            
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.start();
            
            currentPlayingFile = soundFileName;
        } catch (Exception e) {
            System.err.println("Lỗi nhạc nền: " + e.getMessage());
        }
    }

    public static void stopMusic() {
        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
            currentPlayingFile = "";
        }
    }
    
    public static void playClickSound(String soundFileName) {
        try {
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            Clip clickClip = AudioSystem.getClip();
            clickClip.open(audioStream);
            clickClip.start();
        } catch (Exception e) {
            System.err.println("Lỗi âm thanh click: " + e.getMessage());
        }
    }
}