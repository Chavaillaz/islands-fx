package com.chavaillaz.javafx.islands.workbench;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.css.PseudoClass;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SkinBase;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The skin of a {@link Workbench}: the main toolbar along the top, the status bar along the bottom, the stripes of
 * tool window buttons along the sides, the islands in between, and the layers of the notifications and of the search
 * of the actions over them.
 * <p>
 * Dragging a tool window button to a stripe moves the tool window to the side of that stripe, before the buttons under
 * the point it is dropped at: both stripes show while a button is dragged, and a line marks where it goes. The menu of
 * a button moves its tool window as well.
 */
final class WorkbenchSkin extends SkinBase<Workbench> {

    /** The distance the mouse moves a tool window button pressed before it is dragged, in pixels. */
    static final double DRAG_THRESHOLD = 4;

    private static final PseudoClass LEFT_STRIPE = PseudoClass.getPseudoClass("left-stripe");
    private static final PseudoClass RIGHT_STRIPE = PseudoClass.getPseudoClass("right-stripe");
    private static final PseudoClass DRAGGED = PseudoClass.getPseudoClass("dragged");

    private final BorderPane layout = new BorderPane();
    private final ToolWindowStripe leftStripe = new ToolWindowStripe(Side.LEFT);
    private final ToolWindowStripe rightStripe = new ToolWindowStripe(Side.RIGHT);
    private final IslandsPane islands;
    private final Map<ToolWindow, Shown> shown = new HashMap<>();
    private final Subscription stripesShowing;
    private @Nullable Drag drag;

    WorkbenchSkin(Workbench workbench) {
        super(workbench);
        islands = new IslandsPane(workbench.getContentIsland(), workbench.getToolWindows());
        stripesShowing = leftStripe.visibleProperty()
                .subscribe(showing -> islands.pseudoClassStateChanged(LEFT_STRIPE, showing))
                .and(rightStripe.visibleProperty()
                        .subscribe(showing -> islands.pseudoClassStateChanged(RIGHT_STRIPE, showing)));
        registerListChangeListener(workbench.getToolWindows(), change -> follow());
    }

    @Override
    public void install() {
        Workbench workbench = getSkinnable();
        layout.setTop(workbench.getMainToolbar());
        layout.setLeft(leftStripe);
        layout.setCenter(islands);
        layout.setRight(rightStripe);
        layout.setBottom(workbench.getStatusBar());
        follow();
        getChildren().setAll(layout, workbench.getNotifications(), workbench.getSearch());
        if (workbench.hasSystemMenuBar()) {
            getChildren().add(workbench.getSystemMenu());
        }
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        stripesShowing.unsubscribe();
        endDrag();
        List.copyOf(shown.keySet()).forEach(this::forget);
        layout.getChildren().clear();
        getChildren().clear();
        super.dispose();
    }

    /**
     * Gives the stripe of a side, for the tests to look into.
     */
    ToolWindowStripe getStripe(Side side) {
        return side == Side.RIGHT ? rightStripe : leftStripe;
    }

    /**
     * Gives the pane of the islands, for the tests to look into.
     */
    IslandsPane getIslands() {
        return islands;
    }

    /**
     * Gives the button of a tool window, for the tests to click it.
     */
    @Nullable ButtonBase getButton(ToolWindow toolWindow) {
        Shown each = shown.get(toolWindow);
        return each == null ? null : each.button();
    }

    /**
     * Docks the islands and the buttons of the tool windows added, forgets those of the tool windows removed, then
     * shows the buttons in their order.
     */
    private void follow() {
        List<ToolWindow> toolWindows = getSkinnable().getToolWindows();
        List.copyOf(shown.keySet()).stream().filter(toolWindow -> !toolWindows.contains(toolWindow))
                .forEach(this::forget);
        toolWindows.stream().filter(toolWindow -> !shown.containsKey(toolWindow)).forEach(this::show);
        showButtons();
        islands.requestLayout();
    }

