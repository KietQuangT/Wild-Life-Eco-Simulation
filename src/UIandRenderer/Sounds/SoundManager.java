package UIandRenderer.Sounds;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SoundManager {
    private static Clip backgroundClip;
    private static String currentPlayingFile = "";
    private static float volumeLevel = 0.0f; // Mặc định 50%
    
    // Danh sách theo dõi tất cả hiệu ứng âm thanh đang phát để có thể tắt ngay lập tức khi Pause
    private static List<Clip> activeClickSounds = new ArrayList<>();

    public static float getCurrentVolume() { return volumeLevel; }

    // Chỉnh âm lượng cho nhạc nền
    public static void setVolume(float volume) {
        volumeLevel = volume;
        if (backgroundClip != null && backgroundClip.isOpen()) {
            try {
                FloatControl gainControl = (FloatControl) backgroundClip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(volume <= 0.0001 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
                gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
            } catch (Exception e) {
                System.err.println("Không thể chỉnh volume: " + e.getMessage());
            }
        }
    }

    // Phát nhạc nền (Lặp lại liên tục)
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
            
            setVolume(volumeLevel); 
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.start();
            
            currentPlayingFile = soundFileName;
        } catch (Exception e) {
            System.err.println("Lỗi nhạc nền: " + e.getMessage());
        }
    }

    // Tạm dừng mọi âm thanh (nhạc + hiệu ứng)
    public static void pauseAll() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
        }
        for (Clip clip : activeClickSounds) {
            if (clip.isRunning()) clip.stop();
        }
    }

    // Tiếp tục mọi âm thanh sau khi Pause
    public static void resumeAll() {
        // 1. Phục hồi nhạc nền
        if (backgroundClip != null) {
            // Kiểm tra nếu nó chưa đóng và không chạy
            if (!backgroundClip.isRunning()) {
                backgroundClip.start(); 
                // Nếu vẫn không chạy, kiểm tra xem nó có bị lỗi frame không
                if (!backgroundClip.isRunning()) {
                    System.out.println("Cố gắng khởi động lại Clip...");
                    backgroundClip.flush(); // Làm sạch bộ đệm âm thanh
                    backgroundClip.start();
                }
            }
        } else if (!currentPlayingFile.isEmpty()) {
            // Nếu backgroundClip đã bị mất (null), nạp lại file
            playMusic(currentPlayingFile);
        }

        // 2. Phục hồi các hiệu ứng đang chạy
        for (Clip clip : activeClickSounds) {
            if (!clip.isRunning()) {
                clip.start();
            }
        }
    
        // 2. Tiếp tục các tiếng hiệu ứng
        for (Clip clip : activeClickSounds) {
            if (!clip.isRunning()) {
                clip.start();
            }
        }
    }

    // Dừng và đóng nhạc nền
    public static void stopMusic() {
        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
            currentPlayingFile = "";
        }
    }
    
    // Phát hiệu ứng âm thanh 1 lần (Click, sột soạt, nhiễu...)
    public static void playClickSound(String soundFileName) {
        try {
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            if (audioSrc == null) return;
            
            Clip clickClip = AudioSystem.getClip();
            clickClip.open(AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc)));
            
            // Thêm vào danh sách để quản lý (tắt khi pause)
            activeClickSounds.add(clickClip);
            
            clickClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    activeClickSounds.remove(clickClip); // Tự xóa khỏi danh sách khi phát xong
                    clickClip.close(); // Giải phóng RAM
                }
            });
            
            clickClip.start();
        } catch (Exception e) {
            System.err.println("Lỗi âm thanh click: " + e.getMessage());
        }
    }
}