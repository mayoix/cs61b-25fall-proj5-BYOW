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
            World test = new World((int)(seed % Integer.MAX_VALUE));
            ter.initialize(test.width, test.height);

            // initialize tiles
            TETile[][] world = new TETile[test.width][test.height];
            for (int x = 0; x < test.width; x++) {
                for (int y = 0; y < test.height; y++) {
                    if (test.tiles[x][y].getStatus() == World.tile.status.notEatenBean) {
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
                            if (test.tiles[x + 1][y].getStatus() == World.tile.status.notEatenBean) {
                                world[x][y] = Tileset.WALL;
                            }
                        }
                        if (x - 1 >= 0) {
                            if (test.tiles[x - 1][y].getStatus() == World.tile.status.notEatenBean) {
                                world[x][y] = Tileset.WALL;
                            }
                        }
                        if (y + 1 < test.height) {
                            if (test.tiles[x][y + 1].getStatus() == World.tile.status.notEatenBean) {
                                world[x][y] = Tileset.WALL;
                            }
                            if (y - 1 >= 0) {
                                if (test.tiles[x][y - 1].getStatus() == World.tile.status.notEatenBean) {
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

