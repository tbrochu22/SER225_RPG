package Screens;

import Engine.*;
import GameObject.Sprite;
import Level.Map;
import Level.Player;
import Level.Script;
import Level.Textbox;
import Scripts.SimpleTextScript;
import SpriteFont.SpriteFont;
import Tilesets.VolcanoTileset;
import Utils.Colors;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

// This class is for the ending cutscene, which plays after the final boss (King Slime) is defeated
// it works just like the IntroScreen: a storybook scene is drawn while a script shows the narration in the textbox,
// and each press of space moves on to the next line (and the next scene)
// when the story is over it offers "Continue Playing" or "Exit to Main Menu"
public class EndScreen extends Screen {
    private static final String[] OPTIONS = { "Continue Playing", "Exit to Main Menu" };
    private static final Key[] MENU_KEYS = { Key.UP, Key.DOWN, Key.W, Key.S, Key.ENTER, Key.SPACE };

    // the narration, one entry per textbox line (scenes[i] is what's drawn while line i is showing)
    private static final String[] LINES = {
        "The slime king let out one last, very squishy groan.",
        "The whole cave suddenly smelled like grape jelly. Nobody asked.",
        "But they had done it.",
        "With the king gone, no one could stand in the knights way.",
        "Far away, the villagers felt the ground stop shaking.",
        "Word spread fast: the slime king was finally defeated!",
        "They cheered and danced in the streets. Someone brought a trumpet.",
        "Closer by, the mage appeared at the mouth of the cave.",
        "He had watched the knight pick up every technique along the way.",
        "Remember that concussion? Turns out it wasn't permanent.",
        "The mage had something to tell the knight if they were to return to them.",
        "The nomad and the archaeologist wandered in to see what all the fuss was about.",
        "The kingdom was rebuilt, one house at a time.",
        "And the knight was once again revered as a hero.",
        "They still don't have a name, though.",
        "(Maybe their parents were onto something.)",
        "And so, the knight's long journey comes to an end.",
        "Thanks for playing!",
    };

    // the lines during which the villagers in the distance are cheering (jumping up and down in the cave entrance)
    private static final int[] CHEER_LINES = { 4, 5, 6, 12, 13 };

    // cave look: the same VolcanoTileset tiles as the cave map (CaveMap / cave_map.txt), drawn at the game's 3x tile scale
    private static final int TILE = 48;
    private static final int[] WALL_PATTERN = { 20, 21, 20, 20, 22, 20, 21, 20, 20, 22, 20, 20, 21, 20, 22, 20, 20, 21, 20, 20 };
    // the distant view out of the cave: an arch in the top wall that looks out on the kingdom
    private static final int WINDOW_X = 280, WINDOW_Y = 14, WINDOW_W = 240, WINDOW_H = 130;

    protected SpriteFont skipMessage;
    protected Sprite knight, king, slime1, slime2, mage, archer, nomad, arch;
    protected Sprite[][] scenes;
    // the distant view out of the cave: tiny houses and villagers (villagers jump around while they're cheering)
    protected Sprite[] houses;
    protected Sprite[] villagers;
    protected int[] villagerBaseY;
    protected BufferedImage floorTile, crystalTile;
    protected BufferedImage[] wallTiles;
    protected int frame;
    protected KeyLocker keyLocker = new KeyLocker();
    protected KeyLocker spacePressLocker = new KeyLocker();
    protected KeyLocker menuKeyLocker = new KeyLocker();
    protected PlayLevelScreen playLevelScreen;
    protected Textbox textbox;
    protected Script endScript;
    protected Map map;
    protected boolean cutsceneStarted;
    protected boolean endFinished;
    protected int spacePressTracker;
    protected int menuIndex;

    public EndScreen(PlayLevelScreen playLevelScreen) {
        this.playLevelScreen = playLevelScreen;
        initialize();
    }

    // loads a sprite from the Resources folder and centers it on (centerX, centerY)
    private Sprite makeSprite(String file, int size, int scale, int centerX, int centerY) {
        Sprite sprite = new Sprite(ImageLoader.loadSubImage(file, Colors.MAGENTA, 0, 0, size, size));
        sprite.setScale(scale);
        sprite.setLocation(centerX - size * scale / 2, centerY - size * scale / 2);
        return sprite;
    }

