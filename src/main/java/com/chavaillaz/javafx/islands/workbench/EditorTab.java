package com.chavaillaz.javafx.islands.workbench;

import java.util.function.BooleanSupplier;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.control.Tab;

import org.jspecify.annotations.Nullable;

/**
 * A tab of {@link ContentTabs} showing an item the user edits, such as a document: it can be pinned, and tells whether
 * it holds changes not saved.
 * <p>
 * A pinned tab stands after the tabs pinned before it, a pin standing for its close button, and stays open when the
 * others close. A tab holding changes not saved shows a dot for its close button, and asks the user whether to save
 * them before it closes, which its {@link #saverProperty() saver} does. It carries the style classes {@code pinned} and
 * {@code modified} while it is so. An FXML file declares it as a tab, its content as its child,
 * {@code <EditorTab text="SO-10042" pinned="true"><Label text="Ada Lovelace"/></EditorTab>}.
 */
public final class EditorTab extends Tab {

    /** The style class of a pinned tab. */
    static final String PINNED = "pinned";

    /** The style class of a tab holding changes not saved. */
    static final String MODIFIED = "modified";

    private final BooleanProperty pinned = new SimpleBooleanProperty(this, "pinned");
    private final BooleanProperty modified = new SimpleBooleanProperty(this, "modified");
    private final ObjectProperty<@Nullable BooleanSupplier> saver = new SimpleObjectProperty<>(this, "saver");

    /**
     * Creates a tab without title nor content yet.
     */
    public EditorTab() {
        pinned.subscribe(value -> mark(PINNED, value));
        modified.subscribe(value -> mark(MODIFIED, value));
        addEventHandler(TAB_CLOSE_REQUEST_EVENT, this::askToSave);
    }

    /**
     * Creates a tab of a title, without content yet.
     *
     * @param text the title of the tab
     */
    public EditorTab(String text) {
        this();
        setText(text);
    }

    /**
     * Creates a tab of a title and a content.
     *
     * @param text    the title of the tab
     * @param content what the tab shows
     */
    public EditorTab(String text, Node content) {
        this(text);
        setContent(content);
    }

    /**
     * Gives whether the tab is pinned, which moves it among the tabs of {@link ContentTabs} once changed, or once added
     * or dragged out of place.
     *
     * @return the property, {@code false} unless told otherwise
     */
    public BooleanProperty pinnedProperty() {
        return pinned;
    }

    /**
     * Tells whether the tab is pinned.
     *
     * @return {@code true} when pinned
     */
    public boolean isPinned() {
        return pinned.get();
    }

    /**
     * Pins or unpins the tab: pinned, it stands after the tabs pinned before it; unpinned, it stands first among the
     * tabs not pinned.
     *
     * @param pinned {@code true} to pin it
     */
    public void setPinned(boolean pinned) {
        this.pinned.set(pinned);
    }

    /**
     * Gives whether the tab holds changes not saved, such as a value bound to the state of the document it edits.
     *
     * @return the property, {@code false} unless told otherwise
     */
    public BooleanProperty modifiedProperty() {
        return modified;
    }

    /**
     * Tells whether the tab holds changes not saved.
     *
     * @return {@code true} while its changes are not saved
     */
    public boolean isModified() {
        return modified.get();
    }

    /**
     * Changes whether the tab holds changes not saved.
     *
     * @param modified {@code true} while its changes are not saved
     */
    public void setModified(boolean modified) {
        this.modified.set(modified);
    }

    /**
     * Gives what saves the changes of the tab when the user chooses to before it closes, telling whether it saved them:
     * the tab closes once they are saved, and stays open otherwise.
     *
     * @return the property of the saver, holding {@code null} for none, the user then choosing between losing the
     *         changes and keeping the tab open
     */
    public ObjectProperty<@Nullable BooleanSupplier> saverProperty() {
        return saver;
    }

    /**
     * Gives what saves the changes of the tab when the user chooses to before it closes.
     *
     * @return the saver, or {@code null} for none
     */
    public @Nullable BooleanSupplier getSaver() {
        return saver.get();
    }

    /**
     * Changes what saves the changes of the tab when the user chooses to before it closes, such as
     * {@code document::save}.
     *
     * @param saver the saver, telling whether it saved the changes, or {@code null} for none
     */
    public void setSaver(@Nullable BooleanSupplier saver) {
        this.saver.set(saver);
    }

    /**
     * Asks the user whether to save the changes of the tab closing from content tabs, keeping it open when told so.
     */
    private void askToSave(Event request) {
        if (isModified() && getTabPane() instanceof ContentTabs tabs && !tabs.mayClose(this)) {
            request.consume();
        }
    }

    private void mark(String styleClass, boolean marked) {
        if (!marked) {
            getStyleClass().remove(styleClass);
        } else if (!getStyleClass().contains(styleClass)) {
            getStyleClass().add(styleClass);
        }
    }
}
