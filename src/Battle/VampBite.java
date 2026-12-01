package Battle;
import Music.SoundEffectPlayer;
import java.awt.*;

public class VampBite extends Move{

    private boolean soundPlayed = false;

    public VampBite(){
        super("Vamp Bite", 40, 0, 90, 999, "Vamp", "40 base power with 90% accuracy and lifesteal.");
    }
    @Override 
    public void drawAnimation(Graphics2D g, int frame, int userX, int userY, int targetX, int targetY) {

        if (!soundPlayed) {
            SoundEffectPlayer.playSound("src/Music/vampire-hiss.wav");
            soundPlayed = true;
        }

        drawTeeth(g, frame, targetX, targetY, (new Color(200, 0, 40)));
    }

    public void resetSound() {
        soundPlayed = false;
    }
}