    private void show(ToolWindow toolWindow) {
        Island island = getSkinnable().getIsland(toolWindow);
        if (island == null) {
            return;
        }
        islands.dock(toolWindow, island);
        ButtonBase button = ActionButtons.create(toolWindow.getToggleAction(), ToolWindowStripe.ICON_SIZE);
        button.getStyleClass().add("stripe-button");
        button.setOnContextMenuRequested(event -> showMenu(toolWindow, button, event));
        button.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> press(toolWindow, button, event));
        button.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> drag(button, event));
        button.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> drop(button, event));
        Subscription moving = toolWindow.anchorProperty().subscribe((previous, anchor) -> showButtons());
        shown.put(toolWindow, new Shown(button, moving));
    }

    private void forget(ToolWindow toolWindow) {
        Shown each = shown.remove(toolWindow);
        if (each != null) {
            if (drag != null && drag.toolWindow() == toolWindow) {
                endDrag();
            }
            each.moving().unsubscribe();
            islands.undock(toolWindow);
        }
    }

    /**
     * Shows the buttons of the tool windows on their stripe, in their order: on the left those docked on the left,
     * then those docked at the bottom, on the right those docked on the right.
     */
    private void showButtons() {
        Map<ToolWindowAnchor, List<Node>> buttons = new HashMap<>();
        for (ToolWindow toolWindow : getSkinnable().getToolWindows()) {
            Shown each = shown.get(toolWindow);
            if (each != null) {
                buttons.computeIfAbsent(toolWindow.getAnchor(), anchor -> new ArrayList<>()).add(each.button());
            }
        }
        leftStripe.show(buttons.getOrDefault(ToolWindowAnchor.LEFT, List.of()),
                buttons.getOrDefault(ToolWindowAnchor.BOTTOM, List.of()));
        rightStripe.show(buttons.getOrDefault(ToolWindowAnchor.RIGHT, List.of()), List.of());
    }

    /**
     * Shows the menu of the button of a tool window, moving it to another side or hiding it.
     */
    private void showMenu(ToolWindow toolWindow, ButtonBase button, ContextMenuEvent event) {
        ContextMenu menu = new ContextMenu();
        for (ToolWindowAnchor anchor : ToolWindowAnchor.values()) {
            MenuItem item = new MenuItem(Texts.get("toolWindow.moveTo." + anchor.name().toLowerCase(Locale.ROOT)));
            item.setMnemonicParsing(false);
            item.setDisable(toolWindow.getAnchor() == anchor || toolWindow.anchorProperty().isBound());
            item.setOnAction(action -> getSkinnable().move(toolWindow, anchor, Integer.MAX_VALUE));
            menu.getItems().add(item);
        }
        MenuItem hide = new MenuItem(Texts.get("toolWindow.hide"));
        hide.setMnemonicParsing(false);
        hide.setDisable(!toolWindow.isVisible() || toolWindow.visibleProperty().isBound());
        hide.setOnAction(action -> toolWindow.getHideAction().perform());
        menu.getItems().addAll(new SeparatorMenuItem(), hide);
        menu.show(button, event.getScreenX(), event.getScreenY());
        event.consume();
    }

    private void press(ToolWindow toolWindow, ButtonBase button, MouseEvent event) {
        // A drag the mouse released out of reach, such as once the window lost the focus, ends at the next press
        endDrag();
        drag = event.getButton() == MouseButton.PRIMARY
                ? new Drag(toolWindow, button, event.getSceneX(), event.getSceneY())
                : null;
    }

    /**
     * Follows a button dragged, once it moved far enough: both stripes show, the one under the mouse marking where the
     * button goes.
     */
    private void drag(ButtonBase button, MouseEvent event) {
        Drag current = drag;
        if (current == null || current.button() != button) {
            return;
        }
        if (!current.started()) {
            if (Math.hypot(event.getSceneX() - current.x(), event.getSceneY() - current.y()) < DRAG_THRESHOLD) {
                return;
            }
            current = current.start();
            drag = current;
            button.pseudoClassStateChanged(DRAGGED, true);
            leftStripe.setDragging(true);
            rightStripe.setDragging(true);
        }
        ToolWindowStripe.Target target = target(event, button);
        leftStripe.mark(target);
        rightStripe.mark(target);
        event.consume();
    }

    /**
     * Moves the tool window of a button dropped on a stripe, the button left unfired.
     */
    private void drop(ButtonBase button, MouseEvent event) {
        Drag current = drag;
        if (current == null || current.button() != button || !current.started()) {
            drag = null;
            return;
        }
        ToolWindowStripe.Target target = target(event, button);
        endDrag();
        button.disarm();
        if (target != null) {
            getSkinnable().move(current.toolWindow(), target.anchor(), target.index());
        }
        event.consume();
    }

    /**
     * Ends the drag of a button, if any: the button unmarked, and the stripes as they stand without a drag.
     */
    private void endDrag() {
        Drag current = drag;
        drag = null;
        if (current != null && current.started()) {
            current.button().pseudoClassStateChanged(DRAGGED, false);
            leftStripe.setDragging(false);
            rightStripe.setDragging(false);
        }
    }

    private ToolWindowStripe.@Nullable Target target(MouseEvent event, ButtonBase button) {
        ToolWindowStripe.Target target = leftStripe.target(event.getSceneX(), event.getSceneY(), button);
        return target != null ? target : rightStripe.target(event.getSceneX(), event.getSceneY(), button);
    }

    /**
     * The button of a tool window docked, and what follows the side of the tool window for it.
     */
    private record Shown(ButtonBase button, Subscription moving) {
    }

    /**
     * A tool window button pressed, dragged once it moved far enough from where it was pressed.
     */
    private record Drag(ToolWindow toolWindow, ButtonBase button, double x, double y, boolean started) {

        private Drag(ToolWindow toolWindow, ButtonBase button, double x, double y) {
            this(toolWindow, button, x, y, false);
        }

        private Drag start() {
            return new Drag(toolWindow, button, x, y, true);
        }
    }
}
