package com.chavaillaz.javafx.islands.control;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.css.PseudoClass;
import javafx.geometry.HPos;
import javafx.geometry.Side;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SkinBase;
import javafx.scene.control.Tooltip;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.icon.Icon;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The skin of {@link Breadcrumbs}: its items in a row, a chevron between each, as buttons when a handler is told of
 * the item chosen, as labels otherwise. Short of room, it hides the items after the first one, from the second on,
 * behind a button listing them, until the others fit; the last item then shrinks.
 *
 * @param <T> the type of the items
 */
final class BreadcrumbsSkin<T> extends SkinBase<Breadcrumbs<T>> {

    /** The gap on each side of a separator, in pixels. */
    static final double SPACING = 2;

    private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");

    private final List<Labeled> crumbs = new ArrayList<>();
    private final List<Node> separators = new ArrayList<>();
    private final Button overflow = new Button("…");
    private final Node overflowSeparator = separator();
    private final ContextMenu overflowMenu = new ContextMenu();
    private int hidden;

    BreadcrumbsSkin(Breadcrumbs<T> breadcrumbs) {
        super(breadcrumbs);
        overflow.getStyleClass().setAll("breadcrumb-overflow");
        overflow.setMnemonicParsing(false);
        overflow.setFocusTraversable(false);
        String hiddenText = Texts.get("breadcrumbs.hidden");
        overflow.setTooltip(new Tooltip(hiddenText));
        overflow.setAccessibleText(hiddenText);
        overflow.setOnAction(event -> showOverflowMenu());
        registerListChangeListener(breadcrumbs.getItems(), change -> showItems());
        registerChangeListener(breadcrumbs.textFactoryProperty(), observable -> showItems());
        registerChangeListener(breadcrumbs.iconFactoryProperty(), observable -> showItems());
        registerChangeListener(breadcrumbs.onNavigateProperty(), observable -> showItems());
    }

    @Override
    public void install() {
        showItems();
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        overflowMenu.hide();
        getChildren().clear();
        super.dispose();
    }

    /**
     * Gives the button listing the hidden items, for the tests to click it.
     */
    Button getOverflow() {
        return overflow;
    }

    /**
     * Gives the menu listing the hidden items, for the tests to look into.
     */
    ContextMenu getOverflowMenu() {
        return overflowMenu;
    }

    @Override
    protected double computeMinWidth(double height, double top, double right, double bottom, double left) {
        int count = crumbs.size();
        if (count == 0) {
            return left + right;
        }
        double width = crumbs.getLast().minWidth(-1);
        if (count > 1) {
            width += snapSizeX(crumbs.getFirst().prefWidth(-1)) + separatorWidth();
        }
        if (count > 2) {
            width += snapSizeX(overflow.prefWidth(-1)) + separatorWidth();
        }
        return left + width + right;
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        double width = 0;
        for (Labeled crumb : crumbs) {
            width += snapSizeX(crumb.prefWidth(-1));
        }
        return left + width + Math.max(0, crumbs.size() - 1) * separatorWidth() + right;
    }

    @Override
    protected double computePrefHeight(double width, double top, double right, double bottom, double left) {
        double height = Math.max(overflow.prefHeight(-1), overflowSeparator.prefHeight(-1));
        for (Labeled crumb : crumbs) {
            height = Math.max(height, crumb.prefHeight(-1));
        }
        return top + snapSizeY(height) + bottom;
    }

    @Override
    protected void layoutChildren(double x, double y, double width, double height) {
        int count = crumbs.size();
        hidden = hiddenCount(width);
        overflow.setVisible(hidden > 0);
        overflowSeparator.setVisible(hidden > 0);
        double at = x;
        for (int index = 0; index < count; index++) {
            Labeled crumb = crumbs.get(index);
            boolean shown = index == 0 || index > hidden;
            crumb.setVisible(shown);
            if (index > 0) {
                separators.get(index - 1).setVisible(shown);
            }
            if (!shown) {
                continue;
            }
            if (index > 0) {
                at = place(separators.get(index - 1), at, y, height, x + width);
            }
            at = place(crumb, at, y, height, x + width);
            if (index == 0 && hidden > 0) {
                at = place(overflowSeparator, at, y, height, x + width);
                at = place(overflow, at, y, height, x + width);
            }
        }
    }

