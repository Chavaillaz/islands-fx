package com.chavaillaz.javafx.islands.icon;

/**
 * The icons of the library, which its controls show and an application can use as well.
 */
public enum Icons implements Icon {

    /** A plus, adding something. */
    ADD("M8 3.5v9M3.5 8h9"),

    /** An arrow pointing down, moving something down. */
    ARROW_DOWN("M8 3.5v9M4.5 9L8 12.5L11.5 9"),

    /** An arrow pointing left, going back. */
    ARROW_LEFT("M12.5 8h-9M7 4.5L3.5 8L7 11.5"),

    /** An arrow pointing right, going forward. */
    ARROW_RIGHT("M3.5 8h9M9 4.5L12.5 8L9 11.5"),

    /** An arrow pointing up, moving something up. */
    ARROW_UP("M8 12.5v-9M4.5 7L8 3.5L11.5 7"),

    /** A bell, standing for the notifications. */
    BELL("M4 10.5V7a4 4 0 0 1 8 0v3.5l1.5 1.5h-11zM6.5 13.5a1.5 1.5 0 0 0 3 0"),

    /** An open book, standing for specifications or documentation. */
    BOOK("M8 4.5C6.5 3.5 4.5 3 2.5 3v9c2 0 4 .5 5.5 1.5c1.5-1 3.5-1.5 5.5-1.5V3c-2 0-4 .5-5.5 1.5zM8 4.5v9"),

    /** A calendar, picking a date. */
    CALENDAR("M3.5 3.5h9a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1zM2.5 6.5h11M5.5 2v3M10.5 2v3"),

    /** A line rising over two axes, analysing values in a chart. */
    CHART("M2.5 2.5v11h11M4.5 10.5l3-3 2 2 4-4.5"),

    /** A tick, validating something. */
    CHECK("M3 8.5l3 3 7-7"),

    /** A chevron pointing down, opening the menu of a dropdown button. */
    CHEVRON_DOWN("M4 6.5L8 10.5L12 6.5"),

    /** A chevron pointing left, going to the previous page. */
    CHEVRON_LEFT("M9.5 4L5.5 8L9.5 12"),

    /** A chevron pointing right, separating the breadcrumbs of a path. */
    CHEVRON_RIGHT("M6.5 4L10.5 8L6.5 12"),

    /** A chevron pointing up, folding a section. */
    CHEVRON_UP("M4 9.5L8 5.5L12 9.5"),

    /** A clock, standing for a time or a duration. */
    CLOCK("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM8 4.5V8l2.5 1.5"),

    /** A cross, closing something. */
    CLOSE("M4 4l8 8M12 4l-8 8"),

    /** Angle brackets around a slash, standing for source code. */
    CODE("M5 4.5L1.5 8L5 11.5M11 4.5L14.5 8L11 11.5M9 3l-2 10"),

    /** Two chevrons pointing up, collapsing every node of a tree. */
    COLLAPSE_ALL("M4.5 7.5L8 4l3.5 3.5M4.5 12L8 8.5l3.5 3.5"),

    /** Two arrows pointing at opposite sides, comparing two things. */
    COMPARE("M2.5 5.5h10M10 3l2.5 2.5L10 8M13.5 10.5h-10M6 8l-2.5 2.5L6 13"),

    /** Two pages over each other, copying something. */
    COPY("M5.5 4.5h7a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM2.5 10.5v-7a1 1 0 0 1 1-1h7"),

    /** Scissors, cutting something. */
    CUT("M6.5 11.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM13.5 11.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM6 10L12 2.5M10 10L4 2.5"),

    /** A cylinder, standing for a database. */
    DATABASE("M12.5 4a4.5 1.5 0 1 1-9 0a4.5 1.5 0 1 1 9 0zM3.5 4v8a4.5 1.5 0 0 0 9 0V4M3.5 8a4.5 1.5 0 0 0 9 0"),

    /** A bin, deleting something. */
    DELETE("M3 4.5h10M6.5 4.5V3a.5.5 0 0 1 .5-.5h2a.5.5 0 0 1 .5.5v1.5M4.5 4.5l.7 8.6a1 1 0 0 0 1 .9h3.6"
            + "a1 1 0 0 0 1-.9l.7-8.6M6.5 7v4.5M9.5 7v4.5"),

    /** A pencil, editing something. */
    EDIT("M10.5 2.5l3 3-8 8h-3v-3zM9 4l3 3"),

    /** An exclamation mark in a circle, telling an error. */
    ERROR("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM8 5v3.5M8 11h.01"),

    /** Two chevrons pointing down, expanding every node of a tree. */
    EXPAND_ALL("M4.5 4L8 7.5L11.5 4M4.5 8.5L8 12l3.5-3.5"),

    /** An arrow rising out of a tray, exporting something. */
    EXPORT("M8 9.5v-7M5 5.5l3-3 3 3M2.5 10v2.5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1V10"),

    /** An arrow leaving a box, opening something outside the application. */
    EXTERNAL_LINK("M12.5 9v3.5a1 1 0 0 1-1 1h-8a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1H7M9.5 2.5h4v4M13.5 2.5l-6 6"),

