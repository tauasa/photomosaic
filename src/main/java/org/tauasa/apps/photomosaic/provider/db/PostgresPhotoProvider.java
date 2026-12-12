package org.tauasa.apps.photomosaic.provider.db;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Window;
import org.tauasa.apps.photomosaic.Theme;
import org.tauasa.apps.photomosaic.provider.Dialogs;
import org.tauasa.apps.photomosaic.provider.Fx;
import org.tauasa.apps.photomosaic.provider.PhotoProvider;
import org.tauasa.apps.photomosaic.provider.PhotoRef;
import org.tauasa.apps.photomosaic.provider.ProgressSink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reloads tiles previously saved to Postgres (e.g. by {@link
 * org.tauasa.apps.photomosaic.provider.google.GooglePhotoProvider}). The user picks a saved
 * collection — or all of them — and those images come back as tiles, no network required. The
 * same dialog deletes a saved collection.
 */
public final class PostgresPhotoProvider implements PhotoProvider {

    private static final String ALL = "All saved photos";

    private final PhotoStore store;

    public PostgresPhotoProvider(PhotoStore store) {
        this.store = store;
    }

    @Override
    public String displayName() {
        return "Saved (Postgres)";
    }

    /** What the user chose in the saved-photos dialog. */
    private record Choice(String collection, boolean delete) {
    }

    @Override
    public List<PhotoRef> select(Window owner, ProgressSink progress) throws Exception {
        if (!store.isConfigured()) {
            Dialogs.warn(owner, "No database configured",
                    "Set PHOTOMOSAIC_DB_URL / _USER / _PASSWORD, or create ~/.photomosaic/db.properties. "
                            + "See the README.");
            return List.of();
        }
        store.init();

        // Back to the list after each delete, until something is loaded or the dialog is closed.
        while (true) {
            List<PhotoStore.Collection> collections = store.collections();
            if (collections.isEmpty()) {
                Dialogs.info(owner, "Nothing saved yet",
                        "Import photos from Google Photos first — they're saved here automatically for reuse.");
                return List.of();
            }

            Choice choice = Fx.call(() -> choose(owner, collections));
            if (choice == null) {
                return List.of();
            }
            if (!choice.delete()) {
                progress.status("Loading saved photos\u2026");
                return store.refs(choice.collection());
            }

            int count = collections.stream()
                    .filter(c -> c.name().equals(choice.collection()))
                    .mapToInt(PhotoStore.Collection::count).sum();
            if (Fx.call(() -> confirmDelete(owner, choice.collection(), count))) {
                progress.status("Deleting \u201c" + choice.collection() + "\u201d\u2026");
                store.delete(choice.collection());
            }
        }
    }

    /** Pick a collection (or all of them) to load, or one collection to delete. */
    private static Choice choose(Window owner, List<PhotoStore.Collection> collections) {
        int total = collections.stream().mapToInt(PhotoStore.Collection::count).sum();
        Map<String, String> labelToCollection = new LinkedHashMap<>();
        String allLabel = ALL + " (" + total + ")";
        labelToCollection.put(allLabel, null);
        for (PhotoStore.Collection c : collections) {
            labelToCollection.put(c.name() + " (" + c.count() + ")", c.name());
        }

        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll(labelToCollection.keySet());
        box.getSelectionModel().selectFirst();
        box.setMaxWidth(Double.MAX_VALUE);
        HBox row = new HBox(10, new Label("Collection:"), box);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(box, Priority.ALWAYS);

        ButtonType load = new ButtonType("Load", ButtonBar.ButtonData.OK_DONE);
        ButtonType delete = new ButtonType("Delete\u2026", ButtonBar.ButtonData.LEFT);
        Dialog<Choice> dialog = new Dialog<>();
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.setTitle("Photomosaic");
        dialog.setHeaderText("Load saved photos");
        dialog.getDialogPane().setContent(row);
        dialog.getDialogPane().getButtonTypes().addAll(delete, ButtonType.CANCEL, load);
        // Only one collection at a time can be deleted, never all of them at once.
        dialog.getDialogPane().lookupButton(delete).disableProperty()
                .bind(box.getSelectionModel().selectedIndexProperty().isEqualTo(0));
        dialog.setResultConverter(button -> {
            String collection = labelToCollection.get(box.getValue());
            if (button == load) {
                return new Choice(collection, false);
            }
            if (button == delete && collection != null) {
                return new Choice(collection, true);
            }
            return null;
        });
        Theme.apply(dialog.getDialogPane());
        return dialog.showAndWait().orElse(null);
    }

    private static boolean confirmDelete(Window owner, String collection, int count) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        if (owner != null) {
            confirm.initOwner(owner);
        }
        confirm.setTitle("Photomosaic");
        confirm.setHeaderText("Delete \u201c" + collection + "\u201d?");
        confirm.setContentText("This deletes its " + count + " saved photo" + (count == 1 ? "" : "s")
                + " from your database, and can't be undone. Your Google Photos library isn't affected,"
                + " and tiles already added stay until you clear them.");
        ButtonType delete = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        confirm.getButtonTypes().setAll(ButtonType.CANCEL, delete);
        // Cancel is the default, so pressing Return doesn't delete anything.
        ((Button) confirm.getDialogPane().lookupButton(delete)).setDefaultButton(false);
        ((Button) confirm.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        Theme.apply(confirm.getDialogPane());
        return confirm.showAndWait().orElse(ButtonType.CANCEL) == delete;
    }
}