    /**
     * Gives how many items, from the second one on, to hide behind the button for the others to fit in a width.
     */
    private int hiddenCount(double width) {
        int count = crumbs.size();
        double needed = computePrefWidth(-1, 0, 0, 0, 0);
        if (count <= 2 || needed <= width) {
            return 0;
        }
        needed += snapSizeX(overflow.prefWidth(-1)) + separatorWidth();
        int hide = 0;
        while (hide < count - 2 && needed > width) {
            hide++;
            needed -= snapSizeX(crumbs.get(hide).prefWidth(-1)) + separatorWidth();
        }
        return hide;
    }

    /**
     * Lays a node out at a position, as wide as it wants within the room left, centered vertically.
     *
     * @return the position after the node
     */
    private double place(Node node, double at, double y, double height, double end) {
        double width = Math.max(0, Math.min(snapSizeX(node.prefWidth(-1)), end - at));
        if (node == overflowSeparator || separators.contains(node)) {
            width += 2 * SPACING;
        }
        layoutInArea(node, at, y, width, height, 0, HPos.CENTER, VPos.CENTER);
        return at + width;
    }

    private double separatorWidth() {
        return snapSizeX(overflowSeparator.prefWidth(-1)) + 2 * SPACING;
    }

    private void showItems() {
        Breadcrumbs<T> breadcrumbs = getSkinnable();
        List<T> items = breadcrumbs.getItems();
        crumbs.clear();
        separators.clear();
        List<Node> children = new ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            T item = items.get(index);
            int chosen = index;
            boolean current = index == items.size() - 1;
            Labeled crumb = current || breadcrumbs.getOnNavigate() == null ? new Label() : new Button();
            crumb.getStyleClass().setAll("breadcrumb");
            crumb.setMnemonicParsing(false);
            crumb.setText(breadcrumbs.getTextFactory().apply(item));
            crumb.setGraphic(iconOf(item));
            if (crumb instanceof Button button) {
                button.setFocusTraversable(false);
                button.setOnAction(event -> breadcrumbs.navigate(chosen));
            }
            crumb.pseudoClassStateChanged(CURRENT, current);
            if (index > 0) {
                Node separator = separator();
                separators.add(separator);
                children.add(separator);
            }
            crumbs.add(crumb);
            children.add(crumb);
        }
        children.add(overflowSeparator);
        children.add(overflow);
        getChildren().setAll(children);
        overflowMenu.hide();
    }

    private void showOverflowMenu() {
        if (overflowMenu.isShowing()) {
            overflowMenu.hide();
            return;
        }
        Breadcrumbs<T> breadcrumbs = getSkinnable();
        List<T> items = breadcrumbs.getItems();
        overflowMenu.getItems().clear();
        for (int index = 1; index <= hidden && index < items.size(); index++) {
            T item = items.get(index);
            int chosen = index;
            MenuItem menuItem = new MenuItem(breadcrumbs.getTextFactory().apply(item), iconOf(item));
            menuItem.setMnemonicParsing(false);
            menuItem.setOnAction(event -> breadcrumbs.navigate(chosen));
            menuItem.setDisable(breadcrumbs.getOnNavigate() == null);
            overflowMenu.getItems().add(menuItem);
        }
        overflowMenu.show(overflow, Side.BOTTOM, 0, 4);
    }

    private @Nullable Node iconOf(T item) {
        Function<? super T, @Nullable Icon> factory = getSkinnable().getIconFactory();
        Icon icon = factory == null ? null : factory.apply(item);
        return icon == null ? null : new IconView(icon);
    }

    private static Node separator() {
        IconView separator = new IconView(Icons.CHEVRON_RIGHT);
        separator.getStyleClass().add("breadcrumb-separator");
        return separator;
    }
}
