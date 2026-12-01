package Battle;
import Music.SoundEffectPlayer;
import java.awt.*;

public class Roar extends Move{

    private boolean soundPlayed = false;

    public Roar(){
        super("Roar", 0, 5, 100, 999, "Attack Buff", "Raises the user's attack by 5.");
    }    
    @Override
public void drawAnimation(Graphics2D g, int frame, int userX, int userY, int targetX, int targetY) {
    if (!soundPlayed) {
        SoundEffectPlayer.playSound("src/Music/roar.wav");
        soundPlayed = true;
    }
    drawRings(g, frame, userX, userY, new Color(255, 140, 0));         // orange sound waves
    drawArrows(g, frame, userX, userY, new Color(255, 80, 40), true);  // attack up
}
public void resetSound() {
    soundPlayed = false;
}
}
