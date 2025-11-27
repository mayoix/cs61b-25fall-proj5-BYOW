package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import demo.ExampleSaveLoad;

import java.awt.*;
import java.awt.event.KeyEvent;

import edu.princeton.cs.algs4.StdDraw;

public class Main {

    private static final int WIDTH = 80;
    private static final int HEIGHT = 30;
    private static TERenderer ter;
    private static World world;

    public static void main(String[] args) {
        ter = new TERenderer();

        world = new World(1);
        TETile[][] map = world.generateWorld();
        ter.initialize(world.width, world.height);
        ter.renderFrame(map);

        world.countBeans();

        while (!world.isGameOver()) {

            handleInput();
            if (!world.isPaused()) {
                handleInput();

                world.updateEnemies();

                world.checkBeanCollision();
                world.checkEnemyCollision();
            }

            renderWorld();

            StdDraw.pause(1000);
        }

        System.out.println("Game Over! Final score: " + world.getScore());
    }

    private static void renderWorld() {
        TETile[][] originalTiles = world.getTiles();
        int mapWidth = world.width;
        int mapHeight = world.height;

        TETile[][] tilesWithHUD = new TETile[mapWidth][mapHeight + 1];

        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                tilesWithHUD[x][y] = originalTiles[x][y];
            }
            tilesWithHUD[x][mapHeight] = Tileset.NOTHING;
        }

        String hud = String.format(
                "Health: %d  Score: %d",
                world.getPacMan().getHealth(),
                world.getScore()
        );

        for (int i = 0; i < Math.min(hud.length(), mapWidth); i++) {
            char c = hud.charAt(i);
            tilesWithHUD[i][mapHeight] = new TETile(c, Color.white, Color.black, "c", 12 + i);
        }

        ter.renderFrame(tilesWithHUD);
    }


    private static void handleInput() {
        if (StdDraw.hasNextKeyTyped()) {
            char key = StdDraw.nextKeyTyped();

            switch (key) {
                case 'w':
                case 'W':
                    world.movePacManUp();
                    break;
                case 'a':
                case 'A':
                    world.movePacManLeft();
                    break;
                case 's':
                case 'S':
                    world.movePacManDown();
                    break;
                case 'd':
                case 'D':
                    world.movePacManRight();
                    break;
                case 'q':
                case 'Q':
                    System.out.println("Quitting game...");
                    System.exit(0);
                    break;
                case 'p':
                case 'P':
                case ' ':
                    world.pause();
                    break;
                default:
                    break;
            }
        }

        // arrow keys
        if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
            world.movePacManUp();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) {
            world.movePacManLeft();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
            world.movePacManDown();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) {
            world.movePacManRight();
        }
    }
}