    /** A blank page, standing for a file or creating one. */
    FILE("M4.5 1.5h5l3 3v9a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM9.5 1.5v3h3"),

    /** A funnel, filtering what is listed. */
    FILTER("M2.5 3.5h11L9 9v4l-2-1.5V9z"),

    /** A folder, standing for a section grouping details. */
    FOLDER("M1.5 4a1.5 1.5 0 0 1 1.5-1.5h3l1.5 1.5h5.5a1.5 1.5 0 0 1 1.5 1.5v6.5a1.5 1.5 0 0 1-1.5 1.5h-10"
            + "a1.5 1.5 0 0 1-1.5-1.5z"),

    /** Two people, standing for a group or a team. */
    GROUP("M8 5.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM1.5 13.5c0-2.5 2-4 4.5-4s4.5 1.5 4.5 4zM10 3.75a2 2 0 1 1 0 3.5"
            + "M11.5 9.6c1.75.4 3 1.9 3 3.9h-2"),

    /** A question mark in a circle, opening some help. */
    HELP("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM6.5 6.5a1.5 1.5 0 1 1 2.1 1.4c-.4.2-.6.5-.6.9v.6M8 11.25h.01"),

    /** A dash, hiding a tool window. */
    HIDE("M3.5 8.5h9"),

    /** A clock in a circular arrow, showing what happened before. */
    HISTORY("M2.5 8a5.5 5.5 0 1 0 1.61-3.89L2.5 5.5M2.5 2.5v3h3M8 5v3l2 1.5"),

    /** A house, going to the start page. */
    HOME("M2.5 7.5L8 2.5l5.5 5M4 6.5v6a1 1 0 0 0 1 1h2v-4h2v4h2a1 1 0 0 0 1-1v-6"),

    /** An arrow falling into a tray, importing something. */
    IMPORT("M8 2.5v7M5 6.5l3 3 3-3M2.5 10v2.5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1V10"),

    /** An i in a circle, giving some information. */
    INFO("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM8 7.5V11M8 5h.01"),

    /** Two chain links, linking something. */
    LINK("M7 9a2.5 2.5 0 0 0 3.5 0l2-2a2.5 2.5 0 0 0-3.5-3.5l-.75.75M9 7a2.5 2.5 0 0 0-3.5 0l-2 2"
            + "a2.5 2.5 0 0 0 3.5 3.5l.75-.75"),

    /** Square brackets around dots, standing for a list of values. */
    LIST("M5.5 2.5h-2v11h2M10.5 2.5h2v11h-2M6 8h.01M8 8h.01M10 8h.01"),

    /** A closed padlock, locking something. */
    LOCK("M4.5 7.5h7a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1zM5.5 7.5V5a2.5 2.5 0 0 1 5 0v2.5"),

    /** An envelope, sending a message. */
    MAIL("M3.5 3.5h9a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM2.5 4.5L8 8.5l5.5-4"),

    /** Three lines, opening the main menu where the operating system has no menu bar of its own. */
    MENU("M2.5 4.5h11M2.5 8.5h11M2.5 12.5h11"),

    /** Three dots, opening a menu of more actions. */
    MORE("M4.5 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM9 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM13.5 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0z"),

    /** Braces, standing for an object holding values. */
    OBJECT("M6 2.5C4.9 2.5 4.5 3.1 4.5 4.2v1.9c0 1.1-.6 1.9-1.6 1.9c1 0 1.6.8 1.6 1.9v1.9c0 1.1.4 1.7 1.5 1.7"
            + "M10 2.5c1.1 0 1.5.6 1.5 1.7v1.9c0 1.1.6 1.9 1.6 1.9c-1 0-1.6.8-1.6 1.9v1.9c0 1.1-.4 1.7-1.5 1.7"),

    /** An open folder, opening a file. */
    OPEN("M1.5 12.5v-8A1.5 1.5 0 0 1 3 3h3l1.5 1.5h5A1.5 1.5 0 0 1 14 6v1M1.5 12.5l2-5.5h11l-2 5.5z"),

    /** A clipboard, pasting something. */
    PASTE("M5.5 3.5h-1a1 1 0 0 0-1 1v8a1 1 0 0 0 1 1h7a1 1 0 0 0 1-1v-8a1 1 0 0 0-1-1h-1M6 2.5h4v2H6z"),

    /** Two bars, pausing something running. */
    PAUSE("M5.5 3.5v9M10.5 3.5v9"),

    /** A head over shoulders, standing for a person, such as a user. */
    PERSON("M10.5 5a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0zM3.5 13.5c0-2.5 2-4.5 4.5-4.5s4.5 2 4.5 4.5z"),

    /** A pin, keeping a tab open and first. */
    PIN("M5.5 2.5h5M6.5 2.5v4l-2 3h7l-2-3v-4M8 9.5v4"),

    /** A printer, printing something. */
    PRINT("M4.5 6.5v-4h7v4M4.5 11.5h-1a1 1 0 0 1-1-1v-3a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v3a1 1 0 0 1-1 1h-1"
            + "M4.5 9.5h7v4h-7z"),

