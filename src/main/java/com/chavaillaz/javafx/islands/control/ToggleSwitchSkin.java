package com.chavaillaz.javafx.islands.control;

import javafx.animation.TranslateTransition;
import javafx.event.EventHandler;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.skin.LabeledSkinBase;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * The skin of a {@link ToggleSwitch}: its text, then its track, at its end, holding the thumb, which slides once the
 * switch is turned. It switches on a click, or on the space key, as a toggle button does.
 */
final class ToggleSwitchSkin extends LabeledSkinBase<ToggleSwitch> {

    /** The gap between the text and the track, in pixels. */
    static final double GAP = 8;

    /** The time the thumb takes to slide from one end of the track to the other. */
    static final Duration SLIDE = Duration.millis(120);

    /** The width of the track unless a stylesheet gives another one, in pixels. */
    static final double TRACK_WIDTH = 28;

    /** The height of the track unless a stylesheet gives another one, in pixels. */
    static final double TRACK_HEIGHT = 16;

    /** The diameter of the thumb unless a stylesheet gives another one, in pixels. */
    static final double THUMB_SIZE = 12;

    private final StackPane track = new StackPane();
    private final StackPane thumb = new StackPane();
    private final TranslateTransition slide = new TranslateTransition(SLIDE, thumb);
    private final EventHandler<MouseEvent> onMouse = this::onMouse;
    private final EventHandler<KeyEvent> onKey = this::onKey;

    ToggleSwitchSkin(ToggleSwitch toggleSwitch) {
        super(toggleSwitch);
        track.getStyleClass().setAll("toggle-switch-track");
        track.setPrefSize(TRACK_WIDTH, TRACK_HEIGHT);
        track.setPadding(new Insets((TRACK_HEIGHT - THUMB_SIZE) / 2));
        thumb.getStyleClass().setAll("toggle-switch-thumb");
        thumb.setPrefSize(THUMB_SIZE, THUMB_SIZE);
        thumb.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(thumb, Pos.CENTER_LEFT);
        track.getChildren().add(thumb);
        updateChildren();
        registerChangeListener(toggleSwitch.selectedProperty(), observable -> slideThumb());
        registerChangeListener(toggleSwitch.focusedProperty(), observable -> {
            if (!toggleSwitch.isFocused()) {
                toggleSwitch.disarm();
            }
        });
    }

    @Override
    public void install() {
        super.install();
        getSkinnable().addEventHandler(MouseEvent.ANY, onMouse);
        getSkinnable().addEventHandler(KeyEvent.ANY, onKey);
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        slide.stop();
        getSkinnable().removeEventHandler(MouseEvent.ANY, onMouse);
        getSkinnable().removeEventHandler(KeyEvent.ANY, onKey);
        super.dispose();
    }

    @Override
    protected void updateChildren() {
        super.updateChildren();
        if (track != null) {
            getChildren().add(track);
        }
    }

    @Override
    protected double computeMinWidth(double height, double top, double right, double bottom, double left) {
        return super.computeMinWidth(height, top, right, bottom, left) + trackWidth();
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        return super.computePrefWidth(height, top, right, bottom, left) + trackWidth();
    }

    @Override
    protected double computeMinHeight(double width, double top, double right, double bottom, double left) {
        return Math.max(super.computeMinHeight(width - trackWidth(), top, right, bottom, left),
                top + snapSizeY(track.minHeight(-1)) + bottom);
    }

    @Override
    protected double computePrefHeight(double width, double top, double right, double bottom, double left) {
        return Math.max(super.computePrefHeight(width - trackWidth(), top, right, bottom, left),
                top + snapSizeY(track.prefHeight(-1)) + bottom);
    }

    @Override
    protected void layoutChildren(double x, double y, double width, double height) {
        double trackWidth = snapSizeX(track.prefWidth(-1));
        double trackHeight = snapSizeY(track.prefHeight(-1));
        double room = trackWidth + (hasLabel() ? GAP : 0);
        layoutLabelInArea(x, y, Math.max(0, width - room), height, getSkinnable().getAlignment());
        track.resize(trackWidth, trackHeight);
        positionInArea(track, x + width - trackWidth, y, trackWidth, height, 0, HPos.LEFT, VPos.CENTER);
        if (slide.getStatus() != TranslateTransition.Status.RUNNING) {
            thumb.setTranslateX(travel());
        }
    }

    /**
     * Gives the distance of the thumb from the start of the track: none while off, all the room of the track once on.
     */
    private double travel() {
        if (!getSkinnable().isSelected()) {
            return 0;
        }
        double room = track.getWidth() - track.snappedLeftInset() - track.snappedRightInset();
        return Math.max(0, room - snapSizeX(thumb.prefWidth(-1)));
    }

    /**
     * Slides the thumb to the end it stands at, unless the switch shows in no window, where it moves at once.
     */
    private void slideThumb() {
        slide.stop();
        Scene scene = getSkinnable().getScene();
        if (track.getWidth() > 0 && scene != null && scene.getWindow() != null && scene.getWindow().isShowing()) {
            slide.setToX(travel());
            slide.playFromStart();
        } else {
            getSkinnable().requestLayout();
        }
    }

    private boolean hasLabel() {
        String text = getSkinnable().getText();
        return text != null && !text.isEmpty() || getSkinnable().getGraphic() != null;
    }

    private double trackWidth() {
        return snapSizeX(track.prefWidth(-1)) + (hasLabel() ? GAP : 0);
    }

    /**
     * Switches on a click of the primary button released over the switch, as a button fires.
     */
    private void onMouse(MouseEvent event) {
        ToggleSwitch toggleSwitch = getSkinnable();
        if (event.getButton() != MouseButton.PRIMARY && event.getEventType() != MouseEvent.MOUSE_EXITED
                && event.getEventType() != MouseEvent.MOUSE_ENTERED) {
            return;
        }
        if (event.getEventType() == MouseEvent.MOUSE_PRESSED) {
            if (toggleSwitch.isFocusTraversable()) {
                toggleSwitch.requestFocus();
            }
            toggleSwitch.arm();
        } else if (event.getEventType() == MouseEvent.MOUSE_RELEASED) {
            if (toggleSwitch.isArmed()) {
                toggleSwitch.disarm();
                toggleSwitch.fire();
            }
        } else if (event.getEventType() == MouseEvent.MOUSE_EXITED) {
            toggleSwitch.disarm();
        } else if (event.getEventType() == MouseEvent.MOUSE_ENTERED && event.isPrimaryButtonDown()) {
            toggleSwitch.arm();
        }
    }

    /**
     * Switches on the space key released, as a button fires.
     */
    private void onKey(KeyEvent event) {
        if (event.getCode() != KeyCode.SPACE) {
            return;
        }
        ToggleSwitch toggleSwitch = getSkinnable();
        if (event.getEventType() == KeyEvent.KEY_PRESSED) {
            toggleSwitch.arm();
            event.consume();
        } else if (event.getEventType() == KeyEvent.KEY_RELEASED) {
            if (toggleSwitch.isArmed()) {
                toggleSwitch.disarm();
                toggleSwitch.fire();
            }
            event.consume();
        }
    }
}
