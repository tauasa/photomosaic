package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MosaicEngineTest {

    private final MosaicEngine engine = new MosaicEngine();

    private static TileLibrary library(Color... colors) {
        TileLibrary library = new TileLibrary();
        for (Color c : colors) {
            library.add(TileLibrary.fromImage(c.toString(), Images.solid(c)));
        }
        return library;
    }

    private static MosaicConfig grid(int cols, int rows, int cellW, int cellH) {
        return new MosaicConfig(cols, rows, cellW, cellH, 0f, 0);
    }

    private static int[] pixels(BufferedImage img) {
        return img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
    }

    @Test
    void eachCellShowsTheTileNearestItsPartOfTheTarget() {
        // 3 across and 2 down, with cells that aren't square, so a swapped axis shows.
        Color[][] grid = {
                {Color.RED, Color.GREEN, Color.BLUE},
                {Color.WHITE, Color.BLACK, Color.YELLOW}};
        TileLibrary tiles = library(
                Color.YELLOW, Color.BLACK, Color.WHITE, Color.BLUE, Color.GREEN, Color.RED);

        BufferedImage out = engine.generate(Images.blocks(50, grid), tiles, grid(3, 2, 10, 6), null);

        assertEquals(30, out.getWidth());
        assertEquals(12, out.getHeight());
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                Images.assertBlock(out, col * 10, row * 6, 10, 6, grid[row][col], 0);
            }
        }
    }

    @Test
    void aTileIsShownWholeInItsCell() {
        TileLibrary tiles = new TileLibrary();
        tiles.add(TileLibrary.fromImage("t", Images.blocks(64, new Color[][]{
                {Color.RED, Color.GREEN},
                {Color.BLUE, Color.WHITE}})));

        BufferedImage out = engine.generate(Images.solid(Color.GRAY), tiles, grid(2, 1, 32, 32), null);

        for (int left : new int[]{0, 32}) {
            // The middle of each quarter, clear of the blended edges.
            Images.assertBlock(out, left + 4, 4, 8, 8, Color.RED, 2);
            Images.assertBlock(out, left + 20, 4, 8, 8, Color.GREEN, 2);
            Images.assertBlock(out, left + 4, 20, 8, 8, Color.BLUE, 2);
            Images.assertBlock(out, left + 20, 20, 8, 8, Color.WHITE, 2);
        }
    }

    @Test
    void theLargestCellTheAppOffersIsFilled() {
        BufferedImage out = engine.generate(
                Images.solid(Color.RED), library(Color.RED), grid(2, 2, 128, 128), null);

        Images.assertBlock(out, 0, 0, 256, 256, Color.RED, 0);
    }

    @Test
    void aTargetSmallerThanTheGridStillFillsEveryCell() {
        BufferedImage out = engine.generate(
                Images.solid(1, 1, Color.RED), library(Color.RED), grid(4, 3, 8, 8), null);

        Images.assertBlock(out, 0, 0, 32, 24, Color.RED, 0);
    }

    @Test
    void noBlendLeavesTheTilesAsTheyAre() {
        BufferedImage out = engine.generate(Images.solid(Color.WHITE), library(Color.BLACK),
                new MosaicConfig(2, 2, 8, 8, 0f, 0), null);

        Images.assertBlock(out, 0, 0, 16, 16, Color.BLACK, 0);
    }

    @Test
    void blendMixesInTheTargetColourByThatMuch() {
        // Neither is black, the canvas's own colour, so a tile drawn too faintly shows.
        BufferedImage out = engine.generate(Images.solid(new Color(200, 100, 40)), library(Color.WHITE),
                new MosaicConfig(2, 2, 8, 8, 0.25f, 0), null);

        // Three quarters white, one quarter target.
        Images.assertBlock(out, 0, 0, 16, 16, new Color(241, 216, 201), 2);
    }

    @Test
    void fullBlendShowsOnlyTheTargetColourOfEachCell() {
        Color[][] grid = {{Color.RED, Color.BLUE}};

        BufferedImage out = engine.generate(Images.blocks(40, grid), library(Color.BLACK),
                new MosaicConfig(2, 1, 8, 8, 1f, 0), null);

        Images.assertBlock(out, 0, 0, 8, 8, Color.RED, 0);
        Images.assertBlock(out, 8, 0, 8, 8, Color.BLUE, 0);
    }

    @Test
    void theRepeatPenaltyVariesTheTilesInAFlatArea() {
        Color a = new Color(100, 100, 100);
        Color b = new Color(102, 102, 102);

        BufferedImage out = engine.generate(Images.solid(a), library(a, b),
                new MosaicConfig(4, 4, 8, 8, 0f, 250), null);

        int ofB = 0;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                if (out.getRGB(col * 8, row * 8) == b.getRGB()) {
                    ofB++;
                }
            }
        }
        assertEquals(8, ofB);
    }

    @Test
    void generatingAgainGivesTheSameMosaic() {
        BufferedImage target = Images.solid(new Color(100, 100, 100));
        TileLibrary tiles = library(new Color(100, 100, 100), new Color(102, 102, 102));
        // An odd number of cells, so usage carried over from the first run would swap the tiles.
        MosaicConfig cfg = new MosaicConfig(3, 3, 8, 8, 0f, 250);

        BufferedImage first = engine.generate(target, tiles, cfg, null);
        BufferedImage second = engine.generate(target, tiles, cfg, null);

        assertArrayEquals(pixels(first), pixels(second));
    }

    @Test
    void aLibraryCanBeReusedAtABiggerCellSize() {
        TileLibrary tiles = library(Color.RED);
        BufferedImage target = Images.solid(Color.RED);
        engine.generate(target, tiles, grid(2, 2, 8, 8), null);

        BufferedImage out = engine.generate(target, tiles, grid(2, 2, 24, 24), null);

        Images.assertBlock(out, 0, 0, 48, 48, Color.RED, 0);
    }

    @Test
    void theTargetIsLeftAlone() {
        BufferedImage target = Images.blocks(20, new Color[][]{{Color.RED, Color.BLUE}});
        int[] before = pixels(target);

        engine.generate(target, library(Color.BLACK), new MosaicConfig(2, 1, 8, 8, 0.5f, 0), null);

        assertArrayEquals(before, pixels(target));
    }

    @Test
    void progressIsReportedARowAtATimeToTheEnd() {
        List<String> reports = new ArrayList<>();

        engine.generate(Images.solid(Color.RED), library(Color.RED), grid(4, 3, 8, 8),
                (done, total) -> reports.add(done + "/" + total));

        assertEquals(List.of("4/12", "8/12", "12/12"), reports);
    }

    @Test
    void refusesToStartWithNoTiles() {
        assertThrows(IllegalStateException.class,
                () -> engine.generate(Images.solid(Color.RED), new TileLibrary(), grid(1, 1, 8, 8), null));
    }
}
