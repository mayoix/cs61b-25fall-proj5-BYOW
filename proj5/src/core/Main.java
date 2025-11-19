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

            // fills in a block 15 tiles wide by 5 tiles ta
            // draws the world to the screen
            ter.renderFrame(world);


    }
}