    @Override
    public void initialize() {
        skipMessage = new SpriteFont("Press E to Skip", 20, 575, "Arial", 20, Color.white);

        // same layout as the intro: the knight on the left, everyone else on the right
        knight = makeSprite("KnightSheet.png", 24, 5, 400, 302);
        king = makeSprite("Boss3.png", 24, 5, 650, 302);
        slime1 = makeSprite("Boss1.png", 24, 5, 710, 410);
        slime2 = makeSprite("Boss2.png", 24, 5, 590, 410);
        mage = makeSprite("Mage.png", 24, 5, 650, 302);
        archer = makeSprite("Archer.png", 24, 5, 600, 302);
        nomad = makeSprite("Nomad.png", 24, 5, 500, 250);
        arch = makeSprite("Archaeologist.png", 24, 5, 510, 350);

        // tiny houses and villagers seen far away through the cave entrance
        houses = new Sprite[] {
            makeSprite("House.png", 40, 1, 308, 118),
            makeSprite("House2.png", 40, 1, 498, 118),
        };
        String[] villagerFiles = { "Merchant.png", "OasisFisher.png", "Archaeologist.png", "Merchant.png" };
        villagers = new Sprite[villagerFiles.length];
        villagerBaseY = new int[villagerFiles.length];
        for (int i = 0; i < villagers.length; i++) {
            villagerBaseY[i] = 128;
            villagers[i] = makeSprite(villagerFiles[i], 24, 1, 342 + i * 36, villagerBaseY[i]);
        }

        // the cave's own tiles (see VolcanoTileset: 19 = flagstone floor, 20-22 = rock walls, 23 = fire crystals)
        VolcanoTileset volcano = new VolcanoTileset();
        floorTile = volcano.getSubImage(3, 1);
        wallTiles = new BufferedImage[] { volcano.getSubImage(3, 2), volcano.getSubImage(3, 3), volcano.getSubImage(3, 4) };
        crystalTile = volcano.getSubImage(3, 5);
        frame = 0;

        // which sprites are on screen for each line of LINES (same order)
        scenes = new Sprite[][] {
            { knight, king },                      // 0  groan
            { knight, king },                      // 1  grape jelly
            { knight },                            // 2  avenged
            { knight, slime1, slime2 },            // 3  the army falls apart
            { knight },                            // 4  villagers feel the shaking stop
            { knight },                            // 5  word spreads
            { knight },                            // 6  celebration
            { knight, mage },                      // 7  the mage arrives
            { knight, mage },                      // 8  memory
            { knight },                            // 9  concussion
            { knight },                            // 10 remembers
            { knight, nomad, arch },               // 11 nomad + archaeologist
            { knight },                            // 12 rebuilt
            { knight },                            // 13 hero again
            { knight },                            // 14 no name
            { knight },                            // 15 parents
            { knight },                            // 16 journey ends
            { knight, mage, archer, nomad, arch }, // 17 thanks for playing
        };

        spacePressTracker = 0;
        menuIndex = 0;
        cutsceneStarted = false;
        endFinished = false;
        // lock the keys until they are released, so the space press that closed King Slime's textbox doesn't skip anything
        keyLocker.lockKey(Key.SPACE);
        keyLocker.lockKey(Key.E);
        spacePressLocker.lockKey(Key.SPACE);

        // the cutscene borrows the level's map, player and textbox (like the intro does with its own copy)
        map = playLevelScreen.getMap();
        Player player = playLevelScreen.getPlayer();
        textbox = map.getTextbox();
        textbox.clear();

        endScript = new SimpleTextScript(LINES);
        endScript.setMap(map);
        endScript.setPlayer(player);
        endScript.initialize();
    }

