package org.tauasa.apps.photomosaic;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AboutDialogTest {

    @Test
    void versionComesFromTheBuild() {
        // A dotted number means Maven filled in app.properties; "dev" or "${...}" means it didn't.
        assertTrue(AboutDialog.VERSION.matches("\\d+\\.\\d+\\.\\d+.*"), "version was " + AboutDialog.VERSION);
    }
}
