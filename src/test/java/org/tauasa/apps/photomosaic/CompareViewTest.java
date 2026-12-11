package org.tauasa.apps.photomosaic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.event.Event;
import javafx.event.EventType;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

class CompareViewTest {

    private final CompareView view = new CompareView();
    /** Offset from the scene's origin, as it is in the app beside the control rail. */
    private final Pane parent = new Pane(view);
    private final WritableImage original = new WritableImage(50, 40);
    private final WritableImage mosaic = new WritableImage(400, 200);

    @BeforeEach
    void showPair() {
        view.relocate(300, 60);
        view.show(original, mosaic);
        relayout();
    }

    @Test
    void startsHalfAndHalf() {
        assertSplitAt(200, 400, 200);
    }

    @Test
    void draggingRightShowsMoreOfTheOriginal() {
        drag(200, 300);
        assertSplitAt(300, 400, 200);
    }

    @Test
    void draggingLeftShowsMoreOfTheMosaic() {
        drag(200, 60);
        assertSplitAt(60, 400, 200);
    }

    @Test
    void dividerMovesAsFarAsThePointerWhereverItIsGrabbed() {
        drag(210, 260);
        assertSplitAt(250, 400, 200);
    }

    @Test
    void dividerStopsAtEachEdge() {
        drag(200, 900);
        assertSplitAt(400, 400, 200);
        drag(400, -500);
        assertSplitAt(0, 400, 200);
        drag(0, 100);
        assertSplitAt(100, 400, 200);
    }

    @Test
    void zoomingKeepsTheDividerOnTheSamePartOfThePicture() {
        drag(200, 100);
        view.sizingView().setFitWidth(800);
        relayout();
        assertSplitAt(200, 800, 400);
    }

    @Test
    void newPairPutsTheDividerBackInTheMiddle() {
        drag(200, 390);
        view.show(original, new WritableImage(600, 300));
        relayout();
        assertSplitAt(300, 600, 300);
    }

    @Test
    void onlyThePrimaryButtonMovesTheDivider() {
        fire(MouseEvent.MOUSE_PRESSED, 200, MouseButton.SECONDARY);
        fire(MouseEvent.MOUSE_DRAGGED, 300, MouseButton.SECONDARY);
        relayout();
        assertSplitAt(200, 400, 200);
    }

    @Test
    void dragIsNotPassedOnToTheScrollPane() {
        boolean[] leaked = {false};
        parent.addEventHandler(MouseEvent.ANY, e -> leaked[0] = true);
        drag(200, 300);
        assertFalse(leaked[0]);
    }

    /** The original shows left of {@code x}, the mosaic right of it, and they line up. */
    private void assertSplitAt(double x, double width, double height) {
        ImageView left = imageView(original);
        ImageView right = view.sizingView();
        assertEquals(width, view.prefWidth(-1), 0.01);
        assertEquals(height, view.prefHeight(-1), 0.01);
        assertBounds(0, width, height, left.getLayoutBounds());
        assertBounds(0, width, height, right.getLayoutBounds());
        assertBounds(0, x, height, left.getClip().getLayoutBounds());
        assertBounds(x, width, height, right.getClip().getLayoutBounds());
        Bounds divider = divider().getBoundsInParent();
        assertEquals(x, divider.getCenterX(), 0.01);
        assertEquals(height, divider.getHeight(), 0.01);
        assertTrue(divider().isVisible());
    }

    private static void assertBounds(double minX, double maxX, double height, Bounds b) {
        assertEquals(minX, b.getMinX(), 0.01);
        assertEquals(maxX, b.getMaxX(), 0.01);
        assertEquals(height, b.getHeight(), 0.01);
    }

    private ImageView imageView(WritableImage image) {
        return view.getChildren().stream()
                .filter(n -> n instanceof ImageView v && v.getImage() == image)
                .map(ImageView.class::cast).findFirst().orElseThrow();
    }

    private Node divider() {
        return view.getChildren().stream().filter(n -> !(n instanceof ImageView))
                .findFirst().orElseThrow();
    }

    private void drag(double fromX, double toX) {
        fire(MouseEvent.MOUSE_PRESSED, fromX, MouseButton.PRIMARY);
        fire(MouseEvent.MOUSE_DRAGGED, toX, MouseButton.PRIMARY);
        fire(MouseEvent.MOUSE_RELEASED, toX, MouseButton.PRIMARY);
        relayout();
    }

    private void fire(EventType<MouseEvent> type, double x, MouseButton button) {
        Point2D p = view.localToScene(x, 100);
        boolean primary = button == MouseButton.PRIMARY;
        Event.fireEvent(divider(), new MouseEvent(type, p.getX(), p.getY(), p.getX(), p.getY(),
                button, 1, false, false, false, false, primary, false, !primary,
                false, false, true, null));
    }

    private void relayout() {
        view.autosize();
        view.layout();
    }
}
