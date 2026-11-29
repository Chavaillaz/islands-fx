package com.chavaillaz.fx.islands.workbench;

import java.util.ArrayList;
import java.util.List;

import javafx.css.PseudoClass;
import javafx.geometry.Side;
import javafx.scene.control.SkinBase;
import javafx.scene.layout.BorderPane;
import javafx.util.Subscription;

/**
 * The skin of a {@link Workbench}: the main toolbar along the top, the status bar along the bottom, the stripes of
 * tool window buttons along the sides, the islands in between, and the layers of the notifications and of the search
 * of the actions over them.
 */
final class WorkbenchSkin extends SkinBase<Workbench> {

    private static final PseudoClass LEFT_STRIPE = PseudoClass.getPseudoClass("left-stripe");
    private static final PseudoClass RIGHT_STRIPE = PseudoClass.getPseudoClass("right-stripe");

    private final BorderPane layout = new BorderPane();
    private final ToolWindowStripe leftStripe = new ToolWindowStripe(ToolWindowAnchor.LEFT);
    private final ToolWindowStripe rightStripe = new ToolWindowStripe(ToolWindowAnchor.RIGHT);
    private final IslandsPane islands;
    private final List<ToolWindow> shown = new ArrayList<>();
    private final Subscription stripesShowing;

    WorkbenchSkin(Workbench workbench) {
        super(workbench);
        islands = new IslandsPane(workbench.getContentIsland());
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
        List.copyOf(shown).forEach(this::forget);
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
     * Docks the islands and the buttons of the tool windows added, after those docked on their side, and forgets those
     * of the tool windows removed.
     */
    private void follow() {
        List<ToolWindow> toolWindows = getSkinnable().getToolWindows();
        List.copyOf(shown).stream().filter(toolWindow -> !toolWindows.contains(toolWindow)).forEach(this::forget);
        toolWindows.stream().filter(toolWindow -> !shown.contains(toolWindow)).forEach(this::show);
        islands.requestLayout();
    }

    private void show(ToolWindow toolWindow) {
        Island island = getSkinnable().getIsland(toolWindow);
        if (island != null) {
            islands.dock(toolWindow, island);
            stripe(toolWindow).add(toolWindow);
            shown.add(toolWindow);
        }
    }

    private void forget(ToolWindow toolWindow) {
        if (shown.remove(toolWindow)) {
            islands.undock(toolWindow);
            stripe(toolWindow).remove(toolWindow);
        }
    }

    private ToolWindowStripe stripe(ToolWindow toolWindow) {
        return toolWindow.getAnchor() == ToolWindowAnchor.RIGHT ? rightStripe : leftStripe;
    }
}
