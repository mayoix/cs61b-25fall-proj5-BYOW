package core;

import java.io.File;
import java.util.*;

import edu.princeton.cs.algs4.Out;
import tileengine.TETile;
import tileengine.Tileset;


public class World {
    private final long randomSeed;
    Random randGenerator;
    public final int width;
    public int countTimeEnemy = 0;
    public final int height;
    public boolean winLose;


    private int numEaten;
    private int numBean;

    private List<Enemy> enemies;

    private PacMan pacman;

    private boolean gameOver;
    private boolean paused;
    private int level;


    private final int numRooms;
    private final int worldSize;
    private final int avgRoomSize;


    class Tile {

        public enum Status {
            wall,
            emptySpace,
            notEatenBean,
            eatenBean
        }
        boolean healthBean;
        Status sta;
        public Tile(Status s) {
            sta = s;
            healthBean = false;
        }

        public Status getStatus() {
            return sta;
        }

        public boolean isHealthBean() {
            return healthBean;
        }

        public void setHealthBean(boolean healthBean) {
            this.healthBean = healthBean;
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
    private List<Room> rooms;
    public Tile[][] tiles;

    public World(long inputSeed) {
        randomSeed = inputSeed;
        randGenerator = new Random(randomSeed);
        numRooms = randGenerator.nextInt(20, 35);
        width = randGenerator.nextInt(30, 40);//3060
        height = randGenerator.nextInt(40, 50);//4050
        tiles = new Tile[width][height];
        worldSize = height * width;
        rooms = new ArrayList<>();
        avgRoomSize = (int) Math.sqrt(worldSize / (double) numRooms);
        level = 1;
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

        pacman = new PacMan(0, 0, randGenerator.nextInt(30, 40));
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
    public void changeBeanStatusToEaten(int x, int y) {
        tiles[x][y].sta = Tile.Status.eatenBean;
    }
    public void changeHealthBean(int x, int y) {
        tiles[x][y].sta = Tile.Status.notEatenBean;
        tiles[x][y].setHealthBean(true);
    }
    private void generateRoomsAndPath() {
        for (int i = 0; i < numRooms; i++) {
            int attempt = 0;
            while (true) {
                attempt++;

                int x = randGenerator.nextInt(width);
                int y = randGenerator.nextInt(height);

                int maxBound = (int) Math.min((int) (1.3 * avgRoomSize),
                        (int) (Math.min(width, height) / 2)) / 2;
                int minBound = (int) Math.max(3, (int) (0.7 * avgRoomSize)) / 2;

                int halfWid = randGenerator.nextInt(minBound, maxBound + 1);
                int halfHei = randGenerator.nextInt(minBound, maxBound + 1);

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
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (Room r : rooms) {
                    if (Math.abs(i - r.x_cor) <= r.halfWid
                            && Math.abs(j - r.y_cor) <= r.halfHei) {
                        tiles[i][j].sta = Tile.Status.notEatenBean;
                        break;
                    }
                }
            }
        }

        List<Room> roomList = new ArrayList<>(rooms);
        Collections.shuffle(roomList, randGenerator);

        for (int i = 1; i < roomList.size(); i++) {
            Room r1 = roomList.get(i - 1);
            Room r2 = roomList.get(i);

            Set<Coordinate> curr = findPath(
                    new Coordinate(r1.x_cor, r1.y_cor),
                    new Coordinate(r2.x_cor, r2.y_cor)
            );

            for (Coordinate p : curr) {
                tiles[p.x][p.y].sta = Tile.Status.notEatenBean;
            }
        }
    }

    public TETile[][] generateWorld(boolean isNew) {
        // initialize tiles
        TETile[][] world = new TETile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y].sta == World.Tile.Status.notEatenBean) {
                    if (!isNew) {
                        if (tiles[x][y].isHealthBean()) {
                            world[x][y] = Tileset.CELL;
                        } else {
                            world[x][y] = Tileset.FLOWER;
                        }
                    } else {
                        if (randGenerator.nextDouble() < 0.3) {
                                if (randGenerator.nextDouble() < 0.1) {
                                    tiles[x][y].setHealthBean(true);
                                    world[x][y] = Tileset.CELL;
                                } else {
                                    tiles[x][y].setHealthBean(false);
                                    world[x][y] = Tileset.FLOWER;
                                }


                        } else {
                            tiles[x][y].sta = Tile.Status.eatenBean;
                            world[x][y] = Tileset.FLOOR;
                        }
                    }
                } else if (tiles[x][y].sta == World.Tile.Status.eatenBean) {
                    world[x][y] = Tileset.FLOOR;
                } else {
                    world[x][y] = Tileset.NOTHING;
                }
            }
        }
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (world[x][y] == Tileset.NOTHING) {
                    if (x + 1 < width) {
                        if (tiles[x + 1][y].sta == World.Tile.Status.notEatenBean
                                || tiles[x + 1][y].sta == World.Tile.Status.eatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                    }
                    if (x - 1 >= 0) {
                        if (tiles[x - 1][y].sta == World.Tile.Status.notEatenBean
                                || tiles[x - 1][y].sta == World.Tile.Status.eatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                    }
                    if (y + 1 < height) {
                        if (tiles[x][y + 1].sta == World.Tile.Status.notEatenBean
                                || tiles[x][y + 1].sta == World.Tile.Status.eatenBean) {
                            world[x][y] = Tileset.WALL;
                            tiles[x][y].sta = Tile.Status.wall;
                        }
                        if (y - 1 >= 0) {
                            if (tiles[x][y - 1].sta == World.Tile.Status.notEatenBean
                                    || tiles[x][y - 1].sta == World.Tile.Status.eatenBean) {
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

    public void countBeans(boolean isNew, int num, int s) {
        if (isNew) {
            int cnt = 0;
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    if (tiles[x][y].sta == Tile.Status.notEatenBean && !tiles[x][y].isHealthBean()) {
                        cnt++;
                    }
                }
            }
            numBean = cnt;
            numEaten = 0;
        } else {
            numBean = num;
            numEaten = s;
        }
    }

    public void updateEnemies() {
        countTimeEnemy++;
        if (countTimeEnemy % 5 == 0) {
            for (Enemy e : enemies) {
                moveEnemies(e);
            }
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
            int idx = randGenerator.nextInt(4);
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

    public TETile[][] getTiles() {
        TETile[][] res = new TETile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (y == height - 1) {
                    res[x][y] = Tileset.NOTHING;
                    continue;
                }

                if (tiles[x][y].sta == Tile.Status.notEatenBean) {
                    if (tiles[x][y].isHealthBean()) {
                        res[x][y] = Tileset.CELL;
                    } else {
                        res[x][y] = Tileset.FLOWER;
                    }
                } else if (tiles[x][y].sta == Tile.Status.wall) {
                    res[x][y] = Tileset.WALL;
                } else if (tiles[x][y].sta == Tile.Status.eatenBean) {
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

    public int getNumEaten() {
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

    public void checkBeanCollision() {
        int px = pacman.getX();
        int py = pacman.getY();

        if (tiles[px][py].sta == Tile.Status.notEatenBean) {
            if (tiles[px][py].isHealthBean()) {
                pacman.decreaseHealth(1);
                tiles[px][py].setHealthBean(false);
            } else {
                numEaten++;
            }
            tiles[px][py].sta = Tile.Status.eatenBean;
        }
        if (numBean == getNumEaten()) {
            gameOver = true;
            winLose = true;
        }
    }

    public void checkEnemyCollision() {
        int px = pacman.getX();
        int py = pacman.getY();

        for (Enemy e : enemies) {
            if (e.getX() == px && e.getY() == py) {
                pacman.decreaseHealth(-1);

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
        out.println(pacman.getX() + "," + pacman.getY() + "," + pacman.getHealth() + "," + getScore() + "," + numBean);
        out.println("ENEMIES");
        for (Enemy e : enemies) {
            out.println(e.serialize());
        }
        out.println("LEVEL");
        out.println(level);
        out.println("EATENBEAN");
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (tiles[i][j].getStatus() == Tile.Status.eatenBean) {
                    out.println(i + "," + j);
                }
            }
        }
        out.println("HEALTHBEAN");
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (tiles[i][j].getStatus() == Tile.Status.notEatenBean && tiles[i][j].isHealthBean()) {
                    out.println(i + "," + j);
                }
            }
        }

        out.close();
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int i) {
        level = i;
    }
}
