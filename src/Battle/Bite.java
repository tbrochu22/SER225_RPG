package Battle;

import Music.SoundEffectPlayer;
import java.awt.*;

public class Bite extends Move {

    private boolean soundPlayed = false;

    public Bite() {
        super("Bite", 40, 0, 95, 999, "Normal", "40 base power with 95% accuracy.");
    }

    @Override
    public void drawAnimation(Graphics2D g, int frame, int userX, int userY, int targetX, int targetY) {

        if (!soundPlayed) {
            SoundEffectPlayer.playSound("src/Music/bite_sound.wav");
            soundPlayed = true;
        }

        drawTeeth(g, frame, targetX, targetY, Color.white);
    }

    public void resetSound() {
        soundPlayed = false;
    }
}