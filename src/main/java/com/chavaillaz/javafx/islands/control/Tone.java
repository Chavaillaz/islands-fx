package com.chavaillaz.javafx.islands.control;

import java.util.Locale;
import javafx.css.PseudoClass;

import com.chavaillaz.javafx.islands.icon.Icon;
import com.chavaillaz.javafx.islands.icon.Icons;

/**
 * How things stand, told at a glance by the color the stylesheets give a {@link Badge}, a {@link Banner}, a row of a
 * table (see {@link ToneRows}) or a notification of the workbench.
 */
public enum Tone {

    /** Nothing to notice. */
    NEUTRAL(Icons.INFO),

    /** Something going on as expected. */
    INFO(Icons.INFO),

    /** Something done, or going well. */
    SUCCESS(Icons.SUCCESS),

    /** Something waiting for attention. */
    WARNING(Icons.WARNING),

    /** Something failed, or stopped. */
    DANGER(Icons.ERROR);

    private final PseudoClass pseudoClass = PseudoClass.getPseudoClass(name().toLowerCase(Locale.ROOT));
    private final Icon icon;

    Tone(Icon icon) {
        this.icon = icon;
    }

    /**
     * Gives the pseudo-class of what shows this tone, such as {@code :success}.
     *
     * @return the pseudo-class, named after the tone in lowercase
     */
    public PseudoClass pseudoClass() {
        return pseudoClass;
    }

    /**
     * Gives the icon telling this tone, as a banner or a notification shows it.
     *
     * @return the icon, such as a warning sign for {@link #WARNING}
     */
    public Icon icon() {
        return icon;
    }
}
