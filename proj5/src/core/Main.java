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
    private static StringBuilder quitCmd = new StringBuilder();
    public static int seed;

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
                StdDraw.pause(100);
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
        StdDraw.text(40, 15, "Press any key to continue.");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                askSeed();
                ter = new TERenderer();
                world = new World(seed);
                TETile[][] map = world.generateWorld(true);
                ter.initialize(world.width, world.height + 2);
                ter.renderFrame(map);
                world.countBeans(true, 0, 0);
                world.setLevel(l + 1);
                return;
            }
        }
    }

    private static void renderWorld() {
        int tx = (int) StdDraw.mouseX();
        int ty = (int) StdDraw.mouseY();
        TETile[][] originalTiles = world.getTiles();
        int mapWidth = world.width;
        int mapHeight = world.height;

        TETile[][] tilesWithHUD = new TETile[mapWidth][mapHeight + 2];

        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                tilesWithHUD[x][y] = originalTiles[x][y];
            }
            tilesWithHUD[x][mapHeight] = Tileset.NOTHING;
            tilesWithHUD[x][mapHeight + 1] = Tileset.NOTHING;
        }
        String mouseInfo = "None";
        if (tx >= 0 && tx < mapWidth && ty >= 0 && ty < mapHeight) {
            World.Tile.Status sta = world.tiles[tx][ty].getStatus();
            switch (sta) {
                case notEatenBean:
                    mouseInfo = "Bean";
                    break;
                case wall:
                    mouseInfo = "Wall";
                    break;
                case emptySpace:
                    mouseInfo = "Void";
                    break;
                case eatenBean:
                    mouseInfo = "Floor";
                    break;
                default:
                    mouseInfo = "Unknown";
            }
        }
        String hud1 = String.format(
                "Health: %d  Score: %d",
                world.getPacMan().getHealth(),
                world.getScore()
        );
        String hud2 = String.format(
                "Level: %d  Mouse: %s",
                world.getLevel(),
                mouseInfo
        );

        for (int i = 0; i < Math.min(hud1.length(), mapWidth); i++) {
            char c = hud1.charAt(i);
            tilesWithHUD[i][mapHeight] = new TETile(c, Color.white, Color.black, "c", 12 + i);
        }
        for (int i = 0; i < Math.min(hud2.length(), mapWidth); i++) {
            char c = hud2.charAt(i);
            tilesWithHUD[i][mapHeight + 1] = new TETile(c, Color.white, Color.black, "c", 12 + i);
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
        StdDraw.text(40, 15, "Press N to start a new game, L to load a game, esc to quit");
        StdDraw.show();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 'n' || c == 'N') {
                    askSeed();
                    ter = new TERenderer();
                    world = new World(seed);
                    TETile[][] map = world.generateWorld(true);
                    ter.initialize(world.width, world.height + 2);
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
                        seed = Integer.parseInt(in.readLine());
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
                        while (!curr.equals("HEALTHBEAN")) {
                            if (curr.equals("EATENBEAN")) {
                                curr = in.readLine();
                                continue;
                            }
                            String[] currBean = curr.split(",");
                            int currx = Integer.parseInt(currBean[0]);
                            int curry = Integer.parseInt(currBean[1]);
                            world.changeBeanStatusToEaten(currx, curry);
                            curr = in.readLine();
                        }
                        while (in.hasNextLine()) {
                            String line = in.readLine().trim();
                            if (line.isEmpty()) {
                                continue;
                            }
                            String[] hb = line.split(",");
                            int hx = Integer.parseInt(hb[0]);
                            int hy = Integer.parseInt(hb[1]);
                            world.changeHealthBean(hx, hy);
                        }
                        TETile[][] map = world.generateWorld(false);
                        ter.initialize(world.width, world.height + 2);
                        ter.renderFrame(map);
                        world.countBeans(false, numBeans, score);
                    }
                    return;
                }
            }
        }
    }
    private static void askSeed() {
        StringBuilder sb = new StringBuilder();
        while (true) {
            StdDraw.clear(Color.black);
            StdDraw.setPenColor(Color.white);
            StdDraw.text(40, 20, "Enter seed, press S to start.");
            StdDraw.text(40, 15, "Guide: S--Start, :Q--Save & Quit, P--Pause & Resume.");
            StdDraw.text(40, 10, sb.length() == 0 ? "_" : sb.toString());
            StdDraw.show();

            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c >= '0' && c <= '9') {
                    sb.append(c);
                } else if (c == 'S' || c == 's') {
                    if (sb.length() == 0) {
                        seed = 1;
                    } else  {
                        seed = Integer.parseInt(sb.toString());
                    }
                    while (true) {
                        StdDraw.clear(Color.black);
                        StdDraw.setPenColor(Color.white);
                        StdDraw.text(40, 20, "Your seed is " + seed + ", press Y to confirm start, N to decline");
                        StdDraw.show();
                        if (StdDraw.hasNextKeyTyped()) {
                            char t = StdDraw.nextKeyTyped();
                            if (t == 'n' || t == 'N') {
                                System.exit(0);
                            } else if (t == 'Y' || t == 'y') {
                                break;
                            }
                        }
                        StdDraw.pause(100);
                    }
                    break;
                } else if (c == '\b' && sb.length() > 0) {
                    sb.deleteCharAt(sb.length() - 1);
                }
            }
            StdDraw.pause(100);
        }
    }
    private static boolean vicEndScreen() {
        StdDraw.setCanvasSize(800, 600);
        StdDraw.setXscale(0, 80);
        StdDraw.setYscale(0, 30);
        StdDraw.clear(Color.black);
        StdDraw.setPenColor(Color.white);
        StdDraw.text(40, 20, "Game Finished! You passed! Your score: " + world.getScore());
        StdDraw.text(40, 15, "Current level: " + world.getLevel());
        StdDraw.text(40, 10, "Press R to start the next level, press any other key to exit");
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
        StdDraw.text(40, 20, "Are you sure you want save and quit? Press enter to confirm.");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == '\n') {
                    world.pause();
                    world.saveWorld();
                    System.exit(0);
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
        StdDraw.text(40, 20, "Game Finished! You lost! Your score: " + world.getScore());
        StdDraw.text(40, 15, "Highest level: " + world.getLevel());
        StdDraw.text(40, 10, "Press R to restart a game, press any other key to exit.");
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
        while (StdDraw.hasNextKeyTyped()) {
            char typed = StdDraw.nextKeyTyped();
            if (typed == ':' || typed == 'q' || typed == 'Q') {
                quitCmd.append(typed);
                if (quitCmd.length() > 2) {
                    quitCmd.delete(0, quitCmd.length() - 2);
                }
            }
            if (quitCmd.toString().equals(":q") || quitCmd.toString().equals(":Q")) {
                quitCmd.delete(0, quitCmd.length() - 1);
                world.pause();;
                confirmPauseSave();
                return;
            }
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_UP) || StdDraw.isKeyPressed(KeyEvent.VK_W)) {
            world.movePacManUp();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_LEFT) || StdDraw.isKeyPressed(KeyEvent.VK_A)) {
            world.movePacManLeft();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_DOWN) || StdDraw.isKeyPressed(KeyEvent.VK_S)) {
            world.movePacManDown();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_RIGHT) || StdDraw.isKeyPressed(KeyEvent.VK_D)) {
            world.movePacManRight();
        }
        if (StdDraw.isKeyPressed(KeyEvent.VK_P)) {
            world.pause();
        }
    }
}
