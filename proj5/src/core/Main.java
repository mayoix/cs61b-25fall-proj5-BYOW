package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

public class Main {
    public static void main(String[] args) {
        // initialize the tile rendering engine with a window of size WIDTH x HEIGHT
        TERenderer ter = new TERenderer();
        World test = new World(1);
        ter.initialize(test.width, test.height);

        // initialize tiles
        TETile[][] world = new TETile[test.width][test.height];
        for (int x = 0; x < test.width; x++) {
            for (int y = 0; y < test.height; y++) {
                if (test.tiles[x][y].sta == World.tile.status.notEatenBean) {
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
                        if (test.tiles[x + 1][y].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                    }
                    if (x - 1 >= 0) {
                        if (test.tiles[x - 1][y].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                    }
                    if (y + 1 < test.height) {
                        if (test.tiles[x][y + 1].sta == World.tile.status.notEatenBean) {
                            world[x][y] = Tileset.WALL;
                        }
                        if (y - 1 >= 0) {
                            if (test.tiles[x][y - 1].sta == World.tile.status.notEatenBean) {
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
    }
}
