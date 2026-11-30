package Screens;

import Engine.*;
import Game.ScreenCoordinator;
import Level.Map;
import Level.Player;
import Level.Script;
import Level.Textbox;
import Scripts.SimpleTextScript;
import SpriteFont.SpriteFont;
import GameObject.Sprite;
import Utils.Colors;

import java.awt.*;

// This class is for the intro screen
public class IntroScreen extends Screen {
    protected SpriteFont introMessage;
    protected SpriteFont skipMessage;
    protected Sprite knight;
    protected Sprite archer;
    protected Sprite cookie;
    protected Sprite slime1;
    protected Sprite slime2;
    protected Sprite slime3;
    protected Sprite slime4;
    protected Sprite wolf;
    protected Sprite mage;
    protected Sprite nomad;
    protected Sprite arch;
    protected Sprite house;
    protected Sprite rock;
    protected KeyLocker keyLocker = new KeyLocker();
    protected KeyLocker spacePressLocker = new KeyLocker();
    protected ScreenCoordinator screenCoordinator;
    protected PlayLevelScreen playLevelScreen;
    protected Textbox textbox;
    protected Script introScript;
    protected boolean introFinished;
    protected boolean cutsceneStarted;
    protected int spacePressTracker;
    protected Map map;

    public IntroScreen(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
        initialize();
    }

