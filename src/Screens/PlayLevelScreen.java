package Screens;

import Battle.Bite;
import Battle.Brace;
import Battle.CureWounds;
import Battle.Growl;
import Battle.Hawkeye;
import Battle.Haymaker;
import Battle.HighJumpKick;
import Battle.Honeycomb;
import Battle.LockIn;
import Battle.Move;
import Battle.OmniChant;
import Battle.Roar;
import Battle.SacredFlame;
import Battle.Scratch;
import Battle.Slash;
import Battle.Slimeball;
import Battle.Taunt;
import Battle.VampBite;
import Battle.VigorUp;
import Battle.Worldfire;
import Battle.electricBite;
import Engine.GraphicsHandler;
import Engine.Screen;
import EnhancedMapTiles.Rflower;
import Game.GameState;
import Game.ScreenCoordinator;
import GameObject.Rectangle;
import Level.*;
import Maps.CaveMap;
import Maps.PyramidMap;
import Maps.RockyPathMap;
import Maps.SecondMap;
import Maps.ThirdMap;
import Music.MusicPlayer;
import NPCs.RoamingEnemy;
import Players.Knight;
import Utils.Direction;
import Utils.Point;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Random;

public class PlayLevelScreen extends Screen implements GameListener {
    protected ScreenCoordinator screenCoordinator;
    protected Map map;
    protected Player player;
    protected PlayLevelScreenState playLevelScreenState;
    protected WinScreen winScreen;
    protected SwapMovesScreen swapMovesScreen;
    protected FlagManager flagManager;
    protected EncounterScreen encounterScreen;
    protected String[] monsterNameStrings;
    protected java.util.Random random;
    protected Utils.Point lastTile;
    protected ArrayList<Rflower> flowers;
    protected BossScreen sparkWolfScreen, clawBearScreen, shadowBatScreen, slimeBossScreen,slimeBossScreen2,slimeBossScreen3,mageBossScreen, rockyPathMiniBossScreen;
    protected int boss1hp = 150;
    protected int boss1attack = 15;
    protected int boss1exp = 60;
    protected int boss2hp = 230;
    protected int boss2attack = 22;
    protected int boss2exp = 100;
    protected int boss3hp = 300;
    protected int boss3attack = 30;
    protected int boss3exp = 150;
    protected int boss4hp = 400;
    protected int boss4attack = 35;
    protected int boss4exp = 200;
    // desert fights
    protected BossScreen sandScorpionScreen, desertCobraScreen, magmaGolemScreen, emberHawkScreen;
    protected BossScreen[] randomBosses;
    protected BossScreen currentFight;
    protected RoamingEnemy currentRoamingEnemy;
    protected int enemyCooldown = 0;
    protected int roamingEnemiesDefeated = 0;
    public static final int ROAMING_KILLS_NEEDED = 3;
    // the imp's script sets the "impRaceRunning" flag to start the race; this screen runs the timer and checks the finish line
    public static final int IMP_ID = 10;
    public static final int RACE_TIME_SECONDS = 12;
    protected boolean raceActive = false;
    protected int raceFramesLeft = 0;
    private static final int RACE_FINISH_ROW = 26;
    private static final int RACE_FINISH_START_X = 1;
    private static final int RACE_FINISH_END_X = 4;
    private static final int RACE_START_X = 36;
    private static final int RACE_START_Y = 3;
    private static final int IMP_FINISH_X = 5;
    private static final int IMP_FINISH_Y = 27;
    private String lastMiniBossDebug = "";
    private BossScreen secondMapMiniBossScreen;
    private boolean miniBossSecondMapDefeated = false;
    private BossScreen thirdMapMiniBossScreen;

    // each map is only built once and then reused, so going back to a map keeps its state
    // (flowers already touched, items already picked up, boulders already cleared, etc.)
    protected RockyPathMap rockyPathMap;
    protected SecondMap secondMap;
    protected PyramidMap pyramidMap;
    protected ThirdMap thirdMap;
    protected CaveMap caveMap;
    // true once the cave gate in the volcano map has been swapped to its open tiles
    protected boolean caveGateOpen;
    // true while the "gate is sealed" message has been shown for the current approach, so it doesn't re-trigger every frame
    protected boolean caveGateHintShown;
    protected boolean pyramidHintShown;
    // the skull-and-bones tiles in second_map.txt (the 8s), as {x, y}
    protected static final int[][] BONE_SPOTS = { {1, 8}, {5, 9}, {11, 10}, {9, 25}, {15, 28}, {31, 26} };
    // like lastTile, but for the knight's feet
    protected Point lastFeetTile = new Point(-1, -1);
    protected BossScreen[] desertBosses;
    // which boss the current/last boss fight is against (1 = slime on the rocky path, 2 = octopus in the desert)
    protected int currentBoss;

    // ending cutscene (EndScreen) that plays after King Slime, the last boss on map 3
    protected EndScreen endScreen;

    public PlayLevelScreen(ScreenCoordinator screenCoordinator) {
        this.screenCoordinator = screenCoordinator;
    }

    public Map getMap() {
        return map;
    }

