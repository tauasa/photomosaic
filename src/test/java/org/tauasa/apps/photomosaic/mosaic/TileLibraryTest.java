package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Color;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class TileLibraryTest {

    private final TileLibrary library = new TileLibrary();

    private void add(String id, int r, int g, int b) {
        library.add(TileLibrary.fromImage(id, Images.solid(new Color(r, g, b))));
    }

    private String nearest(int r, int g, int b) {
        return nearest(r, g, b, 0);
    }

    private String nearest(int r, int g, int b, double repeatPenalty) {
        return library.nearest(new float[]{r, g, b}, repeatPenalty).id();
    }

    @Test
    void picksTheTileClosestInColour() {
        add("red", 255, 0, 0);
        add("green", 0, 255, 0);
        add("blue", 0, 0, 255);

        assertEquals("red", nearest(220, 30, 30));
        assertEquals("green", nearest(30, 220, 30));
        assertEquals("blue", nearest(30, 30, 220));
    }

    @Test
    void aGreenDifferenceCountsForMoreThanABlueOne() {
        // Plain RGB distance would pick the tile that's 40 off over the one that's 45 off.
        add("40 off in green", 128, 168, 128);
        add("45 off in blue", 128, 128, 173);

        assertEquals("45 off in blue", nearest(128, 128, 128));
    }

    @Test
    void redCountsForMoreThanBlueInBrightReds() {
        add("40 off in red", 160, 100, 100);
        add("42 off in blue", 200, 100, 142);

        assertEquals("42 off in blue", nearest(200, 100, 100));
    }

    @Test
    void blueCountsForMoreThanRedInDarkReds() {
        add("42 off in red", 82, 100, 100);
        add("40 off in blue", 40, 100, 140);

        assertEquals("42 off in red", nearest(40, 100, 100));
    }

    @Test
    void withNoPenaltyTheClosestTileIsReusedEveryTime() {
        add("closest", 100, 100, 100);
        add("next", 101, 101, 101);

        for (int i = 0; i < 5; i++) {
            assertEquals("closest", nearest(100, 100, 100));
        }
    }

    @Test
    void thePenaltySpreadsUseAcrossSimilarTiles() {
        add("a", 100, 100, 100);
        add("b", 101, 101, 101);
        add("c", 102, 102, 102);

        List<String> picks = Stream.generate(() -> nearest(100, 100, 100, 250)).limit(6).toList();

        assertEquals(List.of("a", "b", "c", "a", "b", "c"), picks);
    }

    @Test
    void thePenaltyGrowsWithEveryUse() {
        // b is 4 * 20 * 20 = 1600 away, so at 500 a use a wins until it has 4 uses (2000).
        add("a", 100, 100, 100);
        add("b", 100, 120, 100);

        List<String> picks = Stream.generate(() -> nearest(100, 100, 100, 500)).limit(5).toList();

        assertEquals(List.of("a", "a", "a", "a", "b"), picks);
    }

    @Test
    void resettingUsageForgetsThePenalty() {
        add("a", 100, 100, 100);
        add("b", 101, 101, 101);
        nearest(100, 100, 100, 250);

        library.resetUsage();

        assertEquals("a", nearest(100, 100, 100, 250));
    }

    @Test
    void anEmptyLibraryHasNoNearestTile() {
        assertThrows(IllegalStateException.class, () -> nearest(0, 0, 0));
    }

    @Test
    void clearingRemovesEveryTile() {
        add("a", 1, 1, 1);
        add("b", 2, 2, 2);
        assertEquals(2, library.size());

        library.clear();

        assertEquals(0, library.size());
    }
}