    @Override
    public void update() {
        frame++;
        if (endFinished) {
            updateMenu();
            return;
        }

        if (Keyboard.isKeyUp(Key.SPACE)) {
            keyLocker.unlockKey(Key.SPACE);
            spacePressLocker.unlockKey(Key.SPACE);
        }
        if (Keyboard.isKeyUp(Key.E)) {
            keyLocker.unlockKey(Key.E);
        }

        // each space press moves the story on one scene (the textbox moves on to its next line at the same time)
        if (Keyboard.isKeyDown(Key.SPACE) && !spacePressLocker.isKeyLocked(Key.SPACE)) {
            spacePressTracker++;
            spacePressLocker.lockKey(Key.SPACE);
        }

        // E skips straight to the end
        if (Keyboard.isKeyDown(Key.E) && !keyLocker.isKeyLocked(Key.E)) {
            endScript.setIsActive(false);
            map.setActiveScript(null);
            finishCutscene();
            return;
        }

        if (!cutsceneStarted && Keyboard.isKeyUp(Key.SPACE)) {
            textbox.setInteractKey(Key.SPACE);
            map.setActiveScript(endScript);
            cutsceneStarted = true;
        }

        if (cutsceneStarted && endScript.isActive()) {
            if (textbox.isActive()) {
                textbox.update();
            }
            endScript.update();
        }

        if (cutsceneStarted && !endScript.isActive() && !textbox.isActive()) {
            finishCutscene();
        }
    }

    // the story is over: close the textbox and bring up the continue / exit menu
    private void finishCutscene() {
        endFinished = true;
        textbox.clear();
        textbox.setIsActive(false);
        spacePressTracker = LINES.length - 1;   // keeps the last scene on screen behind the menu
        // lock the keys so one that is still held down can't pick an option right away
        for (Key key : MENU_KEYS) {
            menuKeyLocker.lockKey(key);
        }
    }

    private void updateMenu() {
        // keys unlock once released, so each press only counts once
        for (Key key : MENU_KEYS) {
            if (Keyboard.isKeyUp(key)) {
                menuKeyLocker.unlockKey(key);
            }
        }

        if (pressedOnce(Key.UP) || pressedOnce(Key.W)) {
            menuIndex = (menuIndex + OPTIONS.length - 1) % OPTIONS.length;
        } else if (pressedOnce(Key.DOWN) || pressedOnce(Key.S)) {
            menuIndex = (menuIndex + 1) % OPTIONS.length;
        } else if (pressedOnce(Key.ENTER) || pressedOnce(Key.SPACE)) {
            if (menuIndex == 0) {
                playLevelScreen.endFinalCutscene();
            } else {
                playLevelScreen.goBackToMenu();
            }
        }
    }

    // true the first frame a key is pressed (then locked until it's released)
    private boolean pressedOnce(Key key) {
        if (Keyboard.isKeyDown(key) && !menuKeyLocker.isKeyLocked(key)) {
            menuKeyLocker.lockKey(key);
            return true;
        }
        return false;
    }

    public void draw(GraphicsHandler graphicsHandler) {
        int width = ScreenManager.getScreenWidth();
        int height = ScreenManager.getScreenHeight();

        drawCave(graphicsHandler, width, height);
        drawCaveEntrance(graphicsHandler);

        int scene = Math.min(spacePressTracker, scenes.length - 1);
        for (Sprite sprite : scenes[scene]) {
            sprite.draw(graphicsHandler);
        }

        if (endFinished) {
            drawMenu(graphicsHandler, width);
            return;
        }

        skipMessage.draw(graphicsHandler);
        if (textbox.isActive()) {
            textbox.draw(graphicsHandler);
        }
    }