    @Override
    public void initialize() {
        // setup state
        flagManager = new FlagManager();
        flagManager.addFlag("hasLostBall", false);
        flagManager.addFlag("hasTalkedToWalrus", false);
        flagManager.addFlag("hasTalkedToDinosaur", false);
        flagManager.addFlag("hasFoundBall", false);
        flagManager.addFlag("hasBeatenBoss1", false);
        flagManager.addFlag("hasBeatenBoss2", false);
        flagManager.addFlag("hasBeatenBoss3", false);
        flagManager.addFlag("archerQuestStarted", false);
        flagManager.addFlag("hasGift", false);
        flagManager.addFlag("archerQuestComplete", false);
        flagManager.addFlag("fishermanQuestStarted", false);
        flagManager.addFlag("hasGem", false);
        flagManager.addFlag("fishermanQuestComplete", false);
        flagManager.addFlag("move1Unlocked", false);
        flagManager.addFlag("move2Unlocked", false);
        flagManager.addFlag("move3Unlocked", false);
        flagManager.addFlag("move4Unlocked", false);
        flagManager.addFlag("move5Unlocked", false);
        flagManager.addFlag("move6Unlocked", false);
        flagManager.addFlag("move7Unlocked", false);
        flagManager.addFlag("move8Unlocked", false);
        flagManager.addFlag("omniChantUnlocked", false);
        flagManager.addFlag("killQuestStarted", false);
        flagManager.addFlag("killQuestReady", false);
        flagManager.addFlag("killQuestComplete", false);
        flagManager.addFlag("miniBossRockyPathDefeated", false);
        flagManager.addFlag("miniBossSecondMapDefeated", false);
        flagManager.addFlag("miniBossThirdMapDefeated", false);
        roamingEnemiesDefeated = 0;

        // mage boss: MageBossUnlocked is set once all 9 moves are collected, the Mage's script sets mageFightRequested to start the fight
        flagManager.addFlag("MageBossUnlocked", false);
        flagManager.addFlag("mageFightRequested", false);
        flagManager.addFlag("hasBeatenMage", false);
        flagManager.addFlag("mageWinPending", false);
        flagManager.addFlag("finalCutscenePending", false);   // set when King Slime falls, starts the final cutscene once his textbox closes
        flagManager.addFlag("finalCutscenePlayed", false);

        flagManager.addFlag("impRaceStarted", false);  // the imp has explained the race at least once
        flagManager.addFlag("impRaceRunning", false);   // set by the imp's script to start the timer
        flagManager.addFlag("impRaceWon", false);
        raceActive = false;

        // define/setup map
        rockyPathMap = new RockyPathMap();
        secondMap = null;
        pyramidMap = null;
        thirdMap = null;
        caveMap = null;
        caveGateOpen = false;
        caveGateHintShown = false;
        pyramidHintShown = false;
        map = rockyPathMap;
        map.setFlagManager(flagManager);
        playMapMusic();
        flowers = new ArrayList<>();
        for(EnhancedMapTile tile: map.getEnhancedMapTiles()){
            if(tile instanceof Rflower){
                flowers.add((Rflower) tile);
            }
        }

        // setup player
        player = new Knight(map.getPlayerStartPosition().x, map.getPlayerStartPosition().y);
        player.setMap(map);
        playLevelScreenState = PlayLevelScreenState.RUNNING;
        player.setFacingDirection(Direction.LEFT);

        map.setPlayer(player);

        // let pieces of map know which button to listen for as the "interact" button
        map.getTextbox().setInteractKey(player.getInteractKey());

        // add this screen as a "game listener" so other areas of the game that don't normally have direct access to it (such as scripts) can "signal" to have it do something
        // this is used in the "onWin" method -- a script signals to this class that the game has been won by calling its "onWin" method
        map.addListener(this);

        // preloads all scripts ahead of time rather than loading them dynamically
        // both are supported, however preloading is recommended
        map.preloadScripts();

        winScreen = new WinScreen(this);
        encounterScreen = new EncounterScreen(this, new Move[] {
                new Roar(), new Bite(), new electricBite(), new Scratch()
        });

        if (player.getLevel() < 4) {
            boss1hp += boss1hp / 2;
            boss1attack += boss1attack / 2;
            boss1exp += boss1exp * 2;
        }

        if (player.getLevel() < 7) {
            boss2hp += boss2hp / 2;
            boss2attack += boss2attack / 2;
            boss2exp += boss2exp * 2;
        }
         if (player.getLevel() < 12) {
            boss3hp += boss3hp / 3;
            boss3attack += boss3attack / 3;
            boss3exp += boss3exp * 3;
        }

        if (player.getLevel() < 18) {
            boss4hp += boss4hp / 3;
            boss4attack += boss4attack / 3;
            boss4exp += boss4exp * 2;
        }

        sparkWolfScreen = new BossScreen(this, "Spark Wolf", "SparkWolf.png", new Move[] {new electricBite(), new Bite(), new Roar(), new Scratch()}, 90, 9, 30);
        clawBearScreen = new BossScreen(this, "Claw Bear", "ClawBear.png", new Move[] {new Honeycomb(), new Roar(), new Growl(), new Scratch()}, 120, 8, 35);
        shadowBatScreen = new BossScreen(this, "ShadowBat", "ShadowBat.png", new Move[] {new VampBite(), new Roar(), new Bite(), new Scratch()}, 80, 10, 30);
        slimeBossScreen = new BossScreen(this, "Slimeboss", "Boss1.png", new Move[] {new Slimeball(), new Growl(), new VampBite(), new Scratch()}, boss1hp, boss1attack, boss1exp);
        slimeBossScreen2 = new BossScreen(this, "Raging Slime", "Boss2.png", new Move[] {new Haymaker(), new Roar(), new VampBite(), new Slimeball()}, boss2hp, boss2attack, boss2exp);
        mageBossScreen = new BossScreen(this, "Mage", "Mage.png", new Move[] {new Worldfire(), new Haymaker(), new OmniChant(), new VampBite()}, boss4hp, boss4attack, boss4exp);
        // final boss: moves from the earlier bosses (Slimeball from Boss1, Haymaker from Boss2) + CureWounds,
        // and OmniChant as the placeholder for the new move (swap in the real one when it's made)
        slimeBossScreen3 = new BossScreen(this, "King Slime", "Boss3.png", new Move[] {new Slimeball(), new Haymaker(), new OmniChant(), new CureWounds()}, boss3hp, boss3attack, boss3exp);
        sandScorpionScreen = new BossScreen(this, "Sand Scorpion", "SandScorpion.png", new Move[] {new Scratch(), new electricBite(), new Bite(), new Brace()}, 130, 13, 100);
        desertCobraScreen = new BossScreen(this, "Desert Cobra", "DesertCobra.png", new Move[] {new Growl(), new VigorUp(), new Slash(), new Taunt()}, 175, 18, 140);
        magmaGolemScreen = new BossScreen(this, "Magma Golem", "MagmaGolem.png", new Move[] {new SacredFlame(), new VampBite(), new VigorUp(), new Haymaker()}, 300, 25, 225);
        emberHawkScreen = new BossScreen(this, "Ember Hawk", "EmberHawk.png", new Move[] {new SacredFlame(), new Growl(), new Hawkeye(), new Slash()}, 250, 20, 175);
        rockyPathMiniBossScreen = new BossScreen(this, "Stone Guardian", "StoneGuardian.png", new Move[] {new Haymaker(), new Brace(), new Scratch(), new Roar()}, 180, 16, 150);
        secondMapMiniBossScreen = new BossScreen(this, "Desert Guardian", "DesertGuardian.png", new Move[] {new Haymaker(), new Brace(), new Bite(), new Scratch()}, 180, 16, 150);
        thirdMapMiniBossScreen = new BossScreen(this, "Third Map Guardian", "LavaGuardian.png", new Move[] {new Haymaker(), new Brace(), new Bite(), new Scratch()}, 200, 20, 200);
        randomBosses = new BossScreen[] { sparkWolfScreen, clawBearScreen, shadowBatScreen };
        desertBosses = new BossScreen[] { sandScorpionScreen, desertCobraScreen };
        lastTile = map.getTileIndexByPosition(player.getX(), player.getY());
        random = new Random();
        monsterNameStrings = new String[] {"Monster x", "Monster y", "Monster z"};
        swapMovesScreen = new SwapMovesScreen(this);
    }