    /** A dot, standing for a single value. */
    PROPERTY("M10.5 8a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0z"),

    /** A page, standing for a record. */
    RECORD("M4.5 1.5h5l3 3v9a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM9.5 1.5v3h3M5.5 8.5h5M5.5 11.5h5"),

    /** A table, standing for the records listed. */
    RECORDS("M4 2.5h8A1.5 1.5 0 0 1 13.5 4v8a1.5 1.5 0 0 1-1.5 1.5H4A1.5 1.5 0 0 1 2.5 12V4A1.5 1.5 0 0 1 4 2.5z"
            + "M2.5 6.5h11M2.5 10h11M6.5 6.5v7"),

    /** An arrow turning right, doing again what was undone. */
    REDO("M10.5 3.5l3 3-3 3M13.5 6.5h-7a3.5 3.5 0 0 0 0 7h3"),

    /** A circular arrow, loading again. */
    REFRESH("M12.76 10.75A5.5 5.5 0 1 1 11.89 4.11L13.5 5.5M13.5 2.5v3h-3"),

    /** A minus, removing something. */
    REMOVE("M3.5 8h9"),

    /** A triangle pointing right, running something. */
    RUN("M5 3.5v9l7.5-4.5z"),

    /** A floppy disk, saving something. */
    SAVE("M3.5 2.5h7l3 3v7a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1zM5.5 2.5v3h4v-3M5 13.5v-4h6v4"),

    /** A magnifier, searching something. */
    SEARCH("M10.5 7a3.5 3.5 0 1 1-7 0a3.5 3.5 0 1 1 7 0zM9.5 9.5l4 4"),

    /** A gear, opening the settings. */
    SETTINGS("M12.76 6.46L14.38 6.76v2.48l-1.62.31A5 5 0 0 1 11.72 11.35l.55 1.56-2.15 1.24-1.08-1.25"
            + "A5 5 0 0 1 6.96 12.89l-1.08 1.25-2.15-1.24.55-1.56A5 5 0 0 1 3.24 9.55L1.62 9.24V6.76l1.62-.31"
            + "A5 5 0 0 1 4.28 4.65l-.55-1.56 2.15-1.24 1.08 1.25A5 5 0 0 1 9.04 3.11l1.08-1.25 2.15 1.24-.55 1.56"
            + "A5 5 0 0 1 12.76 6.46zM10 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0z"),

    /** Arrows pointing up and down, sorting what is listed. */
    SORT("M5 13V3M2.5 5.5L5 3l2.5 2.5M11 3v10M8.5 10.5L11 13l2.5-2.5"),

    /** A star, marking something as a favorite. */
    STAR("M8 2.3L9.53 6.2L13.71 6.45L10.47 9.1L11.53 13.15L8 10.9L4.47 13.15L5.53 9.1L2.29 6.45L6.47 6.2z"),

    /** A square, stopping something running. */
    STOP("M5 4h6a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z"),

    /** A tick in a circle, telling a success. */
    SUCCESS("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM5.5 8.25l1.75 1.75l3.25-3.5"),

    /** A tag, labelling something. */
    TAG("M2.5 3.5v4.09a1 1 0 0 0 .29.7l5.92 5.92a1 1 0 0 0 1.41 0l4.09-4.09a1 1 0 0 0 0-1.41L8.29 2.79"
            + "a1 1 0 0 0-.7-.29H3.5a1 1 0 0 0-1 1zM6.5 5.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0z"),

    /** A prompt in a window, standing for a terminal or a console. */
    TERMINAL("M3.5 2.5h9a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1zM5.5 6l2 2-2 2M8.5 10h2"),

    /** An arrow turning left, undoing the last change. */
    UNDO("M5.5 3.5L2.5 6.5l3 3M2.5 6.5h7a3.5 3.5 0 0 1 0 7h-3"),

    /** An open padlock, unlocking something. */
    UNLOCK("M4.5 7.5h7a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1zM5.5 7.5V5"
            + "a2.5 2.5 0 0 1 4.67-1.25"),

    /** An eye, viewing something. */
    VIEW("M1.5 8s2.5-4.5 6.5-4.5s6.5 4.5 6.5 4.5s-2.5 4.5-6.5 4.5S1.5 8 1.5 8zM10 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0z"),

    /** An exclamation mark in a triangle, warning about something. */
    WARNING("M8 2.5l6 10.5H2zM8 6.5v3M8 11.5h.01"),

    /** A magnifier holding a plus, zooming in. */
    ZOOM_IN("M10.5 7a3.5 3.5 0 1 1-7 0a3.5 3.5 0 1 1 7 0zM9.5 9.5l4 4M5.5 7h3M7 5.5v3"),

    /** A magnifier holding a minus, zooming out. */
    ZOOM_OUT("M10.5 7a3.5 3.5 0 1 1-7 0a3.5 3.5 0 1 1 7 0zM9.5 9.5l4 4M5.5 7h3");

    private final String path;

    Icons(String path) {
        this.path = path;
    }

    @Override
    public String path() {
        return path;
    }
}
