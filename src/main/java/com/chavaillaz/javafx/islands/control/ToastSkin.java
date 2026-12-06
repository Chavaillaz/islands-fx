package com.chavaillaz.javafx.islands.control;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Skin;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.util.Subscription;

import com.chavaillaz.javafx.islands.icon.IconView;

/**
 * The skin of a {@link Toast}: the icon of its tone before its text, in a row carrying the style classes of the toast
 * and the pseudo-class of its tone. A click hides it; the mouse resting on it stops its timer.
 */
final class ToastSkin implements Skin<Toast> {

    /** The widest the text gets before wrapping, in pixels. */
    static final double MAX_TEXT_WIDTH = 480;

    private final Toast toast;
    private final IconView icon = new IconView();
    private final Label text = new Label();
    private final HBox row = new HBox(icon, text);
    private final ListChangeListener<String> followStyleClasses = change -> showStyleClasses();
    private Subscription following = Subscription.EMPTY;

    ToastSkin(Toast toast) {
        this.toast = toast;
        icon.getStyleClass().add("toast-icon");
        text.getStyleClass().add("toast-text");
        text.setMnemonicParsing(false);
        text.setWrapText(true);
        text.setMaxWidth(MAX_TEXT_WIDTH);
        text.textProperty().bind(toast.textProperty());
        row.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> toast.hide());
    }

    @Override
    public void install() {
        showStyleClasses();
        toast.getStyleClass().addListener(followStyleClasses);
        following = toast.toneProperty().subscribe(tone -> showTone())
                .and(row.hoverProperty().subscribe((wasHovered, hovered) -> {
                    if (hovered) {
                        toast.pauseTimer();
                    } else if (toast.isShowing()) {
                        toast.restartTimer();
                    }
                }));
    }

    @Override
    public Toast getSkinnable() {
        return toast;
    }

    @Override
    public Node getNode() {
        return row;
    }

    @Override
    public void dispose() {
        toast.getStyleClass().removeListener(followStyleClasses);
        following.unsubscribe();
        text.textProperty().unbind();
        row.getChildren().clear();
    }

    private void showStyleClasses() {
        row.getStyleClass().setAll(toast.getStyleClass());
    }

    private void showTone() {
        Tone tone = toast.getTone();
        for (Tone each : Tone.values()) {
            row.pseudoClassStateChanged(each.pseudoClass(), each == tone);
        }
        icon.setIcon(tone.icon());
    }
}
