package Engine;

import GameObject.Rectangle;
import SpriteFont.SpriteFont;
import Utils.Colors;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/*
 * This is where the game loop process and render back buffer is setup
 */
public class GamePanel extends JPanel {
	// loads Screens on to the JPanel
	// each screen has its own update and draw methods defined to handle a "section" of the game.
	private ScreenManager screenManager;

	// used to draw graphics to the panel
	private GraphicsHandler graphicsHandler;

	private boolean isGamePaused = false;
	private SpriteFont pauseLabel;
	private KeyLocker keyLocker = new KeyLocker();
	private final Key pauseKey = Key.P;
	private Thread gameLoopProcess;

	private Key showFPSKey = Key.G;
	private SpriteFont fpsDisplayLabel;
	private boolean showFPS = false;
	private int currentFPS;
	private boolean doPaint = true;
	private final Object frameLock = new Object();
	private BufferedImage gameBuffer = new BufferedImage(
		Config.GAME_WINDOW_WIDTH,
		Config.GAME_WINDOW_HEIGHT,
		BufferedImage.TYPE_INT_RGB
	);

	// The JPanel and various important class instances are setup here
	public GamePanel() {
		super();
		this.setDoubleBuffered(true);

		// attaches Keyboard class's keyListener to this JPanel
		this.addKeyListener(Keyboard.getKeyListener());

		graphicsHandler = new GraphicsHandler();

		screenManager = new ScreenManager();

		pauseLabel = new SpriteFont("PAUSE", Config.GAME_WINDOW_WIDTH / 2 - 35, Config.GAME_WINDOW_HEIGHT / 2 - 20, "Arial", 24, Color.white);
		pauseLabel.setOutlineColor(Color.black);
		pauseLabel.setOutlineThickness(2.0f);

		fpsDisplayLabel = new SpriteFont("FPS", 4, 3, "Arial", 12, Color.black);

		currentFPS = Config.TARGET_FPS;

		// this game loop code will run in a separate thread from the rest of the program
		// will continually update the game's logic and repaint the game's graphics
		GameLoop gameLoop = new GameLoop(this);
		gameLoopProcess = new Thread(gameLoop.getGameLoopProcess());
	}

	// this is called later after instantiation, and will initialize screenManager
	public void setupGame() {
		setBackground(Colors.CORNFLOWER_BLUE);

		screenManager.initialize(
			new Rectangle(
				0,
				0,
				Config.GAME_WINDOW_WIDTH,
				Config.GAME_WINDOW_HEIGHT
			)
		);
	}

	// this starts the timer (the game loop is started here)
	public void startGame() {
		gameLoopProcess.start();
	}

	public ScreenManager getScreenManager() {
		return screenManager;
	}

	public void setCurrentFPS(int currentFPS) {
		this.currentFPS = currentFPS;
	}

	public void setDoPaint(boolean doPaint) {
		this.doPaint = doPaint;
	}

	public void update() {
    synchronized (frameLock) {
        updatePauseState();
        updateShowFPSState();

        if (!isGamePaused) {
            screenManager.update();
        }
    }
}

	private void updatePauseState() {
		if (Keyboard.isKeyDown(pauseKey) && !keyLocker.isKeyLocked(pauseKey)) {
			isGamePaused = !isGamePaused;
			keyLocker.lockKey(pauseKey);
		}

		if (Keyboard.isKeyUp(pauseKey)) {
			keyLocker.unlockKey(pauseKey);
		}
	}

	private void updateShowFPSState() {
		if (Keyboard.isKeyDown(showFPSKey) && !keyLocker.isKeyLocked(showFPSKey)) {
			showFPS = !showFPS;
			keyLocker.lockKey(showFPSKey);
		}

		if (Keyboard.isKeyUp(showFPSKey)) {
			keyLocker.unlockKey(showFPSKey);
		}

		fpsDisplayLabel.setText("FPS: " + currentFPS);
	}

	public void draw() {			
		// draw current game state
		screenManager.draw(graphicsHandler);

		// if game is paused, draw pause gfx over Screen gfx
		if (isGamePaused) {
			pauseLabel.draw(graphicsHandler);
			graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), new Color(0, 0, 0, 100));
		}

		if (showFPS) {
			fpsDisplayLabel.draw(graphicsHandler);
		}
	}

	
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		if (!doPaint) {
			return;
		}

		// Draw the game at its original resolution
		Graphics2D bufferGraphics = gameBuffer.createGraphics();

		bufferGraphics.setColor(getBackground());
		bufferGraphics.fillRect(
			0,
			0,
			Config.GAME_WINDOW_WIDTH,
			Config.GAME_WINDOW_HEIGHT
		);

		graphicsHandler.setGraphics(bufferGraphics);
		synchronized (frameLock) {
    		draw();
		}

		bufferGraphics.dispose();
		// Fit the game image to the panel without changing its aspect ratio.
		Graphics2D screenGraphics = (Graphics2D) g.create();

		screenGraphics.setRenderingHint(
			RenderingHints.KEY_INTERPOLATION,
			RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
		);

		double scale = Math.min(
			(double) getWidth() / Config.GAME_WINDOW_WIDTH,
			(double) getHeight() / Config.GAME_WINDOW_HEIGHT
		);
		int scaledWidth = (int) Math.round(Config.GAME_WINDOW_WIDTH * scale);
		int scaledHeight = (int) Math.round(Config.GAME_WINDOW_HEIGHT * scale);
		int x = (getWidth() - scaledWidth) / 2;
		int y = (getHeight() - scaledHeight) / 2;

		screenGraphics.setColor(Color.BLACK);
		screenGraphics.fillRect(0, 0, getWidth(), getHeight());
		screenGraphics.drawImage(
			gameBuffer,
			x,
			y,
			scaledWidth,
			scaledHeight,
			null
		);

		screenGraphics.dispose();
		Toolkit.getDefaultToolkit().sync();
	}

}
