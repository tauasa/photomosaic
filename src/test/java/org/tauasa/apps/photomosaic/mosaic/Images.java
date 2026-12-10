package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;

/** Made-up images for the tests, and a check on the colour of a block of pixels. */
final class Images {

    private Images() {
    }

    static BufferedImage solid(Color color) {
        return solid(64, 64, color);
    }

    static BufferedImage solid(int w, int h, Color color) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, w, h);
        g.dispose();
        return img;
    }

    /** One block of blockSize x blockSize pixels per colour, laid out as the array is. */
    static BufferedImage blocks(int blockSize, Color[][] grid) {
        BufferedImage img = new BufferedImage(
                grid[0].length * blockSize, grid.length * blockSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                g.setColor(grid[y][x]);
                g.fillRect(x * blockSize, y * blockSize, blockSize, blockSize);
            }
        }
        g.dispose();
        return img;
    }

    /** Every pixel of the w x h block at (x, y) is the colour, give or take tolerance per channel. */
    static void assertBlock(BufferedImage img, int x, int y, int w, int h, Color want, int tolerance) {
        for (int py = y; py < y + h; py++) {
            for (int px = x; px < x + w; px++) {
                Color got = new Color(img.getRGB(px, py));
                if (Math.abs(got.getRed() - want.getRed()) > tolerance
                        || Math.abs(got.getGreen() - want.getGreen()) > tolerance
                        || Math.abs(got.getBlue() - want.getBlue()) > tolerance) {
                    fail("pixel (" + px + "," + py + ") is " + got + ", wanted " + want);
                }
            }
        }
    }
}
