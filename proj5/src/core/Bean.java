package core;
// import java.util.StringJoiner;

/**
 * Author: Sherlyn Zheng
 * Date: 2025/11/18
 */

/** Represents a single bean in the maze. */
public class Bean {
    private final int x;
    private final int y;
    private boolean eaten;

    public Bean(int x, int y) {
        this.x = x;
        this.y = y;
        this.eaten = false;
    }

    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
    public boolean isEaten() {
        return eaten;
    }
    public void eat() {
        eaten = true;
    }

    public String serialize() {
        return x + "," + y + "," + eaten;
    }

    public static Bean deserialize(String line) {
        String[] parts = line.split(",");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        boolean eaten = Boolean.parseBoolean(parts[2]);
        Bean b = new Bean(x, y);
        if (eaten) {
            b.eat();
        }
        return b;
    }
}