    public void update() {
        // based on screen state, perform specific actions
        switch (playLevelScreenState) {
            // if level is "running" update player and map to keep game logic for the platformer level going
            case RUNNING:
                player.update();
                if (playLevelScreenState == PlayLevelScreenState.RUNNING) {
                map.update(player);
                updateImpRace();
                countUnlockedMoves();   // sets MageBossUnlocked as soon as every move is collected, on any map
                checkForMageFight();
                checkForRockyPathMiniBoss();
                checkForSecondMapMiniBoss();
                checkForThirdMapMiniBoss();
                checkForRoamingEnemyContact();
            if (playLevelScreenState == PlayLevelScreenState.RUNNING) {
                encounterChance();
                checkForMapExit();
            }
}
                break;
            // if level has been completed, bring up level cleared screen
            case LEVEL_COMPLETED:
                winScreen.update();
                break;
            case ENCOUNTER:
                currentFight.update();
                break;
            // if a fight has been triggered, bring up the cutaway screen
            case CUTAWAY:
                //cutawayScreen.update();
                break;
            case SWAP_MOVES:
                swapMovesScreen.update();
                break;
            case FINAL_CUTSCENE:
                endScreen.update();
                break;
        }
    }

    private void checkForRoamingEnemyContact() {
    // don't start a fight in the middle of a conversation
    if (playLevelScreenState != PlayLevelScreenState.RUNNING) {
        return;
    }
    if (enemyCooldown > 0) {
        enemyCooldown--;
        return;
    }
    if (map.getTextbox().isActive()) {
        return;
    }
    for (NPC npc : map.getActiveNPCs()) {
        if (npc instanceof RoamingEnemy && npc.touching(player)) {
            currentRoamingEnemy = (RoamingEnemy) npc;
            currentBoss = 0;   // see the note below
            startBossFight(getBattleScreenFor(currentRoamingEnemy.getEnemyName()));
            MusicPlayer.playMusic("src/music/battle-music.wav");
            return;
        }
    }
    }

    // starts the Mage fight once his script has asked for it and his textbox has closed
    // also ends the game after the victory text if the Mage was just beaten
    private void checkForMageFight() {
        if (map.getTextbox().isActive()) {
            return;
        }
        if (flagManager.isFlagSet("mageFightRequested")) {
            flagManager.unsetFlag("mageFightRequested");
            currentBoss = 4;
            currentRoamingEnemy = null;
            startBossFight(mageBossScreen);
            MusicPlayer.playMusic("src/music/battle-music.wav");
        } else if (flagManager.isFlagSet("finalCutscenePending")) {
            flagManager.unsetFlag("finalCutscenePending");
            startFinalCutscene();
        } else if (flagManager.isFlagSet("mageWinPending")) {
            flagManager.unsetFlag("mageWinPending");
            onWin();
        }
    }

    private BossScreen getBattleScreenFor(String enemyName) {
    switch (enemyName) {
        case "Spark Wolf": return sparkWolfScreen;
        case "Claw Bear":  return clawBearScreen;
        case "Shadow Bat": return shadowBatScreen;
        case "Sand Scorpion": return sandScorpionScreen;
        case "Desert Cobra": return desertCobraScreen;
        case "Magma Golem": return magmaGolemScreen;
        case "Ember Hawk": return emberHawkScreen;
        default:           return sparkWolfScreen;
    }
    }

    @Override
    public void onWin() {
        // when this method is called within the game, it signals the game has been "won"
        playLevelScreenState = PlayLevelScreenState.LEVEL_COMPLETED;
    }

    @Override
    public void onFight() {
        // when this method is called within the game, it signals that a boss fight has been triggered
       BossScreen fightScreen;

        if(map == rockyPathMap){
            currentBoss = 1;
            fightScreen = slimeBossScreen;
        } else if(map == secondMap){
            currentBoss = 2;
            fightScreen = slimeBossScreen2;
        } else if(map == caveMap){
            currentBoss = 3;
            fightScreen = slimeBossScreen3;
        }
        else
            fightScreen = slimeBossScreen;  // default to the first boss if something goes wrong

        startBossFight(fightScreen);
        MusicPlayer.playMusic("src/music/battle-music.wav");
        // reset HP/menus so a rematch (after losing) starts fresh instead of reusing the last fight's state
        //cutawayScreen.initialize();
        //playLevelScreenState = PlayLevelScreenState.CUTAWAY;
    }

    public void draw(GraphicsHandler graphicsHandler) {
        // based on screen state, draw appropriate graphics
        switch (playLevelScreenState) {
            case RUNNING:
                map.draw(player, graphicsHandler);
                if (raceActive) {
                    drawImpRace(graphicsHandler);
                }
                break;
            case LEVEL_COMPLETED:
                winScreen.draw(graphicsHandler);
                break;
            case ENCOUNTER:
                currentFight.draw(graphicsHandler);
            break;
            case CUTAWAY:
                //cutawayScreen.draw(graphicsHandler);
                break;
            case SWAP_MOVES:
                swapMovesScreen.draw(graphicsHandler);
                break;
            case FINAL_CUTSCENE:
                endScreen.draw(graphicsHandler);
                break;
        }
    }

    public PlayLevelScreenState getPlayLevelScreenState() {
        return playLevelScreenState;
    }

    public void resetLevel() {
        initialize();
    }

    public void goBackToMenu() {
        screenCoordinator.setGameState(GameState.MENU);
    }

    // called by CutawayScreen when the Boss1 fight is over
    // winning clears the boulders at the end of the rocky path; losing sends the player back to the map start like a normal encounter
    public void returnFromBossFight(boolean playerLost) {
        if (!playerLost) {
            if (currentBoss == 1) {
                onBoss1Defeated();
            } else if (currentBoss == 2) {
                onBoss2Defeated();
            }else if (currentBoss == 3) {
                onBoss3Defeated();
            }else if (currentBoss == 4) {
                onMageDefeated();
            }else if (currentBoss == 5) {
                onRockyPathMiniBossDefeated();
            }else if (currentBoss == 6) {
                onSecondMapMiniBossDefeated();
            }else if (currentBoss == 7) {
                onThirdMapMiniBossDefeated();
            }
            
        }
        returnFromEncounter(playerLost);
    }

    public void onRockyPathMiniBossDefeated() {
        if (!flagManager.isFlagSet("miniBossRockyPathDefeated")) {

            flagManager.setFlag("miniBossRockyPathDefeated");

            map.getTextbox().addText("The Stone Guardian has been defeated!");
            map.getTextbox().addText("You have conquered the Rocky Path!");
            map.getTextbox().addText("You earned 150 EXP!");

            map.getTextbox().setIsActive(true);
            player.lock();
        }
    }

    private void onSecondMapMiniBossDefeated() {
        if (!flagManager.isFlagSet("miniBossSecondMapDefeated")) {

            flagManager.setFlag("miniBossSecondMapDefeated");

            map.getTextbox().addText("The Desert Guardian has been defeated!");
            map.getTextbox().addText("You have conquered the Second Map!");
            map.getTextbox().addText("You earned 150 EXP!");

            map.getTextbox().setIsActive(true);
            player.lock();
        }
    }

    private void onThirdMapMiniBossDefeated() {

        if (!flagManager.isFlagSet("miniBossThirdMapDefeated")) {

            flagManager.setFlag("miniBossThirdMapDefeated");

            map.getTextbox().addText("The Lava Guardian has been defeated!");
            map.getTextbox().addText("You have conquered the Third Map!");
            map.getTextbox().addText("You earned 200 EXP!");

            map.getTextbox().setIsActive(true);

            player.lock();
        }
    }

