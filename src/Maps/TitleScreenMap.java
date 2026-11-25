package Maps;

import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.Sprite;
import Level.Map;
import Tilesets.CommonTileset;
import Utils.Colors;

// Background for the main menu and credits screen: a grassy meadow full of swaying flowers, with the knight standing in the middle of the screen
// (the flowers are CommonTileset's animated yellow and purple flower tiles, so they sway on the menu)
public class TitleScreenMap extends Map {

    private Sprite knight;
    private Sprite slime1;
    private Sprite slime2;
    private Sprite slime3;

    public TitleScreenMap() {
        super("title_screen_map.txt", new CommonTileset());

        // first frame of the knight sprite sheet, drawn bigger than in-game (scale 5 = 120x120) and centred on the screen
        knight = new Sprite(ImageLoader.loadSubImage("KnightSheet.png", Colors.MAGENTA, 0, 0, 24, 24));
        knight.setScale(5);
        int knightSize = 24 * 5;
        int screenCenterX = 400;
        int screenCenterY = 302;
        knight.setLocation(screenCenterX - knightSize / 2, screenCenterY - knightSize / 2);

        slime1 = new Sprite(ImageLoader.loadSubImage("Boss1.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime1.setScale(5);
        int slimeSize1 = 24 * 5;
        int slime1X = 710;
        int slime1Y = 410;
        slime1.setLocation(slime1X - slimeSize1 / 2, slime1Y - slimeSize1 / 2);

        slime2 = new Sprite(ImageLoader.loadSubImage("Boss2.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime2.setScale(5);
        int slimeSize2 = 24 * 5;
        int slime2X = 590;
        int slime2Y = 410;
        slime2.setLocation(slime2X - slimeSize2 / 2, slime2Y - slimeSize2 / 2);

        slime3 = new Sprite(ImageLoader.loadSubImage("Boss3.png", Colors.MAGENTA, 0, 0, 24, 24));
        slime3.setScale(5);
        int slimeSize3 = 24 * 5;
        int slime3X = 650;
        int slime3Y = 300;
        slime3.setLocation(slime3X - slimeSize3 / 2, slime3Y - slimeSize3 / 2);
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        knight.draw(graphicsHandler);
        slime1.draw(graphicsHandler);
        slime2.draw(graphicsHandler);
        slime3.draw(graphicsHandler);
    }
}