    // the inside of the cave: rock walls along the top, bottom and sides, flagstone floor, a few fire crystals
    private void drawCave(GraphicsHandler graphicsHandler, int width, int height) {
        graphicsHandler.drawFilledRectangle(0, 0, width, height, new Color(30, 24, 28));
        int cols = width / TILE + 1;
        int rows = height / TILE + 1;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                boolean wall = row <= 2 || row >= rows - 1 || col == 0 || col >= cols - 1;
                BufferedImage tile;
                if (wall) {
                    // same rock / magma vein / lavafall pattern as the top wall of cave_map.txt, shifted each row
                    int wallType = WALL_PATTERN[(col + row * 3) % WALL_PATTERN.length];
                    // the thick top wall is mostly plain rock, so the lavafalls (22) only show on the outer row like in the real map
                    if (wallType == 22 && row > 0 && row < rows - 1 && col > 0 && col < cols - 1) {
                        wallType = 20;
                    }
                    tile = wallTiles[wallType - 20];
                } else {
                    tile = floorTile;
                }
                graphicsHandler.drawImage(tile, col * TILE, row * TILE, TILE, TILE);
            }
        }
        // fire crystals on the floor, like the ones scattered through the cave map
        int[][] crystals = { {2, 4}, {14, 5}, {3, 9}, {13, 8}, {7, 10} };
        for (int[] c : crystals) {
            graphicsHandler.drawImage(floorTile, c[0] * TILE, c[1] * TILE, TILE, TILE);
            graphicsHandler.drawImage(crystalTile, c[0] * TILE, c[1] * TILE, TILE, TILE);
        }
    }

    // an arch in the top wall that looks out over the kingdom at sunset, with the villagers far away
    private void drawCaveEntrance(GraphicsHandler graphicsHandler) {
        Graphics2D g = graphicsHandler.getGraphics();
        Area arch = new Area(new Ellipse2D.Float(WINDOW_X, WINDOW_Y, WINDOW_W, WINDOW_H));
        arch.add(new Area(new Rectangle(WINDOW_X, WINDOW_Y + WINDOW_H / 2, WINDOW_W, WINDOW_H / 2)));

        Shape oldClip = g.getClip();
        g.setClip(arch);
        graphicsHandler.drawFilledRectangle(WINDOW_X, WINDOW_Y, WINDOW_W, WINDOW_H, new Color(95, 70, 150));
        graphicsHandler.drawFilledRectangle(WINDOW_X, 62, WINDOW_W, 40, new Color(200, 100, 110));
        graphicsHandler.drawFilledRectangle(WINDOW_X, 102, WINDOW_W, 50, new Color(235, 125, 80));
        g.setColor(new Color(255, 220, 120));
        g.fillOval(350, 92, 40, 40);
        g.setColor(new Color(60, 150, 90));
        g.fillOval(WINDOW_X - 30, 118, 300, 100);
        g.setColor(new Color(100, 190, 90));
        g.fillOval(WINDOW_X + 20, 126, 200, 80);

        for (Sprite house : houses) {
            house.draw(graphicsHandler);
        }
        boolean cheering = false;
        int scene = Math.min(spacePressTracker, scenes.length - 1);
        for (int cheerLine : CHEER_LINES) {
            if (!endFinished && scene == cheerLine) {
                cheering = true;
            }
        }
        for (int i = 0; i < villagers.length; i++) {
            // cheering villagers hop up and down, each a little out of step with the others
            int hop = cheering ? (int) Math.abs(Math.sin((frame + i * 11) / 7.0) * 12) : 0;
            villagers[i].setLocation(villagers[i].getX(), villagerBaseY[i] - 12 - hop);
            villagers[i].draw(graphicsHandler);
        }
        g.setClip(oldClip);

        // rock frame around the arch
        Stroke oldStroke = g.getStroke();
        g.setColor(new Color(20, 14, 18));
        g.setStroke(new BasicStroke(8));
        g.draw(arch);
        g.setStroke(oldStroke);
    }

    private void drawMenu(GraphicsHandler graphicsHandler, int width) {
        graphicsHandler.drawFilledRectangleWithBorder(200, 15, 400, 170, new Color(30, 20, 40), new Color(250, 230, 90), 4);
        drawCentered(graphicsHandler, "THE END", new Font("Arial", Font.BOLD, 52), width, 85, Color.white);

        Font optionFont = new Font("Arial", Font.BOLD, 26);
        for (int i = 0; i < OPTIONS.length; i++) {
            boolean selected = i == menuIndex;
            String label = selected ? "> " + OPTIONS[i] + " <" : OPTIONS[i];
            drawCentered(graphicsHandler, label, optionFont, width, 135 + i * 38,
                    selected ? new Color(250, 230, 90) : new Color(200, 200, 200));
        }
    }

    // draws text horizontally centered, with its baseline at y
    private void drawCentered(GraphicsHandler graphicsHandler, String text, Font font, int width, int y, Color color) {
        int textWidth = graphicsHandler.getGraphics().getFontMetrics(font).stringWidth(text);
        graphicsHandler.drawStringWithOutline(text, (width - textWidth) / 2, y, font, color, Color.black, 2f);
    }
}