    @Override
    public void initialize() {
        introMessage = new SpriteFont("Press Space to Begin Your Adventure", 150, 190, "Arial", 30, Color.black);
        skipMessage = new SpriteFont("Press E to Skip", 20, 575, "Arial", 20, Color.black);

        knight = new Sprite(ImageLoader.loadSubImage("KnightSheet.png", Colors.MAGENTA, 0, 0, 24, 24));
        knight.setScale(5);
        int knightSize = 24 * 5;
        knight.setLocation(400 - knightSize / 2, 302 - knightSize / 2);

        archer = new Sprite(ImageLoader.loadSubImage("Archer.png", Colors.MAGENTA, 0, 0, 24, 24));
        archer.setScale(5);
        int archerSize = 24 * 5;
        archer.setLocation(600 - archerSize / 2, 302 - archerSize / 2);

        cookie = new Sprite(ImageLoader.loadSubImage("Cookie.png", Colors.MAGENTA, 0, 0, 16, 16));
        cookie.setScale(5);
        int cookieSize = 16 * 5;
        cookie.setLocation(500 - cookieSize / 2, 302 - cookieSize / 2);

        mage = new Sprite(ImageLoader.loadSubImage("Mage.png", Colors.MAGENTA, 0, 0, 24, 24));
        mage.setScale(5);
        int mageSize = 24 * 5;
        mage.setLocation(700 - mageSize / 2, 302 - mageSize / 2);

        nomad = new Sprite(ImageLoader.loadSubImage("Nomad.png", Colors.MAGENTA, 0, 0, 24, 24));
        nomad.setScale(5);
        int nomadSize = 24 * 5;
        nomad.setLocation(500 - nomadSize / 2, 250 - nomadSize / 2);

        arch = new Sprite(ImageLoader.loadSubImage("Archaeologist.png", Colors.MAGENTA, 0, 0, 24, 24));
        arch.setScale(5);
        int archSize = 24 * 5;
        arch.setLocation(510 - archSize / 2, 350 - archSize / 2);

        slime1 = new Sprite(ImageLoader.loadSubImage("Boss1.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime1.setScale(5);
        int slime1Size = 24 * 5;
        slime1.setLocation(710 - slime1Size / 2, 410 - slime1Size / 2);

        slime2 = new Sprite(ImageLoader.loadSubImage("Boss2.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime2.setScale(5);
        int slime2Size = 24 * 5;
        slime2.setLocation(590 - slime2Size / 2, 410 - slime2Size / 2);

        slime3 = new Sprite(ImageLoader.loadSubImage("Boss3.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime3.setScale(5);
        int slime3Size = 24 * 5;
        slime3.setLocation(650 - slime3Size / 2, 302 - slime3Size / 2);

        slime4 = new Sprite(ImageLoader.loadSubImage("SlimeBoss.png", Colors.MAGENTA, 0, 0, 32, 32));
        slime4.setScale(5);
        int slime4Size = 32 * 5;
        slime4.setLocation(600 - slime4Size / 2, 302 - slime4Size / 2);

        wolf = new Sprite(ImageLoader.loadSubImage("SparkWolf.png", Colors.MAGENTA, 0, 0, 32, 32));
        wolf.setScale(5);
        int wolfSize = 32 * 4;
        wolf.setLocation(500 - wolfSize / 2, 200 - wolfSize / 2);

        house = new Sprite(ImageLoader.loadSubImage("House.png", Colors.MAGENTA, 0, 0, 40, 40));
        house.setScale(5);
        int houseSize = 40 * 5;
        house.setLocation(600 - houseSize / 2, 250 - houseSize / 2);

        rock = new Sprite(ImageLoader.loadSubImage("Rock.png", Colors.MAGENTA, 0, 0, 16, 16));
        int rockSize = 16;
        rock.setLocation(460 - rockSize / 2, 360 - rockSize / 2);

        spacePressTracker = 0;
        keyLocker.lockKey(Key.SPACE);
        keyLocker.lockKey(Key.E);
        spacePressLocker.lockKey(Key.SPACE);
        introFinished = false;
        cutsceneStarted = false;

        playLevelScreen = new PlayLevelScreen(screenCoordinator);
        playLevelScreen.initialize();

        map = playLevelScreen.getMap();
        Player player = playLevelScreen.getPlayer();
        textbox = map.getTextbox();

        introScript = new SimpleTextScript(new String[] {
            "There once lived a brave knight.",
            "That's them, right there.",
            "What's that? What's their name?",
            "They don't have one :(",
            "Their parents weren't that creative.",
            "They're kinda the silent protagonist type.",
            "Y'know, like most RPG protagonists.",
            "Basically a self-insert for the player. YOU.",
            "Anyway, this knight was revered as a hero.",
            "For helping the good people of their kingdom.",
            "Like giving children cookies.",
            "But one tragic day, the kingdom was attacked by a horde of slimes.",
            "They ravaged the knight's village, destroying everything in their path.",
            "The slimes were led by 3 generals, each more powerful than the last.",
            "The slimes hypnotized other creatures across the land and turned them into their minions.",
            "Then the most powerful general, the slime king, appeared before the knight and their parents.",
            "The king gloated about how their family was pathetic.",
            "And decided that he wanted a snack.",
            "He unhinged his jaw and lunged at the knight's parents.",
            "The knight's parents were killed in the attack.",
            "The slime king decided to leave the knight alive.",
            "He thought that there was no way they could defeat him.",
            "The slime king then left, leaving the knight devestated.",
            "The knight vowed to avenge their parents and defeat the slimes.",
            "They set out on a journey east to find the source of the slime invasion.",
            "Along the way they encountered something unholy.",
            "A single small pebble in the road.",
            "The knight tripped and fell on the pebble and hit their head very badly.",
            "Turns out, they had gotten a concussion from the fall.",
            "Now they can only remember how to do 4 things at once!",
            "They also don't remember any of their other techniques.",
            "What tregedy!", 
            "Almost as bad as watching their parents get brutally eaten by a slime.",
            "(Maybe that's what they get for not being creative with names.)",
            "Anyway, the knight continues forth and eventually finds a rocky pathway.",
            "In the distance, they see a mage at the entrance of the path.",
            "The knight walks up and strikes up a conversation with the mage.",
            "This is where their journey truely begins.",
        });
        introScript.setMap(map);
        introScript.setPlayer(player);
        introScript.initialize();
    }

    @Override
    public void update() {
        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
            spacePressLocker.unlockKey(Key.SPACE);
        }

        if (Keyboard.isKeyUp(Key.E)) {
            keyLocker.unlockKey(Key.E);
        }

        if (Keyboard.isKeyDown(Key.SPACE)
                && !spacePressLocker.isKeyLocked(Key.SPACE)) {
            spacePressTracker++;
            spacePressLocker.lockKey(Key.SPACE);
        }

        if (Keyboard.isKeyDown(Key.E) && !keyLocker.isKeyLocked(Key.E)) {
            screenCoordinator.setGameState(Game.GameState.LEVEL);
        }

        if (!cutsceneStarted && Keyboard.isKeyUp(Key.SPACE)) {
            textbox.setInteractKey(Key.SPACE);
            map.setActiveScript(introScript);
            cutsceneStarted = true;
        }

        if (cutsceneStarted && introScript.isActive()) {
            if (textbox.isActive()) {
                textbox.update();
            }
            introScript.update();
        }

        if (cutsceneStarted
                && introFinished
                && Keyboard.isKeyDown(Key.SPACE)
                && !keyLocker.isKeyLocked(Key.SPACE)) {
            screenCoordinator.setGameState(Game.GameState.LEVEL);
        }

        if (cutsceneStarted && !introScript.isActive()
                && !textbox.isActive() && !introFinished) {
            introFinished = true;
            keyLocker.lockKey(Key.SPACE);
        }
    }

    public void draw(GraphicsHandler graphicsHandler) {
        graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), Color.blue);
        Graphics2D g = graphicsHandler.getGraphics();
        g.setColor(new Color(250, 230, 90));
        g.fillOval(40, 40, 80, 80);  
        g.setColor(new Color(100, 200, 100));
        g.fillOval(-350, 150, 1000, 700);
        g.setColor(new Color(125, 225, 100));
        g.fillOval(200,150,1000,500);
        g.setColor(new Color(170, 250, 100)); 
        g.fillOval(-100,150,1000,600);
        g.setColor(Color.black);

        switch (spacePressTracker) {
            case 0:
                knight.draw(graphicsHandler);
                break;
            case 1:
                knight.draw(graphicsHandler);
                Color originalColor = g.getColor();
                Stroke originalStroke = g.getStroke();
                g.setColor(Color.RED);
                g.setStroke(new BasicStroke(10));
                g.drawOval(325, 227, 150, 150);
                g.setColor(originalColor);
                g.setStroke(originalStroke);
                break;
            case 2:
                knight.draw(graphicsHandler);
                break;
            case 3:
                knight.draw(graphicsHandler);
                break;
            case 4:
                knight.draw(graphicsHandler);
                break;
            case 5:
                knight.draw(graphicsHandler);
                break;
            case 6:
                knight.draw(graphicsHandler);
                break;
            case 7:
                knight.draw(graphicsHandler);
                break;
            case 8:
                knight.draw(graphicsHandler);
                break;
            case 9:
                knight.draw(graphicsHandler);
                archer.draw(graphicsHandler);
                break;
            case 10:
                knight.draw(graphicsHandler);
                archer.draw(graphicsHandler);
                cookie.draw(graphicsHandler);
                break;
            case 11:
                knight.draw(graphicsHandler);
                slime4.draw(graphicsHandler);
                break;
            case 12:
                knight.draw(graphicsHandler);
                house.draw(graphicsHandler);
                slime4.draw(graphicsHandler);
                break;
            case 13:
                knight.draw(graphicsHandler);
                slime1.draw(graphicsHandler);
                slime2.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                break;
            case 14:
                knight.draw(graphicsHandler);
                slime1.draw(graphicsHandler);
                slime2.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                wolf.draw(graphicsHandler);
                break;
            case 15:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                nomad.draw(graphicsHandler);
                arch.draw(graphicsHandler);
                break;
            case 16:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                nomad.draw(graphicsHandler);
                arch.draw(graphicsHandler);
                break;
            case 17:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                nomad.draw(graphicsHandler);
                arch.draw(graphicsHandler);
                break;
            case 18:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                nomad.draw(graphicsHandler);
                arch.draw(graphicsHandler);
                break;
            case 19:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                break;
            case 20:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                break;
            case 21:
                knight.draw(graphicsHandler);
                slime3.draw(graphicsHandler);
                break;
            case 22:
                knight.draw(graphicsHandler);
                break;
            case 23:
                knight.draw(graphicsHandler);
                break;
            case 24:
                knight.draw(graphicsHandler);
                break;
            case 25:
                knight.draw(graphicsHandler);
                break;
            case 26:
                knight.draw(graphicsHandler);
                rock.draw(graphicsHandler);
                break;
            case 27:
                knight.draw(graphicsHandler);
                rock.draw(graphicsHandler);
                break;
            case 28:
                knight.draw(graphicsHandler);
                break;
            case 29:
                knight.draw(graphicsHandler);
                break;
            case 30:
                knight.draw(graphicsHandler);
                break;
            case 31:
                knight.draw(graphicsHandler);
                break;
            case 32:
                knight.draw(graphicsHandler);
                break;
            case 33:
                knight.draw(graphicsHandler);
                break;
            case 34:
                knight.draw(graphicsHandler);
                break;
            case 35:
                knight.draw(graphicsHandler);
                mage.draw(graphicsHandler);
                break;
            case 36:
                knight.draw(graphicsHandler);
                mage.draw(graphicsHandler);
                break;
            case 37:
                knight.draw(graphicsHandler);
                mage.draw(graphicsHandler);
                break;
            case 38:
                knight.draw(graphicsHandler);
                break;
        }

        skipMessage.draw(graphicsHandler);

        if (textbox.isActive()) {
            textbox.draw(graphicsHandler);
        } else {
            introMessage.draw(graphicsHandler);
        }
    }
}

