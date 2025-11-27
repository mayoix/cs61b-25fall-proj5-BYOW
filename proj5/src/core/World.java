package core;
import edu.princeton.cs.algs4.In;

import javax.swing.*;
import java.io.File;
import java.util.*;

import edu.princeton.cs.algs4.Out;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;


public class World {
    private long randomSeed;
    private final Random randGenerator;
    public final int width;
    public final int height;
    public boolean winLose;

    private int numEaten;
    private int numBean;
    private Set<Bean> beans;

    private List<Enemy> enemies;

    private PacMan pacman;

    private boolean gameOver;
    private boolean paused;
    // private int level;


    private final int numRooms;
    private final int worldSize;
    private final int avgRoomSize;
    private int totalRoomSize;


    public class Tile {

        public enum Status {
            wall,
            emptySpace,
            notEatenBean,
            eatenBean,
            floor
        }
        Status sta;
        public Tile(Status s) {
            sta = s;
        }

        public Status getStatus() {
            return sta;
        }
    }
    public class Point {
        Coordinate cor;
        int g;
        int h;
        public Point(int x, int y, int g, int h) {
            cor = new Coordinate(x, y);
            this.g = g;
            this.h = h;
        }
    }
    public class Room {
        public int x_cor;
        public int y_cor;
        public int halfWid;
        public int halfHei;
        public Room(int x, int y, int halfWid, int halfHei) {
            x_cor = x;
            y_cor = y;
            this.halfWid = halfWid;
            this.halfHei = halfHei;
        }
    }
    public class Coordinate {
        int x;
        int y;
        public Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
    public int heuristic(Coordinate p1, Coordinate p2) {
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
    }
    public Set<Coordinate> findPath(Coordinate a, Coordinate b) {
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        int[][] g = new int[width][height];
        int[][] h = new int[width][height];
        boolean[][] visited = new boolean[width][height];
        Coordinate[][] parent = new Coordinate[width][height];
        Comparator<Coordinate> coordComparator = new Comparator<Coordinate>() {
            @Override
            public int compare(Coordinate c1, Coordinate c2) {
                int f1 = g[c1.x][c1.y] + h[c1.x][c1.y];
                int f2 = g[c2.x][c2.y] + h[c2.x][c2.y];
                if (f1 < f2) {
                    return -1;
                } else if (f1 == f2) {
                    return 0;
                } else {
                    return 1;
                }
            }
        };
        PriorityQueue<Coordinate> relax = new PriorityQueue<>(coordComparator);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                g[i][j] = Integer.MAX_VALUE;
                h[i][j] = heuristic(new Coordinate(i, j), b);
                visited[i][j] = false;
                parent[i][j] = null;
            }
        }
        g[a.x][a.y] = 0;
        relax.add(a);
        while (!relax.isEmpty()) {
            Coordinate curCor = relax.remove();
            if (visited[curCor.x][curCor.y]) {
                continue;
            }
            visited[curCor.x][curCor.y] = true;
            if (curCor.x == b.x && curCor.y == b.y) {
                break;
            }
            for (int i = 0; i < 4; i++) {
                if (curCor.x + dx[i] < 0 || curCor.y + dy[i] < 0
                        || curCor.x + dx[i] >= width || curCor.y + dy[i] >= height) {
                    continue;
                }
                if (visited[curCor.x + dx[i]][curCor.y + dy[i]]) {
                    continue;
                }
                int tentativeG = g[curCor.x][curCor.y] + 1;

                if (tentativeG < g[curCor.x + dx[i]][curCor.y + dy[i]]) {
                    g[curCor.x + dx[i]][curCor.y + dy[i]] = tentativeG;
                    parent[curCor.x + dx[i]][curCor.y + dy[i]] = curCor;
                    relax.add(new Coordinate(curCor.x + dx[i], curCor.y + dy[i]));
                }
            }
        }
        Set<Coordinate> path = new HashSet<>();
        Coordinate cur = b;
        while (cur != null) {
            path.add(cur);
            cur = parent[cur.x][cur.y];
        }
        return path;
    }
    public boolean isGoodDistance(Room a, Room b) {
        if (Math.abs(a.x_cor - b.x_cor) - a.halfWid - b.halfWid >= 0
                || Math.abs(a.y_cor - b.y_cor) - a.halfHei - b.halfHei >= 0) {
            return Math.abs(a.x_cor - b.x_cor) - a.halfWid - b.halfWid > 2
                    || Math.abs(a.y_cor - b.y_cor) - a.halfHei - b.halfHei > 2;
        }
        return false;
    }
    public boolean isInBoundary(Room test) {
        return test.x_cor + test.halfWid <= width - 3 && test.x_cor - test.halfWid >= 2
                && test.y_cor + test.halfHei <= height - 3 && test.y_cor - test.halfHei >= 2;
    }
    public void clearEnemies() {
        enemies = new ArrayList<>();
    }
    public void adjustPacman(int x, int y, int health, int score) {
        pacman = new PacMan(x, y, health);
        numEaten = score;
    }
    public void addEnemies(Enemy e) {
        enemies.add(e);
        return;
    }
    private Set<Room> rooms;
    public Tile[][] tiles;

    public World(long inputSeed) {
        randomSeed = inputSeed;
        this.randGenerator = new Random(randomSeed);
        numRooms = this.randGenerator.nextInt(20, 30);
        width = this.randGenerator.nextInt(50, 70);
        height = this.randGenerator.nextInt(40, 50);
        tiles = new Tile[width][height];
        worldSize = height * width;
        rooms = new HashSet<>();
        avgRoomSize = (int) Math.sqrt(worldSize / (double) numRooms);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                tiles[i][j] = new Tile(Tile.Status.emptySpace);
            }
        }
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                tiles[i][j] = new Tile(Tile.Status.emptySpace);
            }
        }
        generateRoomsAndPath();

        pacman = new PacMan(0, 0, 100);
        gameOver = false;
        paused = false;
        winLose = true;
        enemies = new ArrayList<>();
        for (int i = 0; i < numRooms; i++) {
            List<Room> roomList = new ArrayList<>(rooms);
            Room r = roomList.get(randGenerator.nextInt(roomList.size()));
            int ex = r.x_cor - r.halfWid + randGenerator.nextInt(2 * r.halfWid + 1);
            int ey = r.y_cor - r.halfHei + randGenerator.nextInt(2 * r.halfHei + 1);

            Enemy e = new Enemy(ex, ey);
            enemies.add(e);
        }

        if (!rooms.isEmpty()) {
            Room first = new ArrayList<>(rooms).getFirst();
            pacman.move(first.x_cor, first.y_cor);
        }
    }
    public void changeBeanStatusToNotEaten (int x, int y) {
        if (tiles[x][y].getStatus() == Tile.Status.floor || tiles[x][y].getStatus() == Tile.Status.eatenBean) {
            tiles[x][y].sta = Tile.Status.notEatenBean;
        }
    }
    private void generateRoomsAndPath() {
        for (int i = 0; i < numRooms; i++) {
            int attempt = 0;
            while (true) {
                attempt++;

                int x = this.randGenerator.nextInt(width);
                int y = this.randGenerator.nextInt(height);

                int maxBound = (int) Math.min((int) (1.3 * avgRoomSize),
                        (int) (Math.min(width, height) / 2)) / 2;
                int minBound = (int) Math.max(3, (int) (0.7 * avgRoomSize)) / 2;

                int halfWid = this.randGenerator.nextInt(minBound, maxBound + 1);
                int halfHei = this.randGenerator.nextInt(minBound, maxBound + 1);

                Room standByRoom = new Room(x, y, halfWid, halfHei);
                boolean isGood = true;


                for (Room testRoom : rooms) {
                    if (!isGoodDistance(testRoom, standByRoom)) {
                        isGood = false;
                        break;
                    }
                }


                if (!isInBoundary(standByRoom)) {
                    isGood = false;
                }

                if (isGood) {
                    rooms.add(standByRoom);
                    break;
                }

                if (attempt > 100) {
                    break;
                }
            }
        }
        beans = new HashSet<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (Room r : rooms) {
                    if (Math.abs(i - r.x_cor) <= r.halfWid
                            && Math.abs(j - r.y_cor) <= r.halfHei) {
                        tiles[i][j].sta = Tile.Status.floor;
                        break;
                    }
                }
            }
        }

        List<Room> roomList = new ArrayList<>(rooms);
        Collections.shuffle(roomList, this.randGenerator);

        for (int i = 1; i < roomList.size(); i++) {
            Room r1 = roomList.get(i - 1);
            Room r2 = roomList.get(i);

            Set<Coordinate> curr = findPath(
                    new Coordinate(r1.x_cor, r1.y_cor),
                    new Coordinate(r2.x_cor, r2.y_cor)
            );

            for (Coordinate p : curr) {
                tiles[p.x][p.y].sta = Tile.Status.floor;
            }
        }
    }

    public TETile[][] generateWorld() {
        sprinkleBeansRandomly(0.25);
        // initialize tiles
        TETile[][] world = new TETile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y].sta == World.Tile.Status.notEatenBean) {
                    world[x][y] = Tileset.FLOWER;
                } else if (tiles[x][y].sta == World.Tile.Status.eatenBean) {
                    world[x][y] = Tileset.FLOOR;
                } else if (tiles[x][y].sta == World.Tile.Status.floor) {
                    world[x][y] = Tileset.FLOOR;
                }else {
                    world[x][y] = Tileset.NOTHING;
                }
            }
        }
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (world[x][y] == Tileset.NOTHING) {
                    if (x + 1 < width) {
                        if (tiles[x + 1][y].sta == World.Tile.Status.floor || tiles[x + 1][y].sta == Tile.Status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                    }
                    if (x - 1 >= 0) {
                        if (tiles[x - 1][y].sta == World.Tile.Status.floor || tiles[x - 1][y].sta == Tile.Status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                    }
                    if (y + 1 < height) {
                        if (tiles[x][y + 1].sta == World.Tile.Status.floor || tiles[x][y + 1].sta == Tile.Status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                        if (y - 1 >= 0) {
                            if (tiles[x][y - 1].sta == World.Tile.Status.floor || tiles[x][y - 1].sta == Tile.Status.notEatenBean) {
                                world[x][y] = Tileset.WALL;
                                tiles[x][y].sta = Tile.Status.wall;
                            }
                        }
                    }
                }
            }
        }


        return world;
    }

    private void sprinkleBeansRandomly(double beanRatio) {
        List<Coordinate> floorTiles = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y].sta == Tile.Status.floor) {
                    floorTiles.add(new Coordinate(x, y));
                }
            }
        }

        int numBeans = (int) (floorTiles.size() * beanRatio);
        Collections.shuffle(floorTiles, this.randGenerator);

        for (int i = 0; i < numBeans; i++) {
            Coordinate c = floorTiles.get(i);
            tiles[c.x][c.y].sta = Tile.Status.notEatenBean;
        }
    }


    public void countBeans() {
        int cnt = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y].sta == Tile.Status.notEatenBean) {
                    cnt++;
                }
            }
        }
        numBean = cnt;
        numEaten = 0;
    }

    public void updateEnemies() {
        for (Enemy e : enemies) {
            moveEnemies(e);
        }
    }

    private void moveEnemies(Enemy e) {
        int[][] dirs = {
                {1, 0},
                {-1, 0},
                {0, 1},
                {0, -1}
        };

        while (true) {
            int idx = this.randGenerator.nextInt(4);
            int nx = e.getX() + dirs[idx][0];
            int ny = e.getY() + dirs[idx][1];

            if (!inBounds(nx, ny)) {
                continue;
            }

            if (tiles[nx][ny].sta == Tile.Status.wall) {
                continue;
            }

            e.move(nx, ny);
            return;
        }
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }


    public boolean isLevelCleared() {
        return numBean == numBean;
    }


    public TETile[][] getTiles() {
        TETile[][] res = new TETile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (y == height - 1) {
                    res[x][y] = Tileset.NOTHING;
                    continue;
                }

                if (tiles[x][y].sta == Tile.Status.notEatenBean) {
                    res[x][y] = Tileset.FLOWER;
                } else if (tiles[x][y].sta == Tile.Status.wall) {
                    res[x][y] = Tileset.WALL;
                } else if (tiles[x][y].sta == Tile.Status.eatenBean) {
                    res[x][y] = Tileset.FLOOR;
                } else if (tiles[x][y].sta == Tile.Status.floor) {
                    res[x][y] = Tileset.FLOOR;
                } else {
                    res[x][y] = Tileset.NOTHING;
                }
            }
        }
        for (Enemy e : enemies) {
            res[e.getX()][e.getY()] = Tileset.UNLOCKED_DOOR;
        }
        res[pacman.getX()][pacman.getY()] = Tileset.AVATAR;
        return res;
    }

    public PacMan getPacMan() {
        return pacman;
    }

    public int getScore() {
        return numEaten;
    }

    public int getNumBean() {
        return numEaten;
    }

    public void movePacManUp() {
        int nx = pacman.getX();
        int ny = pacman.getY() + 1;
        tryMovePacMan(nx, ny);
    }

    public void movePacManDown() {
        int nx = pacman.getX();
        int ny = pacman.getY() - 1;
        tryMovePacMan(nx, ny);
    }

    public void movePacManLeft() {
        int nx = pacman.getX() - 1;
        int ny = pacman.getY();
        tryMovePacMan(nx, ny);
    }

    public void movePacManRight() {
        int nx = pacman.getX() + 1;
        int ny = pacman.getY();
        tryMovePacMan(nx, ny);
    }

    private void tryMovePacMan(int nx, int ny) {
        if (!inBounds(nx, ny)) {
            return;
        }
        if (tiles[nx][ny].sta == Tile.Status.wall) {
            return;
        }
        pacman.move(nx, ny);
    }
    public void adjustScore(int s) {
        numEaten = s;
        return;
    }
    public void checkBeanCollision() {
        int px = pacman.getX();
        int py = pacman.getY();

        if (tiles[px][py].sta == Tile.Status.notEatenBean) {
            numEaten++;
            tiles[px][py].sta = Tile.Status.eatenBean;
        }
        if (numBean == getNumBean()) {
            gameOver = true;
            winLose = true;
        }
    }

    public void checkEnemyCollision() {
        int px = pacman.getX();
        int py = pacman.getY();

        for (Enemy e : enemies) {
            if (e.getX() == px && e.getY() == py) {
                pacman.decreaseHealth();

                if (pacman.getHealth() <= 0) {
                    gameOver = true;
                    winLose = false;

                }
            }
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void pause() {
        paused = !paused;
    }

    public boolean isPaused() {
        return paused;
    }
    public void saveWorld() {
        String filename = "save.txt";
        File file = new File(filename);
        Out out = new Out(filename);
        out.println(randomSeed);
        out.println(pacman.getX() + "," + pacman.getY() + "," + pacman.getHealth() + "," + getScore());
        out.println("ENEMIES");
        for (Enemy e : enemies) {
            out.println(e.serialize());
        }
        out.println("NOTEATENBEAN");
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (tiles[i][j].getStatus() == Tile.Status.notEatenBean) {
                    out.println(i + "," + j);
                }
            }
        }
        out.close();
    }
}