    public void endCutaway() {
        // returns control back to the map/player once the cutaway screen is dismissed
        playMapMusic();
        playLevelScreenState = PlayLevelScreenState.RUNNING;
    }

    // ---------------- map transitions ----------------

    // rocky path exit: bottom of the path, these tiles start as boulders in Rocky_path_map.txt
    private static final int ROCKY_EXIT_ROW = 39;
    private static final int ROCKY_EXIT_START_X = 27;
    private static final int ROCKY_EXIT_END_X = 29;
    // where the player lands on the rocky path when coming back from the desert (just above the exit)
    private static final int ROCKY_RETURN_X = 28;
    private static final int ROCKY_RETURN_Y = 37;

    // desert exit: the opening in the top wall of second_map.txt
    private static final int DESERT_EXIT_ROW = 0;
    private static final int DESERT_EXIT_START_X = 19;
    private static final int DESERT_EXIT_END_X = 20;
    // where the player lands in the desert when coming from the rocky path (just below the opening)
    private static final int DESERT_ARRIVAL_X = 19;
    private static final int DESERT_ARRIVAL_Y = 1;

    // desert exit past Boss2: these tiles start as boulders in the bottom wall of second_map.txt
    private static final int DESERT_BOSS_EXIT_ROW = 29;
    private static final int DESERT_BOSS_EXIT_START_X = 4;
    private static final int DESERT_BOSS_EXIT_END_X = 5;

    // where the player lands in the desert when coming back from the volcano map (just above the boss exit)
    private static final int DESERT_FROM_VOLCANO_X = 4;
    private static final int DESERT_FROM_VOLCANO_Y = 26;

    // volcano map exit: the opening in the top-right wall of third_map.txt, and where the player lands coming in (just below it)
    private static final int VOLCANO_EXIT_ROW = 0;
    private static final int VOLCANO_EXIT_START_X = 35;
    private static final int VOLCANO_EXIT_END_X = 36;
    private static final int VOLCANO_ARRIVAL_X = 35;
    private static final int VOLCANO_ARRIVAL_Y = 1;

    // the pyramid's doorway in the desert, and where the player lands when walking back out (just below it)
    private static final int PYRAMID_DOOR_X = 31;
    private static final int PYRAMID_DOOR_Y = 17;
    private static final int DESERT_FROM_PYRAMID_X = 31;
    private static final int DESERT_FROM_PYRAMID_Y = 19;

    // the doorway inside the pyramid (bottom wall of pyramid_map.txt), and where the player lands when walking in
    private static final int PYRAMID_INSIDE_DOOR_X = 9;
    private static final int PYRAMID_INSIDE_DOOR_Y = 13;
    private static final int PYRAMID_ARRIVAL_X = 9;
    private static final int PYRAMID_ARRIVAL_Y = 11;

    // the cave gate in the volcano map (third_map.txt): a 3 wide, 2 tall block of gate tiles (24-29 closed, 30-35 open)
    // the bottom row of the gate is row 19, and the player lands just below it (row 21) when walking back out of the cave
    private static final int VOLCANO_CAVE_GATE_START_X = 2;
    private static final int VOLCANO_CAVE_GATE_END_X = 4;
    private static final int VOLCANO_CAVE_GATE_TOP_ROW = 18;
    private static final int VOLCANO_CAVE_GATE_BOTTOM_ROW = 19;
    private static final int VOLCANO_FROM_CAVE_X = 3;
    private static final int VOLCANO_FROM_CAVE_Y = 21;
    // the gate opens once the player has unlocked this many moves
    public static final int CAVE_MOVES_REQUIRED = 5;

    // the exit of the cave (the opening in the bottom wall of cave_map.txt), and where the player lands when walking in
    private static final int CAVE_EXIT_ROW = 15;
    private static final int CAVE_EXIT_START_X = 9;
    private static final int CAVE_EXIT_END_X = 10;
    private static final int CAVE_ARRIVAL_X = 9;
    private static final int CAVE_ARRIVAL_Y = 13;

    // marks Boss1 as beaten and clears the boulders blocking the end of the path
    public void onBoss1Defeated() {
        if (!flagManager.isFlagSet("hasBeatenBoss1")) {
            flagManager.setFlag("hasBeatenBoss1");
            flagManager.setFlag("move5Unlocked");
            map.getTextbox().addText("As the slime disolves..."); 
            map.getTextbox().addText("The boulders blocking the path crumble away.");
            map.getTextbox().addText("You can now continue down the path.");
            map.getTextbox().addText("You also decide to keep the slime's remains.");
            map.getTextbox().addText("And you form them into a ball.");
            map.getTextbox().addText("You can now use " + new Slimeball().getName() + " as a new move in battle!");
            map.getTextbox().addText("Use 'E' to open the menu and equip it!");
            map.getTextbox().setIsActive(true);
            player.lock();
        }
        openRockyPathExit();
    }

    public void onBoss2Defeated() {
        if (!flagManager.isFlagSet("hasBeatenBoss2")) {
            flagManager.setFlag("hasBeatenBoss2");
            flagManager.setFlag("move6Unlocked");
            map.getTextbox().addText("The slime runs off...");
            map.getTextbox().addText("But dropped something as it fled.");
            map.getTextbox().addText("It was a huge sword!");
            map.getTextbox().addText("You feel that this will be very useful!");
            map.getTextbox().addText("You can now use " + new Haymaker().getName()
                    + " as a new move in battle!");
            map.getTextbox().addText("Use 'E' to open the menu and equip it!");
            map.getTextbox().setIsActive(true);
            player.lock();
            openDesertBossExit();
        }
    }
    public void onBoss3Defeated() {
        if (!flagManager.isFlagSet("hasBeatenBoss3")) {
            flagManager.setFlag("hasBeatenBoss3");
            flagManager.setFlag("omniChantUnlocked");
            map.getTextbox().addText("You feel a surge of power...");
            map.getTextbox().addText("The King slime's power flows into you!");
            map.getTextbox().addText("You can now use " + new OmniChant().getName()
                     + " as a new move in battle!");
            map.getTextbox().addText("Use 'E' to open the menu and equip it!");
            map.getTextbox().setIsActive(true);
            player.lock();
            // final cutscene plays as soon as the textbox above closes (see checkForMageFight)
            flagManager.setFlag("finalCutscenePending");
        }
    }

    // ---------------- final cutscene ----------------

    // brings up the ending cutscene (see EndScreen)
    private void startFinalCutscene() {
        flagManager.setFlag("finalCutscenePlayed");
        endScreen = new EndScreen(this);
        playLevelScreenState = PlayLevelScreenState.FINAL_CUTSCENE;
    }

    // called by EndScreen when the player picks "Continue Playing"
    public void endFinalCutscene() {
        endScreen = null;
        map.getTextbox().clear();
        map.getTextbox().setIsActive(false);
        map.getTextbox().setInteractKey(player.getInteractKey());
        player.unlock();
        playMapMusic();
        playLevelScreenState = PlayLevelScreenState.RUNNING;
    }

