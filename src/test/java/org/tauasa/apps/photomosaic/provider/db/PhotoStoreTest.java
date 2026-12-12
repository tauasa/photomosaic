package org.tauasa.apps.photomosaic.provider.db;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Runs against a real Postgres named by {@code PHOTOMOSAIC_TEST_DB_URL}, and is skipped
 * without one. CI always sets it. Each test works only in collections it made up, and deletes
 * them afterwards, but use a throwaway database anyway.
 */
class PhotoStoreTest {

    private PhotoStore store;
    private final String run = "test-" + UUID.randomUUID();
    private final String beach = run + " beach";
    private final String city = run + " city";

    @BeforeEach
    void connect() throws SQLException {
        String url = System.getenv("PHOTOMOSAIC_TEST_DB_URL");
        assumeTrue(url != null && !url.isBlank(), "PHOTOMOSAIC_TEST_DB_URL isn't set");
        store = new PhotoStore(new DbConfig(url, null, null));
        store.init();
    }

    @AfterEach
    void cleanUp() throws SQLException {
        if (store != null) {
            store.delete(beach);
            store.delete(city);
        }
    }

    @Test
    void deletingACollectionRemovesItsPhotos() throws SQLException {
        save(beach, 3);

        assertEquals(3, store.delete(beach));
        assertEquals(0, count(beach));
        assertEquals(List.of(), store.refs(beach));
    }

    @Test
    void deletingACollectionLeavesTheOthersAlone() throws SQLException {
        save(beach, 2);
        List<String> cityIds = save(city, 2);

        store.delete(beach);

        assertEquals(2, count(city));
        assertArrayEquals(new byte[] {1}, store.data(cityIds.get(0)));
    }

    @Test
    void deletingADeletedCollectionDoesNothing() throws SQLException {
        save(beach, 1);
        store.delete(beach);

        assertEquals(0, store.delete(beach));
    }

    @Test
    void aBlankNameIsNeverReadAsEverything() throws SQLException {
        save(beach, 1);

        assertThrows(IllegalArgumentException.class, () -> store.delete(""));
        assertThrows(IllegalArgumentException.class, () -> store.delete("  "));
        assertThrows(IllegalArgumentException.class, () -> store.delete(null));
        assertEquals(1, count(beach));
    }

    @Test
    void aNameIsMatchedExactlyNotAsAPattern() throws SQLException {
        save(beach, 1);

        assertEquals(0, store.delete(run + "%"));
        assertEquals(0, store.delete(beach.toUpperCase()));
        assertEquals(1, count(beach));
    }

    private List<String> save(String collection, int n) throws SQLException {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ids.add(store.save(collection, "photo" + i + ".jpg", "image/jpeg", new byte[] {1}));
        }
        return ids;
    }

    private int count(String collection) throws SQLException {
        return store.collections().stream()
                .filter(c -> c.name().equals(collection))
                .mapToInt(PhotoStore.Collection::count).sum();
    }
}
