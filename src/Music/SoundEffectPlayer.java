package Music;

import java.io.File;
import javax.sound.sampled.*;

public class SoundEffectPlayer {

    public static void playSound(String soundLocation) {

        try {
            File soundPath = new File(soundLocation);

            AudioInputStream audioInput =
                    AudioSystem.getAudioInputStream(soundPath);

            Clip soundClip = AudioSystem.getClip();

            soundClip.open(audioInput);
            audioInput.close();

            // Listen for when the sound finishes
            soundClip.addLineListener(event -> {

                if (event.getType() == LineEvent.Type.STOP) {

                    // Check if the clip reached the end
                    if (soundClip.getFramePosition() >= soundClip.getFrameLength()) {
                        soundClip.stop();
                        soundClip.close();
                    }
                }
            });

            // Start playing the sound once
            soundClip.start();

        } catch (Exception e) {
            System.out.println("Error playing sound effect: " + e.getMessage());
        }
    }
}