    // marks the Mage as beaten, shows the victory text, then (once the text closes) ends the game
    // the player keeps exploring afterwards (nothing ends the game anymore)
    public void onMageDefeated() {
        if (!flagManager.isFlagSet("hasBeatenMage")) {
            flagManager.setFlag("hasBeatenMage");
            map.getTextbox().addText("The Mage lowers his staff and smiles.");
            map.getTextbox().addText("\"You have truly mastered every technique.\"");
            map.getTextbox().addText("\"Go forth, hero. The land is safe in your hands.\"");
            map.getTextbox().setIsActive(true);
            player.lock();
        }
    }

    // swaps the exit boulders on the rocky path for dirt path tiles (safe to call more than once)
    private void openRockyPathExit() {
        for (int x = ROCKY_EXIT_START_X; x <= ROCKY_EXIT_END_X; x++) {
            Point location = rockyPathMap.getMapTile(x, ROCKY_EXIT_ROW).getLocation();
            // tile index 1 in RockyTileset is the dirt path (passable)
            MapTile pathTile = rockyPathMap.getTileset().getTile(1).build(location.x, location.y);
            rockyPathMap.setMapTile(x, ROCKY_EXIT_ROW, pathTile);
        }
    }

    // marks Boss2 as beaten and clears the boulders blocking the end of the desert path
    /*public void onBoss2Defeated() {
        if (!flagManager.isFlagSet("hasBeatenBoss2")) {
            flagManager.setFlag("hasBeatenBoss2");
        }
        openDesertBossExit();
    }
    */
    // swaps the boulders past Boss2 for dirt path tiles (safe to call more than once)
    private void openDesertBossExit() {
        if (secondMap == null) {
            return;
        }
        for (int x = DESERT_BOSS_EXIT_START_X; x <= DESERT_BOSS_EXIT_END_X; x++) {
            Point location = secondMap.getMapTile(x, DESERT_BOSS_EXIT_ROW).getLocation();
            // tile index 1 in DesertTileset is the dirt path (passable)
            MapTile pathTile = secondMap.getTileset().getTile(1).build(location.x, location.y);
            secondMap.setMapTile(x, DESERT_BOSS_EXIT_ROW, pathTile);
        }
    }

    // true when the player is pressed up against a one-tile doorway
    // (the knight's body is exactly one tile wide, so instead of having to squeeze fully into the doorway,
    // touching it while lined up with it is enough)
    // doorIsAbove = the doorway is above the player (walking up into it), otherwise it's below (walking down into it)
    private boolean isTouchingDoorway(int doorTileX, int doorTileY, boolean doorIsAbove) {
        int tileSize = map.getTileset().getScaledSpriteWidth();
        float doorLeft = doorTileX * tileSize;
        float doorTop = doorTileY * tileSize;
        Rectangle body = player.getBounds();
        float centerX = (body.getX1() + body.getX2()) / 2f;
        boolean linedUp = centerX >= doorLeft + 8 && centerX <= doorLeft + tileSize - 8;
        if (!linedUp) {
            return false;
        }
        if (doorIsAbove) {
            return body.getY1() <= doorTop + tileSize + 2;
        } else {
            return body.getY2() >= doorTop - 2;
        }
    }

    // checks every frame whether the player is standing in a map's exit, and if so moves them to the connected map
    private void checkForMapExit() {
        Point currentTile = map.getTileIndexByPosition(player.getX(), player.getY());

        if (map == rockyPathMap) {
            // exit only works once Boss1 is beaten (before that it's blocked by boulders anyway)
            // row 38 also counts so the player doesn't have to squeeze fully into the bottom row
            if (flagManager.isFlagSet("hasBeatenBoss1")
                    && currentTile.y >= ROCKY_EXIT_ROW - 1
                    && currentTile.x >= ROCKY_EXIT_START_X && currentTile.x <= ROCKY_EXIT_END_X) {
                if (secondMap == null) {
                    secondMap = new SecondMap();
                }
                loadMap(secondMap, DESERT_ARRIVAL_X, DESERT_ARRIVAL_Y, Direction.DOWN);
            }
        } else if (map == secondMap) {
            boolean touchingPyramidDoor = isTouchingDoorway(PYRAMID_DOOR_X, PYRAMID_DOOR_Y, true);
            if (!touchingPyramidDoor) {
                pyramidHintShown = false;
            }

            // walking back up through the opening in the top wall returns to the rocky path
            if (currentTile.y <= DESERT_EXIT_ROW
                    && currentTile.x >= DESERT_EXIT_START_X && currentTile.x <= DESERT_EXIT_END_X) {
                loadMap(rockyPathMap, ROCKY_RETURN_X, ROCKY_RETURN_Y, Direction.UP);
            }
            // walking up into the pyramid's doorway goes inside
            else if (touchingPyramidDoor) {
                if (flagManager.isFlagSet("fishermanQuestStarted")) {
                    if (pyramidMap == null) {
                        pyramidMap = new PyramidMap();
                    }
                    pyramidMap.resetRocksIfPuzzleIncomplete();
                    loadMap(pyramidMap, PYRAMID_ARRIVAL_X, PYRAMID_ARRIVAL_Y, Direction.UP);
                } else if (!pyramidHintShown && !map.getTextbox().isActive()) {
                    pyramidHintShown = true;
                    map.getTextbox().addText("The pyramid door is sealed.");
                    map.getTextbox().addText("Maybe someone in the desert knows how to open it.");
                    map.getTextbox().setIsActive(true);
                    player.lock();
                }
            }
            // once Boss2 is beaten, walking down through the opened exit below it goes to the volcano map
            // (row 28 also counts so the player doesn't have to squeeze fully into the bottom row)
            else if (flagManager.isFlagSet("hasBeatenBoss2")
                    && currentTile.y >= DESERT_BOSS_EXIT_ROW - 1
                    && currentTile.x >= DESERT_BOSS_EXIT_START_X && currentTile.x <= DESERT_BOSS_EXIT_END_X) {
                if (thirdMap == null) {
                    thirdMap = new ThirdMap();
                }
                loadMap(thirdMap, VOLCANO_ARRIVAL_X, VOLCANO_ARRIVAL_Y, Direction.DOWN);
            }
        } else if (map == thirdMap) {
            // walking back up through the opening in the top-right wall returns to the desert, just above the boss exit
            if (currentTile.y <= VOLCANO_EXIT_ROW
                    && currentTile.x >= VOLCANO_EXIT_START_X && currentTile.x <= VOLCANO_EXIT_END_X) {
                loadMap(secondMap, DESERT_FROM_VOLCANO_X, DESERT_FROM_VOLCANO_Y, Direction.UP);
            }
            // the cave gate opens once enough moves are unlocked, and walking up into it goes inside
            else {
                updateCaveGate();
                checkCaveGate();
            }
        } else if (map == caveMap) {
            // walking down through the opening in the bottom wall returns to the volcano, just below the gate
            if (currentTile.y >= CAVE_EXIT_ROW
                    && currentTile.x >= CAVE_EXIT_START_X && currentTile.x <= CAVE_EXIT_END_X) {
                loadMap(thirdMap, VOLCANO_FROM_CAVE_X, VOLCANO_FROM_CAVE_Y, Direction.DOWN);
            }
        } else if (map == pyramidMap) {
            // walking down into the doorway in the bottom wall goes back out to the desert, just below the pyramid
            if (isTouchingDoorway(PYRAMID_INSIDE_DOOR_X, PYRAMID_INSIDE_DOOR_Y, false)) {
                loadMap(secondMap, DESERT_FROM_PYRAMID_X, DESERT_FROM_PYRAMID_Y, Direction.DOWN);
            }
        }
    }

