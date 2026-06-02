package UIandRenderer.Sounds;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList; // THÊM IMPORT NÀY

public class SoundManager {
    private static Clip backgroundClip;
    private static String currentPlayingFile = "";
    private static float volumeLevel = 0.5f;
    
    // ĐỔI THÀNH CopyOnWriteArrayList để bất tử trước lỗi đa luồng
    private static List<Clip> activeClickSounds = new CopyOnWriteArrayList<>();

    public static float getCurrentVolume() { return volumeLevel; }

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
            setVolume(volumeLevel); 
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
        // Giờ có thể lặp thoải mái không lo crash nữa
        for (Clip clip : activeClickSounds) {
            if (clip.isRunning()) clip.stop();
        }
    }

    public static void resumeAll() {
        try {
            if (backgroundClip != null) {
                if (!backgroundClip.isRunning()) {
                    // 1. KIỂM TRA BẢO HIỂM: Nếu nhạc bị kẹt ở cuối file, ép nó về đầu file (0)
                    if (backgroundClip.getFramePosition() >= backgroundClip.getFrameLength()) {
                        backgroundClip.setFramePosition(0);
                    }
                    
                    // 2. THAY ĐỔI QUAN TRỌNG: Dùng .loop() thay vì .start() 
                    // Lệnh này giúp vừa chạy tiếp tại vị trí cũ, vừa giữ trạng thái lặp vô hạn
                    backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
                    
                    // 3. Dự phòng nếu hệ thống âm thanh bị nghẽn (đối với một số dòng máy)
                    if (!backgroundClip.isRunning()) {
                        backgroundClip.flush();
                        backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
            } else if (!currentPlayingFile.isEmpty()) {
                // Nếu clip bị giải phóng nhầm ở đâu đó, nạp lại từ đầu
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
            backgroundClip = null; // Giải phóng hẳn bộ nhớ
            currentPlayingFile = "";
        }
    }
    
    public static void playClickSound(String soundFileName) {
        try {
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            if (audioSrc == null) return;
            
            Clip clickClip = AudioSystem.getClip();
            clickClip.open(AudioSystem.getAudioInputStream(new BufferedInputStream(audioSrc)));
            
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