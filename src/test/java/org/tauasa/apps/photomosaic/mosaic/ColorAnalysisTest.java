package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Color;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ColorAnalysisTest {

    @Test
    void averageKeepsTheChannelsInRgbOrder() {
        assertArrayEquals(new float[]{10, 20, 30},
                ColorAnalysis.averageRgb(Images.solid(new Color(10, 20, 30))));
    }

    @Test
    void averageWeighsEveryPixelEqually() {
        // One white pixel in four.
        BufferedImage img = Images.blocks(1, new Color[][]{
                {Color.WHITE, Color.BLACK},
                {Color.BLACK, Color.BLACK}});

        assertArrayEquals(new float[]{63.75f, 63.75f, 63.75f}, ColorAnalysis.averageRgb(img));
    }

    @ParameterizedTest
    @ValueSource(ints = {BufferedImage.TYPE_INT_ARGB, BufferedImage.TYPE_3BYTE_BGR, BufferedImage.TYPE_4BYTE_ABGR})
    void averageReadsTheTypesPhotosDecodeTo(int type) {
        BufferedImage img = new BufferedImage(5, 3, type);
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 5; x++) {
                img.setRGB(x, y, new Color(200, 100, 50).getRGB());
            }
        }

        assertArrayEquals(new float[]{200, 100, 50}, ColorAnalysis.averageRgb(img));
    }

    @Test
    void scaleGivesExactlyTheSizeAskedForWhateverTheShape() {
        BufferedImage scaled = ColorAnalysis.scale(Images.solid(300, 100, Color.RED), 40, 70);

        assertEquals(40, scaled.getWidth());
        assertEquals(70, scaled.getHeight());
        Images.assertBlock(scaled, 0, 0, 40, 70, Color.RED, 0);
    }

    @Test
    void shrinkingBlendsFineDetailRatherThanSkippingPixels() {
        // Black and white pixels in alternation. Sampling a few of them would give black or white.
        Color[][] checker = new Color[64][64];
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                checker[y][x] = (x + y) % 2 == 0 ? Color.BLACK : Color.WHITE;
            }
        }

        BufferedImage scaled = ColorAnalysis.scale(Images.blocks(1, checker), 4, 4);

        Images.assertBlock(scaled, 0, 0, 4, 4, new Color(127, 127, 127), 10);
    }

    @ParameterizedTest
    @CsvSource({"0,10", "10,0", "-1,10", "10,-1"})
    void scaleRejectsASizeThatIsNotPositive(int w, int h) {
        BufferedImage img = Images.solid(Color.RED);

        assertThrows(IllegalArgumentException.class, () -> ColorAnalysis.scale(img, w, h));
    }
}