    // how many of the player's moves have been unlocked so far (the moves that start unlocked don't count)
    public int countUnlockedMoves() {
        String[] moveFlags = {
                "move1Unlocked", "move2Unlocked", "move3Unlocked",
                "move4Unlocked", "move5Unlocked", "move6Unlocked",
                "move7Unlocked", "move8Unlocked", "omniChantUnlocked"
        };

        int count = 0;

        for (String flag : moveFlags) {
            if (flagManager.isFlagSet(flag)) {
                count++;
            }
        }

        if (count == 9) {
            flagManager.setFlag("MageBossUnlocked");
        }

        return count;
    }

    // swaps the closed gate tiles (24-29) in the volcano for the open gate tiles (30-35) once enough moves are unlocked
    // (safe to call more than once)
    private void updateCaveGate() {
        if (caveGateOpen || thirdMap == null || countUnlockedMoves() < CAVE_MOVES_REQUIRED) {
            return;
        }
        for (int y = VOLCANO_CAVE_GATE_TOP_ROW; y <= VOLCANO_CAVE_GATE_BOTTOM_ROW; y++) {
            for (int x = VOLCANO_CAVE_GATE_START_X; x <= VOLCANO_CAVE_GATE_END_X; x++) {
                Point location = thirdMap.getMapTile(x, y).getLocation();
                // each open gate tile sits 6 indexes after its closed version in VolcanoTileset
                int openTileIndex = thirdMap.getMapTile(x, y).getTileIndex() + 6;
                thirdMap.setMapTile(x, y, thirdMap.getTileset().getTile(openTileIndex).build(location.x, location.y));
            }
        }
        caveGateOpen = true;
    }

    // true when the player is standing below the gate and lined up with it (touching it, like the pyramid doorway)
    private boolean isTouchingCaveGate() {
        int tileSize = map.getTileset().getScaledSpriteWidth();
        float gateLeft = VOLCANO_CAVE_GATE_START_X * tileSize;
        float gateRight = (VOLCANO_CAVE_GATE_END_X + 1) * tileSize;
        float gateBottom = (VOLCANO_CAVE_GATE_BOTTOM_ROW + 1) * tileSize;
        Rectangle body = player.getBounds();
        float centerX = (body.getX1() + body.getX2()) / 2f;
        // has to be below the gate, otherwise standing on the ground north of it would count too
        return centerX >= gateLeft + 8 && centerX <= gateRight - 8
                && body.getY1() >= gateBottom - tileSize && body.getY1() <= gateBottom + 2;
    }

    // walking up into the gate: goes into the cave if it's open, otherwise explains why it's shut
    private void checkCaveGate() {
        if (!isTouchingCaveGate()) {
            caveGateHintShown = false;
            return;
        }
        if (caveGateOpen) {
            if (caveMap == null) {
                caveMap = new CaveMap();
            }
            loadMap(caveMap, CAVE_ARRIVAL_X, CAVE_ARRIVAL_Y, Direction.UP);
        } else if (!caveGateHintShown && !map.getTextbox().isActive()) {
            caveGateHintShown = true;
            map.getTextbox().addText("The cave gate is sealed shut.");
            map.getTextbox().addText("It looks like it will open once you have unlocked " + CAVE_MOVES_REQUIRED + " moves.");
            map.getTextbox().addText("Moves unlocked: " + countUnlockedMoves() + "/" + CAVE_MOVES_REQUIRED);
            map.getTextbox().setIsActive(true);
            player.lock();
        }
    }

    // swaps in another map and places the player on the given tile, keeping flags and player state
    // the arrival tile must be OUTSIDE that map's exit area, otherwise the player would bounce straight back
    public void loadMap(Map newMap, int tileX, int tileY, Direction facing) {
        boolean firstVisit = newMap.getPlayer() == null;

        map = newMap;
        map.setFlagManager(flagManager);

        player.setMap(map);
        Point arrival = map.getMapTile(tileX, tileY).getLocation();
        player.setLocation(arrival.x, arrival.y);
        player.setFacingDirection(facing);
        map.setPlayer(player);

        // only hook up listeners/scripts the first time a map is used, otherwise they'd be added twice
        // and things like onFight() would fire twice
        if (firstVisit) {
            map.getTextbox().setInteractKey(player.getInteractKey());
            map.addListener(this);
            map.preloadScripts();
        }

        if (map == rockyPathMap && flagManager.isFlagSet("hasBeatenBoss1")) {
            openRockyPathExit();
        }
        if (map == secondMap && flagManager.isFlagSet("hasBeatenBoss2")) {
            openDesertBossExit();
        }
        if (map == thirdMap) {
            updateCaveGate();
        }

        flowers.clear();
        for (EnhancedMapTile tile : map.getEnhancedMapTiles()) {
            if (tile instanceof Rflower) {
                flowers.add((Rflower) tile);
            }
        }
        lastTile = map.getTileIndexByPosition(player.getX(), player.getY());

        // Change background music based on the map
        playMapMusic();
    }

    @Override
    public void onSwapMoves() {
        swapMovesScreen.initialize();
        playLevelScreenState = PlayLevelScreenState.SWAP_MOVES;
    }

    public void endSwapMoves() {
        playLevelScreenState = PlayLevelScreenState.RUNNING;
        player.openMenu();
    }

    public Move[] getEquippedMoves() {
        return player.getEquippedMoves();
    }

    public Player getPlayer(){
        return player;
    }
    public Move[] getAvailableMoves() {
        return player.getAvailableMoves();
    }

    public boolean isMoveUnlocked(Move move) {
        if (move instanceof Hawkeye) {
            return flagManager.isFlagSet("move1Unlocked");
        }
        if (move instanceof Brace) {
            return flagManager.isFlagSet("move2Unlocked");
        }
        if (move instanceof Taunt) {
            return flagManager.isFlagSet("move3Unlocked");
        }
        if (move instanceof SacredFlame) {
            return flagManager.isFlagSet("move4Unlocked");
        }
        if (move instanceof Slimeball) {
            return flagManager.isFlagSet("move5Unlocked");
        }
        if (move instanceof Haymaker) {
            return flagManager.isFlagSet("move6Unlocked");
        }
        if (move instanceof HighJumpKick) {
            return flagManager.isFlagSet("move7Unlocked");
        }
        if (move instanceof LockIn) {
            return flagManager.isFlagSet("move8Unlocked");
        }
        if (move instanceof OmniChant) {
            return flagManager.isFlagSet("omniChantUnlocked");
        }
        
        return true;
    }

