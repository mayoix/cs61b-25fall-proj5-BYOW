package demo;

import core.World;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

/**
 * Author: Sherlyn Zheng
 * Date: 2025/11/19
 */
public class RandomWorldSubmissionDemo {
    public static void main(String[] args) {
        long[] seeds = {
                4653753971012463776L,
                8564190249642000857L,
                151270374559755512L,
                4871228249813837182L,
                6791329836165746813L,
        };

        int maxWidth = 70;
        int maxHeight = 80;
        TERenderer ter = new TERenderer();
        ter.initialize(maxWidth, maxHeight);

        for (long seed : seeds) {
            World test = new World(seed);
            TETile[][] map = test.generateWorld(true);
            ter.renderFrame(map);
            System.out.println("World generated with seed: " + seed);
            System.out.println("Press Enter to generate the next world");
            try {
                System.in.read();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        System.out.println("All 5 worlds rendered.");
    }
}

