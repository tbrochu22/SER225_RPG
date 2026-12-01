package Battle;
import Music.SoundEffectPlayer;
import java.awt.*;

public class Growl extends Move{

    private boolean soundPlayed = false;

    public Growl(){
        super("Growl", 0, 10, 80, 999, "Attack Debuff", "Lowers the opponent's attack by 10.");
    }

    @Override
    public void drawAnimation(Graphics2D g, int frame, int userX, int userY, int targetX, int targetY) {

        if (!soundPlayed) {
            SoundEffectPlayer.playSound("src/Music/growl.wav");
            soundPlayed = true;
        }

        drawRings(g, frame, userX, userY, new Color(120, 40, 160));            // purple sound waves
        drawArrows(g, frame, targetX, targetY, new Color(220, 40, 40), false); // their attack down
    }

    public void resetSound() {
        soundPlayed = false;
    }
}
