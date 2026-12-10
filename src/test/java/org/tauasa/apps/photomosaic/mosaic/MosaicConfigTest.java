package org.tauasa.apps.photomosaic.mosaic;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MosaicConfigTest {

    @Test
    void outputIsTheGridTimesTheCell() {
        MosaicConfig cfg = new MosaicConfig(3, 5, 7, 11, 0f, 0);

        assertEquals(21, cfg.outputWidth());
        assertEquals(55, cfg.outputHeight());
    }

    @ParameterizedTest
    @CsvSource({"0,1,1,1", "1,0,1,1", "1,1,0,1", "1,1,1,0", "-1,1,1,1", "1,-1,1,1", "1,1,-1,1", "1,1,1,-1"})
    void rejectsAGridOrCellThatIsNotPositive(int cols, int rows, int cellW, int cellH) {
        assertThrows(IllegalArgumentException.class, () -> new MosaicConfig(cols, rows, cellW, cellH, 0f, 0));
    }

    @ParameterizedTest
    @ValueSource(floats = {-0.01f, 1.01f})
    void rejectsABlendOutsideZeroToOne(float blend) {
        assertThrows(IllegalArgumentException.class, () -> new MosaicConfig(1, 1, 1, 1, blend, 0));
    }

    @ParameterizedTest
    @ValueSource(floats = {0f, 1f})
    void allowsABlendOfExactlyZeroOrOne(float blend) {
        assertDoesNotThrow(() -> new MosaicConfig(1, 1, 1, 1, blend, 0));
    }

    @Test
    void theDefaultsAreValid() {
        assertDoesNotThrow(MosaicConfig::defaults);
    }
}
