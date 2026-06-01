package UIandRenderer.Sounds;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundManager {
    private static Clip backgroundClip;
    private static String currentPlayingFile = "";

    // Dùng chung một hàm này cho tất cả nhạc nền
    public static void playMusic(String soundFileName) {
        // Nếu file đang phát rồi thì không làm gì cả
        if (soundFileName.equals(currentPlayingFile) && backgroundClip != null && backgroundClip.isRunning()) {
            return;
        }

        try {
            if (backgroundClip != null) {
                backgroundClip.stop();
                backgroundClip.close();
            }
            
            InputStream audioSrc = SoundManager.class.getResourceAsStream("/sounds/" + soundFileName);
            if (audioSrc == null) {
                System.err.println("Không tìm thấy file: /sounds/" + soundFileName);
                return;
            }
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);
            
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioStream);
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