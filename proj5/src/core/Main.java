package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import tileengine.TERenderer;
import tileengine.TETile;
import demo.ExampleSaveLoad;
import java.awt.event.KeyEvent;

import edu.princeton.cs.algs4.StdDraw;

import java.awt.Font;

public class Main {

    private static final int WIDTH = 80;
    private static final int HEIGHT = 30;
    private static TERenderer ter;
    private static World world;

    public static void main(String[] args) {
        // initialize the tile rendering engine with a window of size WIDTH x HEIGHT
        TERenderer ter = new TERenderer();
        World test = new World(6206686636164176845L);
        ter.initialize(test.width, test.height);

        // initialize tiles
        TETile[][] world = new TETile[test.width][test.height];
        for (int x = 0; x < test.width; x++) {
            for (int y = 0; y < test.height; y++) {
                if (test.tiles[x][y].sta == World.tile.status.notEatenBean) {
                    world[x][y] = Tileset.FLOWER;
                } else {
                    world[x][y] = Tileset.NOTHING;
                }
            }
        }
        for (int x = 0; x < test.width; x++) {
            for (int y = 0; y < test.height; y++) {
                if (world[x][y] == Tileset.NOTHING) {
                    if (x + 1 < test.width) {
                        if (test.tiles[x + 1][y].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                    }
                    if (x - 1 >= 0) {
                        if (test.tiles[x - 1][y].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                    }
                    if (y + 1 < test.height) {
                        if (test.tiles[x][y + 1].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                        if (y - 1 >= 0) {
                            if (test.tiles[x][y - 1].sta == World.tile.status.notEatenBean) {
                                world[x][y] = Tileset.WALL;
                            }
                        }
                    }
                }
            }


            // fills in a block 15 tiles wide by 5 tiles ta
            // draws the world to the screen
            ter.renderFrame(world);

        }
//        ter = new TERenderer();
//        ter.initialize(WIDTH, HEIGHT);
//
//        // initialize world
//        world = new World(WIDTH, HEIGHT);
//        world.generateWorld(); // fill with rooms, hallways, beans, enemies
//
//        // initialize render
//        renderWorld();
//
//        // load previous game
//        ExampleSaveLoad.main(world);
//
//        // game loop
//        while (!world.isGameOver()) {
//            handleInput();
//            world.updateEnemies();
//            checkCollisions();
//            renderWorld();
//            StdDraw.pause(50);
//        }
//
//        System.out.println("Game Over! Final score: " + world.getScore());
//    }
//
//    // Render the current state of the world
//    private static void renderWorld() {
//        TETile[][] tiles = world.getTiles();
//        ter.renderFrame(tiles);
//
//        // display HUD
//        StdDraw.setPenColor(StdDraw.WHITE);
//        StdDraw.setFont(new Font("Arial", Font.BOLD, 14));
//        StdDraw.textLeft(2, HEIGHT - 1, "Health: " + world.getPlayer().getHealth());
//        StdDraw.textLeft(15, HEIGHT - 1, "Remaining Beans: " + world.getRemainingBeans());
//        StdDraw.textLeft(40, HEIGHT - 1, "Level: " + world.getLevel());
//    }
//
//    private static void handleInput() {
//        if (StdDraw.hasNextKeyTyped()) {
//            char key = StdDraw.nextKeyTyped();
//
//            switch (key) {
//                case 'w':
//                case 'W':
//                    world.getPlayer().moveUp(world);
//                    break;
//                case 'a':
//                case 'A':
//                    world.getPlayer().moveLeft(world);
//                    break;
//                case 's':
//                case 'S':
//                    world.getPlayer().moveDown(world);
//                    break;
//                case 'd':
//                case 'D':
//                    world.getPlayer().moveRight(world);
//                    break;
//                case 'q':
//                case 'Q':
//                    System.out.println("Quitting game...");
//                    System.exit(0);
//                    break;
//                case 'p':
//                case 'P':
//                    world.pause();
//                    break;
//            }
//        }
//
//        // arrow keys
//        if (StdDraw.isKeyPressed(KeyEvent.VK_UP)) {
//            world.getPlayer().moveUp(world);
//        }
//        if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT)) {
//            world.getPlayer().moveLeft(world);
//        }
//        if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN)) {
//            world.getPlayer().moveDown(world);
//        }
//        if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT)) {
//            world.getPlayer().moveRight(world);
//        }
//    }
//
//    // check collisions between Pac-Man, beans, and enemies
//    private static void checkCollisions() {
//        world.checkBeanCollision();
//        world.checkEnemyCollision();
//        if (world.isLevelCleared()) {
//            world.nextLevel();
//        }
    }
}
