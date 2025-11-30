package core;

import java.util.StringJoiner;

/**
 * Author: Sherlyn Zheng
 * Date: 2025/11/18
 */

/** Represents the player Pac-Man. */
public class PacMan {
    private int x;
    private int y;
    private int health;

    public PacMan(int x, int y, int health) {
        this.x = x;
        this.y = y;
        this.health = health;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public int getHealth() {
        return health;
    }

    public void move(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public void decreaseHealth(int x) {
        if (health > 0) {
            health += x;
        }
    }

    public String serialize() {
        return x + "," + y + "," + health;
    }

    public static PacMan deserialize(String line) {
        String[] parts = line.split(",");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        int health = Integer.parseInt(parts[2]);
        return new PacMan(x, y, health);
    }
}
