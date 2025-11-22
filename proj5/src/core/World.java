package core;
import edu.princeton.cs.algs4.In;

import javax.swing.*;
import java.util.*;


public class World {
    public long randomSeed;
    Random randGenerator;
    public final int width;
    public final int height;
    public int numEaten;
    public int numBean;
    public final int numRooms;
    public final int worldSize;
    public final int avgRoomSize;
    public int totalRoomSize;
    public class tile {

        public enum status {
            wall,
            emptySpace,
            notEatenBean,
            eatenBean;
        }
        status sta;
        public tile(status s) {
            sta = s;
        }

        public status getStatus() {
            return sta;
        }
    }
    public class point {
        coordinate cor;
        int g;
        int h;
        public point(int x, int y, int g, int h) {
            cor = new coordinate(x, y);
            this.g = g;
            this.h = h;
        }
    }
    public class room {
        public int x_cor;
        public int y_cor;
        public int halfWid;
        public int halfHei;
        public room(int x, int y, int halfWid, int halfHei) {
            x_cor = x;
            y_cor = y;
            this.halfWid = halfWid;
            this.halfHei = halfHei;
        }
    }
    public class coordinate {
        int x;
        int y;
        public coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
    public int heuristic (coordinate p1, coordinate p2) {
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
    }
    public Set<coordinate> findPath(coordinate a, coordinate b) {
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        int[][] g = new int[width][height];
        int[][] h = new int[width][height];
        boolean[][] visited = new boolean[width][height];
        coordinate[][] parent = new coordinate[width][height];
        Comparator<coordinate> coordComparator = new Comparator<coordinate>() {
            @Override
            public int compare(coordinate c1, coordinate c2) {
                int f1 = g[c1.x][c1.y] + h[c1.x][c1.y];
                int f2 = g[c2.x][c2.y] + h[c2.x][c2.y];
                if(f1 < f2) {
                    return -1;
                } else if (f1 == f2) {
                    return 0;
                } else {
                    return 1;
                }
            }
        };
        PriorityQueue<coordinate> relax = new PriorityQueue<>(coordComparator);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                g[i][j] = Integer.MAX_VALUE;
                h[i][j] = heuristic(new coordinate(i,j), b);
                visited[i][j] = false;
                parent[i][j] = null;
            }
        }
        g[a.x][a.y] = 0;
        relax.add(a);
        while(!relax.isEmpty()) {
            coordinate curCor = relax.remove();
            if (visited[curCor.x][curCor.y]) {
                continue;
            }
            visited[curCor.x][curCor.y] = true;
            if (curCor.x == b.x && curCor.y == b.y) {
                break;
            }
            for (int i = 0; i < 4; i++) {
                if (curCor.x + dx[i] < 0 || curCor.y + dy[i] < 0 || curCor.x + dx[i] >= width ||curCor.y + dy[i] >= height) {
                    continue;
                }
                if (visited[curCor.x + dx[i]][curCor.y + dy[i]]) {
                    continue;
                }
                int tentativeG = g[curCor.x][curCor.y] + 1;

                if (tentativeG < g[curCor.x + dx[i]][curCor.y + dy[i]]) {
                    g[curCor.x + dx[i]][curCor.y + dy[i]] = tentativeG;
                    parent[curCor.x + dx[i]][curCor.y + dy[i]] = curCor;
                    relax.add(new coordinate(curCor.x + dx[i],curCor.y + dy[i]));
                }
            }
        }
        Set<coordinate> path = new HashSet<>();
        coordinate cur = b;
        while (cur != null) {
            path.add(cur);
            cur = parent[cur.x][cur.y];
        }
        return path;
    }
    public boolean isGoodDistance(room a, room b) {
        if (Math.abs(a.x_cor - b.x_cor) - a.halfWid - b.halfWid >= 0 || Math.abs(a.y_cor - b.y_cor) - a.halfHei - b.halfHei >= 0) {
            return Math.abs(a.x_cor - b.x_cor) - a.halfWid - b.halfWid > 2 || Math.abs(a.y_cor - b.y_cor) - a.halfHei - b.halfHei > 2;
        }
        return false;
    }
    public boolean isInBoundary(room test) {
        return test.x_cor + test.halfWid <= width - 3 && test.x_cor - test.halfWid >= 2 && test.y_cor + test.halfHei <= height - 3 && test.y_cor - test.halfHei >= 2;
    }
    public Set<room> rooms;
    public tile[][] tiles;
    public World(long inputSeed) {
        randomSeed = inputSeed;
        randGenerator = new Random(randomSeed);
        numRooms = randGenerator.nextInt(20, 30);//房间数量是否要硬编码？
        width = randGenerator.nextInt(30, 60);
        height = randGenerator.nextInt(40, 70);
        tiles = new tile[width][height];
        worldSize = height * width;
        rooms = new HashSet<>();
        avgRoomSize = (int) Math.sqrt(worldSize / (double) numRooms);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
            tiles[i][j] = new tile(tile.status.emptySpace);
            }
        }
        for (int i = 0; i < numRooms; i++) {
            int attempt = 0;
            while(true) {
                attempt++;
                int x = randGenerator.nextInt(width);
                int y = randGenerator.nextInt(height);
                int maxBound = (int) Math.min((int) (1.3 * avgRoomSize), (int) (Math.min(width, height) / 2)) / 2;
                int minBound = (int) Math.max(3, (int) (0.7 * avgRoomSize)) / 2;
                int halfWid = randGenerator.nextInt(minBound, maxBound + 1);
                int halfHei = randGenerator.nextInt(minBound, maxBound + 1);
                room standByRoom = new room(x, y, halfWid, halfHei);
                boolean isGood = true;
                for (room testRoom : rooms) {
                    if (!isGoodDistance(testRoom, standByRoom)) {
                        isGood = false;
                        break;
                    }
                }
                if (!isInBoundary(standByRoom)){
                    isGood = false;
                }
                if(isGood) {
                    rooms.add(standByRoom);

                    break;
                }
                if(attempt > 100) {
                    break;
                }
            }
        }
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (room r : rooms) {
                    if (Math.abs(i - r.x_cor) <= r.halfWid && Math.abs(j - r.y_cor) <= r.halfHei) {
                        tiles[i][j].sta = tile.status.notEatenBean;
                        break;
                    }
                }
            }
        }
        List<room> roomList = new ArrayList<>(rooms);
        Collections.shuffle(roomList, randGenerator); // 随机顺序
        for (int i = 1; i < roomList.size(); i++) {
            room r1 = roomList.get(i - 1);
            room r2 = roomList.get(i);
            Set<coordinate> curr = findPath(new coordinate(r1.x_cor, r1.y_cor), new coordinate(r2.x_cor, r2.y_cor));
            for (coordinate p : curr) {
                tiles[p.x][p.y].sta = tile.status.notEatenBean;
            }
        }
    }
}
