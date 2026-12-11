package org.tauasa.apps.photomosaic;

import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Before/after view: the original image to the left of a draggable divider, the mosaic
 * made from it to the right. Both cover the same area, so each point lines up with its
 * counterpart and dragging only changes how much of each one shows.
 */
final class CompareView extends Pane {

    /** Width of the strip that can be grabbed; the visible line is much thinner. */
    private static final double HANDLE_WIDTH = 34;

    /** Sets the size of the whole view. The original is stretched to match it. */
    private final ImageView mosaicView = new ImageView();
    private final ImageView originalView = new ImageView();
    private final Rectangle mosaicClip = new Rectangle();
    private final Rectangle originalClip = new Rectangle();
    private final StackPane divider = new StackPane();

    /** Divider position as a fraction of the width, so it survives zooming. */
    private double position = 0.5;
    /** Where on the divider it was grabbed, so it doesn't jump to the pointer. */
    private double grabOffset;

    CompareView() {
        mosaicView.setPreserveRatio(true);
        mosaicView.setClip(mosaicClip);
        originalView.setClip(originalClip);

        Region line = new Region();
        line.getStyleClass().add("compare-line");
        // Shapes rather than a Label: controls need a running toolkit, which CI hasn't got.
        SVGPath arrows = new SVGPath();
        arrows.setContent("M-4,-5 L-9,0 L-4,5 Z M4,-5 L9,0 L4,5 Z");
        arrows.getStyleClass().add("compare-arrows");
        StackPane grip = new StackPane(arrows);
        grip.getStyleClass().add("compare-grip");
        divider.getChildren().addAll(line, grip);
        divider.setCursor(Cursor.H_RESIZE);
        divider.setVisible(false);

        // Consumed so the surrounding ScrollPane doesn't pan at the same time.
        divider.setOnMousePressed(e -> {
            grabOffset = sceneToLocal(e.getSceneX(), e.getSceneY()).getX() - dividerX();
            e.consume();
        });
        divider.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                moveDividerTo(sceneToLocal(e.getSceneX(), e.getSceneY()).getX() - grabOffset);
            }
            e.consume();
        });
        divider.setOnMouseReleased(MouseEvent::consume);

        getChildren().addAll(mosaicView, originalView, divider);
    }

    /** Show a new pair, with the divider back in the middle. */
    void show(Image original, Image mosaic) {
        originalView.setImage(original);
        mosaicView.setImage(mosaic);
        divider.setVisible(true);
        position = 0.5;
        requestLayout();
    }

    /** The view whose fit width sets the size of the whole comparison, for zooming. */
    ImageView sizingView() {
        return mosaicView;
    }

    /** Divider position: 0 shows only the mosaic, 1 only the original. */
    double position() {
        return position;
    }

    private double contentWidth() {
        return mosaicView.getLayoutBounds().getWidth();
    }

    private double contentHeight() {
        return mosaicView.getLayoutBounds().getHeight();
    }

    private double dividerX() {
        return contentWidth() * position;
    }

    private void moveDividerTo(double x) {
        double w = contentWidth();
        if (w <= 0) return;
        position = Math.max(0, Math.min(1, x / w));
        requestLayout();
    }

    @Override
    protected double computePrefWidth(double height) {
        return contentWidth();
    }

    @Override
    protected double computePrefHeight(double width) {
        return contentHeight();
    }

    @Override
    protected void layoutChildren() {
        double w = contentWidth();
        double h = contentHeight();
        double x = dividerX();

        mosaicView.relocate(0, 0);
        originalView.relocate(0, 0);
        originalView.setFitWidth(w);
        originalView.setFitHeight(h);

        // Both are clipped, so a transparent original doesn't let the mosaic show through.
        originalClip.setWidth(x);
        originalClip.setHeight(h);
        mosaicClip.setX(x);
        mosaicClip.setWidth(w - x);
        mosaicClip.setHeight(h);

        divider.resizeRelocate(x - HANDLE_WIDTH / 2, 0, HANDLE_WIDTH, h);
    }
}
