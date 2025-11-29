package core;

import edu.princeton.cs.algs4.In;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;

import edu.princeton.cs.algs4.StdDraw;

public class Main {
    private static TERenderer ter;
    private static World world;

    public static void main(String[] args) {
        showStartMenu();
        while (true) {
            while (!world.isGameOver()) {
                handleInput();
                if (!world.isPaused()) {
                    world.updateEnemies();
                    world.checkBeanCollision();
                    world.checkEnemyCollision();
                }
                renderWorld();
                StdDraw.pause(500);
            }
            boolean restart;
            if (world.winLose) {
                restart = vicEndScreen();
            } else {
                restart = loseEndScreen();
            }
            if (!restart) {
                System.exit(0);
                break;
            } else {
                levelUp(world.getLevel());
            }
        }
    }

    private static void levelUp(int l) {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);

        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Pacman World");
        StdDraw.text(40, 15, "Press Enter a new seed.");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                int seed = askSeed();
                ter = new TERenderer();

                world = new World(seed);
                TETile[][] map = world.generateWorld(true);
                ter.initialize(world.width, world.height + 1);
                ter.renderFrame(map);

                world.countBeans(true, 0, 0);
                world.setLevel(l + 1);
                return;
            }
        }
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
                "Health: %d  Score: %d  Level: %d",
                world.getPacMan().getHealth(),
                world.getScore(),
                world.getLevel()
        );

        for (int i = 0; i < Math.min(hud.length(), mapWidth); i++) {
            char c = hud.charAt(i);
            tilesWithHUD[i][mapHeight] = new TETile(c, Color.white, Color.black, "c", 12 + i);
        }

        ter.renderFrame(tilesWithHUD);
    }

    private static void showStartMenu() {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);

        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Pacman World");
        StdDraw.text(40, 15, "Press Enter to start a new game, L to load a game, esc to quit");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == '\n') {
                    int seed = askSeed();
                    ter = new TERenderer();

                    world = new World(seed);
                    TETile[][] map = world.generateWorld(true);
                    ter.initialize(world.width, world.height + 1);
                    ter.renderFrame(map);

                    world.countBeans(true, 0, 0);
                    return;
                } else if (c == 27) {
                    System.exit(0);
                } else if (c == 'l' || c == 'L') {
                    String filename = "save.txt";
                    File file = new File(filename);
                    if (file.exists()) {
                        In in = new In(file);
                        int seed = Integer.parseInt(in.readLine());
                        ter = new TERenderer();
                        world = new World(seed);
                        world.clearEnemies();
                        String[] pac = in.readLine().split(",");
                        int pacx = Integer.parseInt(pac[0]);
                        int pacy = Integer.parseInt(pac[1]);
                        int health = Integer.parseInt(pac[2]);
                        int score = Integer.parseInt(pac[3]);
                        int numBeans = Integer.parseInt(pac[4]);
                        world.adjustPacman(pacx, pacy, health, score);
                        String curr = in.readLine();
                        while (!curr.equals("LEVEL")) {
                            if (curr.equals("ENEMIES")) {
                                curr = in.readLine();
                                continue;
                            }
                            world.addEnemies(Enemy.deserialize(curr));
                            curr = in.readLine();
                        }
                        String levelStr = in.readLine();
                        world.setLevel(Integer.parseInt(levelStr));
                        curr = in.readLine();
                        while (in.hasNextLine()) {
                            String[] currBean = in.readLine().split(",");
                            int currx = Integer.parseInt(currBean[0]);
                            int curry = Integer.parseInt(currBean[1]);
                            world.changeBeanStatusToEaten(currx, curry);
                        }
                        TETile[][] map = world.generateWorld(false);
                        ter.initialize(world.width, world.height + 1);
                        ter.renderFrame(map);
                        world.countBeans(false, numBeans, score);
                    }


                    return;
                }
            }
        }
    }
    private static int askSeed() {
        StringBuilder sb = new StringBuilder();

        while (true) {
            StdDraw.clear(Color.black);
            StdDraw.setPenColor(Color.white);
            StdDraw.text(40, 20, "Enter seed, press Enter to start.");
            StdDraw.text(40, 15, "Guide: Q--Quit without save, T--Save & Quit, P--Pause & Resume.");
            StdDraw.text(40, 10, sb.length() == 0 ? "_" : sb.toString());
            StdDraw.show();

            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c >= '0' && c <= '9') {
                    sb.append(c);
                } else if (c == '\n') {
                    break;
                } else if (c == '\b' && sb.length() > 0) {
                    sb.deleteCharAt(sb.length() - 1);
                }
            }
            StdDraw.pause(100);
        }

        if (sb.length() == 0) {
            return 1;
        }
        return Integer.parseInt(sb.toString());
    }
    private static boolean vicEndScreen() {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);
        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Game Finished! You passed! Your score: "
                + world.getScore() + ", current level: " + world.getLevel());
        StdDraw.text(40, 15, "Press R to start the next level, press any other key to exit");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 'r' || c == 'R') {
                    return true;
                } else {
                    return false;
                }
            }
            StdDraw.pause(20);
        }
    }
    private static void confirmPauseSave() {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);
        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Are you sure you want save and quit? Press enter to confirm and Q to decline.");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == '\n') {
                    world.pause();
                    world.saveWorld();
                    System.exit(0);
                } else if (c == 'q' || c == 'Q') {

                }
            }
            StdDraw.pause(100);
        }
    }

    private static boolean loseEndScreen() {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);
        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Game Finished! You lost! \nYour score: " + world.getScore()
                + "Highest level: " + world.getLevel()
                + "\nPress R to restart a game, press any other key to exit.");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 'r' || c == 'R') {
                    return true;
                } else {
                    return false;
                }
            }
            StdDraw.pause(20);
        }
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
                case 't':
                case 'T':
                    confirmPauseSave();
                default:
                    break;
            }
        }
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
