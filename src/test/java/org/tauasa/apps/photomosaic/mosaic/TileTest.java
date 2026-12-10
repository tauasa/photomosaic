package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TileTest {

    @Test
    void itsColourIsTheAverageOfThePhoto() {
        // Left half red, right half blue, in a photo that isn't square.
        Tile tile = new Tile("t", Images.blocks(200, new Color[][]{{Color.RED, Color.BLUE}}));

        assertArrayEquals(new float[]{127.5f, 0, 127.5f}, tile.avgRgb(), 1f);
    }

    // 128 is the largest cell the app offers.
    @ParameterizedTest
    @CsvSource({"8,8", "32,20", "127,128", "128,127", "128,128"})
    void rendersAtTheCellSizeAskedFor(int w, int h) {
        BufferedImage cell = new Tile("t", Images.solid(Color.GREEN)).scaled(w, h);

        assertEquals(w, cell.getWidth());
        assertEquals(h, cell.getHeight());
        Images.assertBlock(cell, 0, 0, w, h, Color.GREEN, 0);
    }

    @ParameterizedTest
    @CsvSource({"32,16", "16,32", "32,32", "128,128"})
    void aNewCellSizeReplacesTheCachedOne(int w, int h) {
        Tile tile = new Tile("t", Images.solid(Color.GREEN));
        tile.scaled(16, 16);

        BufferedImage cell = tile.scaled(w, h);

        assertEquals(w, cell.getWidth());
        assertEquals(h, cell.getHeight());
    }
}