    public void equipMove(int moveIndex, Move move) {
        if (!isMoveUnlocked(move)) {
            throw new IllegalArgumentException("Move must be unlocked before it can be equipped.");
        }
        player.equipMove(moveIndex, move);
    }

    public void swapEquippedMoves(int firstMoveIndex, int secondMoveIndex) {
        player.swapEquippedMoves(firstMoveIndex, secondMoveIndex);
    }

    // This enum represents the different states this screen can be in
    private enum PlayLevelScreenState {
        RUNNING, LEVEL_COMPLETED, ENCOUNTER, CUTAWAY, SWAP_MOVES, FINAL_CUTSCENE
    }

    public void returnFromEncounter(boolean playerLost){
        if (playerLost) {
            Point startPosition = map.getPlayerStartPosition();
            player.setLocation(startPosition.x, startPosition.y);
            player.setFacingDirection(Direction.DOWN);
            lastTile = map.getTileIndexByPosition(player.getX(), player.getY());
        }
        if (currentRoamingEnemy != null) {
            if (!playerLost) {
            currentRoamingEnemy.setMapEntityStatus(MapEntityStatus.REMOVED);
            onRoamingEnemyDefeated();
            }
            currentRoamingEnemy = null;
        }
enemyCooldown = 60;
        playMapMusic();
        playLevelScreenState = PlayLevelScreenState.RUNNING;

    }
        // counts a roaming enemy kill toward the Mage's quest and tells the player their progress
    private void onRoamingEnemyDefeated() {
        roamingEnemiesDefeated++;
        if (roamingEnemiesDefeated == ROAMING_KILLS_NEEDED) {
            flagManager.setFlag("killQuestReady");
        }
        if (!flagManager.isFlagSet("killQuestStarted") || flagManager.isFlagSet("killQuestComplete")) {
            return;   // only show progress while the quest is active
        }
        if (roamingEnemiesDefeated < ROAMING_KILLS_NEEDED) {
            map.getTextbox().addText("Roaming enemies defeated: " + roamingEnemiesDefeated + "/" + ROAMING_KILLS_NEEDED);
        } else {
            map.getTextbox().addText("Roaming enemies defeated: " + ROAMING_KILLS_NEEDED + "/" + ROAMING_KILLS_NEEDED + "!");
            map.getTextbox().addText("Go back and tell the Mage!");
        }
        map.getTextbox().setIsActive(true);
        player.lock();
    }
    public void startBossFight(BossScreen boss) {
    currentFight = boss;
    currentFight.startFight();
    playLevelScreenState = PlayLevelScreenState.ENCOUNTER;
    }
    public void encounterChance(){
        //essentially this chunk checks if the spot the player is now is different from the last time lastTile was saved
        if (playLevelScreenState != PlayLevelScreenState.RUNNING) {
            return;
        }
        Point currentTile = map.getTileIndexByPosition(player.getX(), player.getY());
        for(Rflower flower: flowers){
            Point flowerTile = map.getTileIndexByPosition(flower.getX(), flower.getY());
            if(currentTile.x == flowerTile.x && currentTile.y == flowerTile.y){
                if (currentTile.x != lastTile.x || currentTile.y != lastTile.y) {
                    if(random.nextFloat() <= 1f){
                    currentBoss = 0;
                    //encounterScreen.setMonsterName(monsterNameStrings[random.nextInt(monsterNameStrings.length)]);
                    startBossFight(randomBosses[random.nextInt(randomBosses.length)]);
                    MusicPlayer.playMusic("src/music/battle-music.wav");
                    //playLevelScreenState = PlayLevelScreenState.ENCOUNTER;
                    }
                }
            }
        }
        // bones in the desert work just like the flowers above
        if (map == secondMap && playLevelScreenState == PlayLevelScreenState.RUNNING) {
            Rectangle body = player.getBounds();
            Point feetTile = map.getTileIndexByPosition((body.getX1() + body.getX2()) / 2f, (body.getY1() + body.getY2()) / 2f);
            for (int[] bone : BONE_SPOTS) {
                if (feetTile.x == bone[0] && feetTile.y == bone[1]) {
                    if (feetTile.x != lastFeetTile.x || feetTile.y != lastFeetTile.y) {
                    currentBoss = 0;
                    startBossFight(desertBosses[random.nextInt(desertBosses.length)]);
                    MusicPlayer.playMusic("src/music/battle-music.wav");
                    }
                }
            }
    lastFeetTile = feetTile;
        }
        lastTile = map.getTileIndexByPosition(player.getX(), player.getY());
        //System.out.println(currentTile + " " + flowerTile);
    }

    private void playMapMusic() {
        if (map == rockyPathMap) {
            MusicPlayer.playMusic("src/music/Inductance.wav");
        }
        else if (map == secondMap) {
            MusicPlayer.playMusic("src/music/mfcc-game-game-music-603130.wav");
        }
        else if (map == thirdMap) {
            MusicPlayer.playMusic("src/music/intense.wav");
        }
    }
        // ---------------- imp race (Taunt side quest) ----------------

    // called every frame while the map is running: starts the race when the imp's script asks for it,
    // counts down the timer, and checks whether the player has crossed the finish line
    private void updateImpRace() {
        if (!raceActive) {
            if (map == thirdMap && flagManager.isFlagSet("impRaceRunning")) {
                raceActive = true;
                raceFramesLeft = RACE_TIME_SECONDS * 60;   // the game runs at 60 frames per second
            }
            return;
        }

        // walking off the volcano map mid-race calls it off (the imp offers a rematch next time)
        if (map != thirdMap) {
            endImpRace();
            return;
        }

        // the clock stops while a textbox is open (for example if a roaming enemy fight just ended)
        if (map.getTextbox().isActive()) {
            return;
        }

        Point currentTile = map.getTileIndexByPosition(player.getX(), player.getY());
        if (currentTile.y >= RACE_FINISH_ROW
                && currentTile.x >= RACE_FINISH_START_X && currentTile.x <= RACE_FINISH_END_X) {
            winImpRace();
            return;
        }

        raceFramesLeft--;
        if (raceFramesLeft <= 0) {
            loseImpRace();
        }
    }

        private void endImpRace() {
        raceActive = false;
        flagManager.unsetFlag("impRaceRunning");
    }

