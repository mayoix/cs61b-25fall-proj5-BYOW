package core;

//import java.util.StringJoiner;

/**
 * Author: Sherlyn Zheng
 * Date: 2025/11/18
 */

/** Represents an enemy in the maze. */
public class Enemy {
    private int x;
    private int y;

    public Enemy(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }

    public void move(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public String serialize() {
        return x + "," + y;
    }

    public static Enemy deserialize(String line) {
        String[] parts = line.split(",");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        return new Enemy(x, y);
    }
}