    private void winImpRace() {
        endImpRace();
        flagManager.setFlag("impRaceWon");
        flagManager.setFlag("move3Unlocked");

        // the imp "teleports" to the finish line, so it's standing there when the player arrives
        NPC imp = map.getNPCById(IMP_ID);
        if (imp != null) {
            Point finish = map.getMapTile(IMP_FINISH_X, IMP_FINISH_Y).getLocation();
            imp.setLocation(finish.x, finish.y);
            imp.facePlayer(player);
        }

        float secondsLeft = raceFramesLeft / 60f;
        map.getTextbox().addText("You made it with " + String.format("%.1f", secondsLeft) + " seconds to spare!");
        map.getTextbox().addText("The imp appears in a puff of smoke, fuming.");
        map.getTextbox().addText("\"No way! NO WAY! You cheated! ...Ugh, fine.\"");
        map.getTextbox().addText("\"Watch closely. This is how you make 'em mad.\"");
        map.getTextbox().addText("You learned " + new Taunt().getName() + "!");
        map.getTextbox().addText("Use 'E' to open the menu and equip it!");
        map.getTextbox().setIsActive(true);
        player.lock();
    }

    private void loseImpRace() {
        endImpRace();

        // put the player back at the start line, next to the imp, so a rematch is one button press away
        Point start = map.getMapTile(RACE_START_X, RACE_START_Y).getLocation();
        player.setLocation(start.x, start.y);
        player.setFacingDirection(Direction.UP);
        lastTile = map.getTileIndexByPosition(player.getX(), player.getY());

        map.getTextbox().addText("Time's up!");
        map.getTextbox().addText("A puff of smoke drags you back to the start.");
        map.getTextbox().addText("\"Too slow, clanky! Talk to me to try again.\"");
        map.getTextbox().setIsActive(true);
        player.lock();
    }
        // draws the checkered finish line on the map and the countdown timer at the top of the screen
    private void drawImpRace(GraphicsHandler graphicsHandler) {
        int tileSize = map.getTileset().getScaledSpriteWidth();
        int square = tileSize / 4;
        float cameraX = map.getCamera().getX();
        float cameraY = map.getCamera().getY();

        // finish line: a strip of black and white squares across the path tiles
        for (int x = RACE_FINISH_START_X; x <= RACE_FINISH_END_X; x++) {
            Point tile = map.getMapTile(x, RACE_FINISH_ROW).getLocation();
            int screenX = Math.round(tile.x - cameraX);
            int screenY = Math.round(tile.y - cameraY);
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 4; col++) {
                    Color c = (row + col) % 2 == 0 ? Color.white : Color.black;
                    graphicsHandler.drawFilledRectangle(screenX + col * square, screenY + row * square, square, square, c);
                }
            }
        }

        // timer box at the top middle of the screen, turns red in the last 5 seconds
        float secondsLeft = Math.max(0, raceFramesLeft) / 60f;
        String text = "Imp Race: " + String.format("%.1f", secondsLeft);
        Color textColor = secondsLeft <= 5 ? new Color(230, 40, 40) : Color.white;
        int boxWidth = 240;
        int boxX = (Engine.Config.GAME_WINDOW_WIDTH - boxWidth) / 2;
        graphicsHandler.drawFilledRectangleWithBorder(boxX, 10, boxWidth, 46, new Color(30, 20, 20), new Color(200, 80, 40), 3);
        graphicsHandler.drawStringWithOutline(text, boxX + 22, 44, new Font("Arial", Font.BOLD, 26), textColor, Color.black, 2f);
    }

    private boolean hasRequiredMovesForRockyPathMiniBoss() {
        return flagManager.isFlagSet("move1Unlocked")  // Hawkeye
                && flagManager.isFlagSet("move7Unlocked"); // HighJumpKick
    }

    private boolean hasRequiredMovesForSecondMapMiniBoss() {
        return flagManager.isFlagSet("move2Unlocked")  // Brace
                && flagManager.isFlagSet("move6Unlocked"); // Haymaker
    }

    private boolean hasRequiredMovesForThirdMapMiniBoss() {
        return flagManager.isFlagSet("move3Unlocked");  // Taunt
    }

    public boolean isRockyPathMiniBossUnlocked() {
        return hasRequiredMovesForRockyPathMiniBoss() && !flagManager.isFlagSet("miniBossRockyPathDefeated");
    }

    public boolean isSecondMapMiniBossUnlocked() {
        return hasRequiredMovesForSecondMapMiniBoss() && !flagManager.isFlagSet("miniBossSecondMapDefeated");
    }

    public boolean isThirdMapMiniBossUnlocked() {
        return hasRequiredMovesForThirdMapMiniBoss() && !flagManager.isFlagSet("miniBossThirdMapDefeated");
    }

    private void checkForRockyPathMiniBoss() {

        boolean hawkeye = flagManager.isFlagSet("move1Unlocked");
        boolean highJumpKick = flagManager.isFlagSet("move7Unlocked");
        boolean defeated = flagManager.isFlagSet("miniBossRockyPathDefeated");
        boolean running = playLevelScreenState == PlayLevelScreenState.RUNNING;
        boolean textboxActive = map.getTextbox().isActive();

        String debug =
                "Hawkeye: " + hawkeye
                + " | HighJumpKick: " + highJumpKick
                + " | Defeated: " + defeated
                + " | Running: " + running
                + " | Textbox Active: " + textboxActive;

        if (!debug.equals(lastMiniBossDebug)) {
            System.out.println(debug);
            lastMiniBossDebug = debug;
        }

        if (map == rockyPathMap && hawkeye && highJumpKick && !defeated && running && !textboxActive) {

            System.out.println("STONE GUARDIAN STARTING!");

            currentBoss = 5;
            startBossFight(rockyPathMiniBossScreen);
            MusicPlayer.playMusic("src/music/battle-music.wav");
        }
    }

    private void checkForSecondMapMiniBoss() {

        boolean brace = flagManager.isFlagSet("move2Unlocked");
        boolean haymaker = flagManager.isFlagSet("move6Unlocked");

        boolean defeated = flagManager.isFlagSet("miniBossSecondMapDefeated");
        boolean running = playLevelScreenState == PlayLevelScreenState.RUNNING;
        boolean textboxActive = map.getTextbox().isActive();

        if (map == secondMap && brace && haymaker && !defeated && running && !textboxActive) {

            System.out.println("DESERT GUARDIAN STARTING!");

            currentBoss = 6;
            startBossFight(secondMapMiniBossScreen);
            MusicPlayer.playMusic("src/music/battle-music.wav");
        }
    }

    private void checkForThirdMapMiniBoss() {

        boolean taunt = flagManager.isFlagSet("move3Unlocked");
        //boolean sacredFlame = flagManager.isFlagSet("move4Unlocked");

        boolean defeated = flagManager.isFlagSet("miniBossThirdMapDefeated");

        boolean running = playLevelScreenState == PlayLevelScreenState.RUNNING;
        boolean textboxActive = map.getTextbox().isActive();

        if (map == thirdMap
                && taunt
                //&& sacredFlame
                && !defeated
                && running
                && !textboxActive) {

            System.out.println("THIRD MAP MINI-BOSS STARTING!");

            currentBoss = 7;

            startBossFight(thirdMapMiniBossScreen);

            MusicPlayer.playMusic("src/music/battle-music.wav");
        }
    }
}