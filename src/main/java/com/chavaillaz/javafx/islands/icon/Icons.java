package com.chavaillaz.javafx.islands.icon;

/**
 * The icons of the library, which its controls show and an application can use as well.
 */
public enum Icons implements Icon {

    /** A pulse line, standing for activity or monitoring. */
    ACTIVITY("M1.5 8.5h3l2-5 3 9 2-4h3"),

    /** A plus, adding something. */
    ADD("M8 3.5v9M3.5 8h9"),

    /** An alarm clock, standing for a reminder. */
    ALARM("M13 8.5a5 5 0 1 1-10 0a5 5 0 1 1 10 0zM8 6v2.5l1.5 1.5M1.75 4.25l2.5-2.5M14.25 4.25l-2.5-2.5M4.5 12l-1.5 2.5M11.5 12l1.5 2.5"),

    /** A box, archiving something. */
    ARCHIVE("M2.5 2.5h11v3h-11zM3.5 5.5v7a1 1 0 0 0 1 1h7a1 1 0 0 0 1-1v-7M6.5 8.5h3"),

    /** An arrow pointing down, moving something down. */
    ARROW_DOWN("M8 3.5v9M4.5 9L8 12.5L11.5 9"),

    /** An arrow pointing left, going back. */
    ARROW_LEFT("M12.5 8h-9M7 4.5L3.5 8L7 11.5"),

    /** An arrow pointing right, going forward. */
    ARROW_RIGHT("M3.5 8h9M9 4.5L12.5 8L9 11.5"),

    /** An arrow pointing up, moving something up. */
    ARROW_UP("M8 12.5v-9M4.5 7L8 3.5L11.5 7"),

    /** A paperclip, attaching something, such as a file. */
    ATTACHMENT("M9.14 6.08L5.96 9.26A1 1 0 0 0 7.38 10.68L11.62 6.44A2 2 0 0 0 8.79 3.61L4.55 7.85A3 3 0 0 0 8.79 12.09L12.33 8.56"),

    /** A pair of scales, standing for law or compliance. */
    BALANCE("M8 2.5v11M5.5 13.5h5M3.5 4.5h9M1.5 9.5l2-5 2 5M10.5 9.5l2-5 2 5M1.5 9.5a2 2 0 0 0 4 0zM10.5 9.5a2 2 0 0 0 4 0z"),

    /** A building with columns, standing for a bank or a bank account. */
    BANK("M2.5 5.5L8 2.5l5.5 3zM3.5 7.5v4M6.5 7.5v4M9.5 7.5v4M12.5 7.5v4M2.5 13.5h11"),

    /** A banknote, standing for cash or an amount of money. */
    BANKNOTE("M2.5 4.5h11a1 1 0 0 1 1 1v5a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-5a1 1 0 0 1 1-1zM9.5 8a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM4 8h.01M12 8h.01"),

    /** A barcode, standing for a code to scan, such as the one of an article. */
    BARCODE("M2.5 3.5v9M4.5 3.5v9M5.5 3.5v9M7.5 3.5v9M9.5 3.5v9M10.5 3.5v9M12.5 3.5v9M13.5 3.5v9"),

    /** Bars rising over two axes, comparing values in a chart. */
    BAR_CHART("M2.5 2.5v11h11M5.5 11.5v-3M8.5 11.5v-7M11.5 11.5v-5"),

    /** A battery, standing for a charge level. */
    BATTERY("M2.5 4.5h10a1 1 0 0 1 1 1v5a1 1 0 0 1-1 1h-10a1 1 0 0 1-1-1v-5a1 1 0 0 1 1-1zM14.5 6.5v3M3.5 6.5v3M5.5 6.5v3M7.5 6.5v3"),

    /** A bell, standing for the notifications. */
    BELL("M4 10.5V7a4 4 0 0 1 8 0v3.5l1.5 1.5h-11zM6.5 13.5a1.5 1.5 0 0 0 3 0"),

    /** A bicycle, standing for cycling. */
    BICYCLE("M6.5 11a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0zM14.5 11a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0zM4 11l2.5-4.5L8 11H4M6.5 6.5h4L8 11M10.5 6.5L12 11M6.5 6.5v-1M5.5 5.5h2M10.5 6.5L10 4.5h1.5"),

    /** A circle crossed out, blocking something, such as a card. */
    BLOCK("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM3.75 3.75l8.5 8.5"),

    /** An open book, standing for specifications or documentation. */
    BOOK("M8 4.5C6.5 3.5 4.5 3 2.5 3v9c2 0 4 .5 5.5 1.5c1.5-1 3.5-1.5 5.5-1.5V3c-2 0-4 .5-5.5 1.5zM8 4.5v9"),

    /** A bookmark, keeping a place to come back to. */
    BOOKMARK("M5.5 2.5h5a1 1 0 0 1 1 1v11L8 12l-3.5 2.5v-11a1 1 0 0 1 1-1z"),

    /** A line leaving another, branching something off, such as a version. */
    BRANCH("M4.5 1.5v9M6.5 12.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM13.5 4.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM11.5 6.5c0 3.5-2 6-5 6"),

    /** A briefcase, standing for business or a portfolio. */
    BRIEFCASE("M2.5 5.5h11a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-6a1 1 0 0 1 1-1zM5.5 5.5v-2a1 1 0 0 1 1-1h3a1 1 0 0 1 1 1v2M1.5 9.5h13"),

    /** A bug, standing for a defect, such as one to report. */
    BUG("M11.5 10a3.5 4 0 1 1-7 0a3.5 4 0 1 1 7 0zM5.68 7a2.32 2.32 0 0 1 4.63 0M8 7V14M4.76 8.5L2.5 7M11.24 8.5L13.5 7M4.53 10.5L2.5 10.5M11.47 10.5L13.5 10.5M5.27 12.5L2.5 13.5M10.73 12.5L13.5 13.5M6.84 5L5.5 3M9.16 5L10.5 3"),

    /** An office building, standing for a company. */
    BUILDING("M3.5 14.5v-12a1 1 0 0 1 1-1h7a1 1 0 0 1 1 1v12M1.5 14.5h13M5.5 4.5h1M9.5 4.5h1M5.5 7.5h1M9.5 7.5h1M5.5 10.5h1M9.5 10.5h1M6.5 14.5v-2h3v2"),

    /** A cake with a candle, standing for a birthday or a celebration. */
    CAKE("M2.5 14.5v-5a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v5M1.5 14.5h13M2.5 11.5c1.5 0 1.5 1 2.75 1s1.25-1 2.75-1 1.5 1 2.75 1 1.25-1 2.75-1M8 8.5v-3M8 1.5c.75 1 1 1.5 1 2a1 1 0 0 1-2 0c0-.5.25-1 1-2z"),

    /** A calculator, calculating something, such as a loan. */
    CALCULATOR("M4.5 1.5h7a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM5.5 3.5h5v2h-5zM5.5 7.5h.01M8 7.5h.01M10.5 7.5h.01M5.5 10h.01M8 10h.01M10.5 10h.01M5.5 12.5h.01M8 12.5h.01M10.5 12.5h.01"),

    /** A calendar, picking a date. */
    CALENDAR("M3.5 3.5h9a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1zM2.5 6.5h11M5.5 2v3M10.5 2v3"),

    /** A camera, taking a photo, such as of a document. */
    CAMERA("M2.5 4.5h2.5l1-2h4l1 2h2.5a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM10.5 9a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0z"),

    /** A payment card, standing for a card or a card payment. */
    CARD("M3 3.5h10a1.5 1.5 0 0 1 1.5 1.5v6a1.5 1.5 0 0 1-1.5 1.5H3A1.5 1.5 0 0 1 1.5 11V5A1.5 1.5 0 0 1 3 3.5zM1.5 6.5h13M4.5 9.5h2"),

    /** A shopping cart, standing for a purchase or an order. */
    CART("M1.5 2.5h2l1.5 8h8l1.5-6H3.88M7 13.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM13 13.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0z"),

    /** A security camera, standing for video surveillance. */
    CCTV("M1.62 5.33L11.02 1.91l1.36 3.76-9.4 3.42zM2.56 4.99l1.36 3.76M10.5 6.35v5.15h4M14.5 9.5v4"),

    /** A line rising over two axes, analysing values in a chart. */
    CHART("M2.5 2.5v11h11M4.5 10.5l3-3 2 2 4-4.5"),

    /** A tick, validating something. */
    CHECK("M3 8.5l3 3 7-7"),

    /** Ticked lines, standing for a list of tasks. */
    CHECKLIST("M2.5 5l1.5 1.5 2.5-2.5M8.5 5.5h5M2.5 11l1.5 1.5 2.5-2.5M8.5 11.5h5"),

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

    /** A cloud, standing for a remote service or storage. */
    CLOUD("M4.5 12.5H11.5A3 3 0 1 0 11.37 6.5A4 4 0 0 0 3.51 7.71A2.5 2.5 0 0 0 4.5 12.5z"),

    /** Angle brackets around a slash, standing for source code. */
    CODE("M5 4.5L1.5 8L5 11.5M11 4.5L14.5 8L11 11.5M9 3l-2 10"),

    /** A cup of coffee, standing for a break or a coffee shop. */
    COFFEE("M2.5 6.5h9v4a3 3 0 0 1-3 3h-3a3 3 0 0 1-3-3zM11.5 7.5h1a2 2 0 0 1 0 4h-1M5.5 1.5v3M8.5 1.5v3"),

    /** Two coins, standing for money, such as a fee. */
    COINS("M9.5 6a3.5 3.5 0 1 1-7 0a3.5 3.5 0 1 1 7 0zM9.46 6.54A3.5 3.5 0 1 1 6.54 9.46M6 4.5v3"),

    /** Two chevrons pointing up, collapsing every node of a tree. */
    COLLAPSE_ALL("M4.5 7.5L8 4l3.5 3.5M4.5 12L8 8.5l3.5 3.5"),

    /** A frame split in three, standing for the columns of a table. */
    COLUMNS("M3 2.5h10a1.5 1.5 0 0 1 1.5 1.5v8a1.5 1.5 0 0 1-1.5 1.5H3A1.5 1.5 0 0 1 1.5 12V4A1.5 1.5 0 0 1 3 2.5zM5.5 2.5v11M10.5 2.5v11"),

    /** A speech bubble, commenting on something. */
    COMMENT("M3.5 2.5h9a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-5l-3 2.5v-2.5h-1a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM5.5 5.5h5M5.5 8.5h3"),

    /** Two arrows pointing at opposite sides, comparing two things. */
    COMPARE("M2.5 5.5h10M10 3l2.5 2.5L10 8M13.5 10.5h-10M6 8l-2.5 2.5L6 13"),

    /** Two pages over each other, copying something. */
    COPY("M5.5 4.5h7a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM2.5 10.5v-7a1 1 0 0 1 1-1h7"),

    /** A mouse pointer, standing for a click or a selection. */
    CURSOR("M3.5 1.5v11l2.75-2.25 2 4.25 1.75-.75-2-4.25H11.5z"),

    /** Scissors, cutting something. */
    CUT("M6.5 11.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM13.5 11.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM6 10L12 2.5M10 10L4 2.5"),

    /** A gauge, standing for a dashboard. */
    DASHBOARD("M3.76 13.24A6 6 0 1 1 12.24 13.24M9 9a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM8.58 8.19L10.5 5.5"),

    /** A cylinder, standing for a database. */
    DATABASE("M12.5 4a4.5 1.5 0 1 1-9 0a4.5 1.5 0 1 1 9 0zM3.5 4v8a4.5 1.5 0 0 0 9 0V4M3.5 8a4.5 1.5 0 0 0 9 0"),

    /** A bin, deleting something. */
    DELETE("M3 4.5h10M6.5 4.5V3a.5.5 0 0 1 .5-.5h2a.5.5 0 0 1 .5.5v1.5M4.5 4.5l.7 8.6a1 1 0 0 0 1 .9h3.6a1 1 0 0 0 1-.9l.7-8.6M6.5 7v4.5M9.5 7v4.5"),

    /** A monitor, standing for a computer or the system, such as its theme. */
    DESKTOP("M2.5 2.5h11a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM8 11.5v2M5.5 13.5h5"),

    /** A pencil, editing something. */
    EDIT("M10.5 2.5l3 3-8 8h-3v-3zM9 4l3 3"),

    /** A graduation cap, standing for education, such as school fees. */
    EDUCATION("M8 2.5l6.5 3-6.5 3-6.5-3zM4.5 6.88v3.62c0 1.1 1.57 2 3.5 2s3.5-.9 3.5-2V6.88M14.5 5.5V10"),

    /** An exclamation mark in a circle, telling an error. */
    ERROR("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM8 5v3.5M8 11h.01"),

    /** Two chevrons pointing down, expanding every node of a tree. */
    EXPAND_ALL("M4.5 4L8 7.5L11.5 4M4.5 8.5L8 12l3.5-3.5"),

    /** An arrow rising out of a tray, exporting something. */
    EXPORT("M8 9.5v-7M5 5.5l3-3 3 3M2.5 10v2.5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1V10"),

    /** An arrow leaving a box, opening something outside the application. */
    EXTERNAL_LINK("M12.5 9v3.5a1 1 0 0 1-1 1h-8a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1H7M9.5 2.5h4v4M13.5 2.5l-6 6"),

    /** An eyedropper, picking a color. */
    EYEDROPPER("M8.5 5 11 2.5a1.77 1.77 0 0 1 2.5 2.5L11 7.5M7.5 4l4.5 4.5M9.25 5.75 3.5 11.5l-1 2 2-1 5.75-5.75"),
    /** A blank page, standing for a file or creating one. */
    FILE("M4.5 1.5h5l3 3v9a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM9.5 1.5v3h3"),

    /** A funnel, filtering what is listed. */
    FILTER("M2.5 3.5h11L9 9v4l-2-1.5V9z"),

    /** A fingerprint, standing for an identity check. */
    FINGERPRINT("M2.5 11V8a5.5 5.5 0 0 1 11 0v1M4.5 13V8a3.5 3.5 0 0 1 7 0v3.5M6.5 10V8a1.5 1.5 0 0 1 3 0v6"),

    /** A flag, marking something to follow up. */
    FLAG("M3.5 14.5v-12h9l-2 3 2 3h-9"),

    /** A flame, standing for heating or for something trending. */
    FLAME("M8 14.5a4.5 4.5 0 0 1-4.5-4.5c0-2.5 1.5-3.5 2-5.5 1 1 1.5 2 1.5 3 1-1.5 2-4 1.5-6 3 1.5 4 5 4 8.5a4.5 4.5 0 0 1-4.5 4.5z"),

    /** A flask, standing for an experiment, such as a feature in preview. */
    FLASK("M6.5 1.5V6L2.93 13.6Q2.5 14.5 3.5 14.5h9q1 0 .57-.9L9.5 6V1.5M5.5 1.5h5M4.39 10.5h7.22"),

    /** A folder, standing for a section grouping details. */
    FOLDER("M1.5 4a1.5 1.5 0 0 1 1.5-1.5h3l1.5 1.5h5.5a1.5 1.5 0 0 1 1.5 1.5v6.5a1.5 1.5 0 0 1-1.5 1.5h-10a1.5 1.5 0 0 1-1.5-1.5z"),

    /** A function sign, standing for a formula or a computed value. */
    FORMULA("M2.5 13.5c1.25 0 2-.75 2.25-2l1.5-7c.25-1.25 1-2 2.25-2M3.5 6.5H8M9.5 8.5l4 5M13.5 8.5l-4 5"),

    /** A snowflake, freezing something for a while, such as a card. */
    FREEZE("M8 1.5v13M2.37 4.75l11.26 6.5M2.37 11.25l11.26-6.5M6.5 2.5L8 4l1.5-1.5M6.5 13.5L8 12l1.5 1.5M12.01 3.95L11.46 6l2.05.55M13.51 9.45L11.46 10l.55 2.05M2.49 9.45L4.54 10l-.55 2.05M3.99 3.95L4.54 6l-2.05.55"),

    /** A fuel pump, standing for fuel or a fuel expense. */
    FUEL("M3.5 14.5V3.5a1 1 0 0 1 1-1h5a1 1 0 0 1 1 1v11M2.5 14.5h9M5.5 4.5h3v3h-3zM10.5 8.5h1a1 1 0 0 1 1 1v2.5a1 1 0 0 0 2 0V6.5l-2-2"),

    /** A gamepad, standing for games or leisure. */
    GAMEPAD("M4.5 4.5h7a3 3 0 0 1 3 3v3a2 2 0 0 1-3.6 1.2L10 10.5H6l-.9 1.2A2 2 0 0 1 1.5 10.5v-3a3 3 0 0 1 3-3zM4.5 6v3M3 7.5h3M10.5 8.5h.01M12.5 6.5h.01"),

    /** A gem, standing for something of value, such as a premium plan. */
    GEM("M4.5 2.5h7l3 4-6.5 8-6.5-8zM1.5 6.5h13M7 2.5 5.5 6.5 8 14.5l2.5-8L9 2.5"),

    /** A wrapped gift, standing for a present or a reward. */
    GIFT("M1.5 5.5h13v3h-13zM2.5 8.5v5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1v-5M8 5.5v9M8 5.5c-1.5 0-4-.5-3.5-2s3 .5 3.5 2c.5-1.5 3-3.5 3.5-2s-2 2-3.5 2"),

    /** A globe, standing for something international, such as a payment abroad. */
    GLOBE("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM2 8h12M8 2c1.5 1.6 2.3 3.7 2.3 6s-.8 4.4-2.3 6c-1.5-1.6-2.3-3.7-2.3-6s.8-4.4 2.3-6z"),

    /** Four tiles, showing things as a grid. */
    GRID("M3.5 2.5h2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1zM10.5 2.5h2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1zM3.5 9.5h2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1zM10.5 9.5h2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1z"),

    /** Two people, standing for a group or a team. */
    GROUP("M8 5.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM1.5 13.5c0-2.5 2-4 4.5-4s4.5 1.5 4.5 4zM10 3.75a2 2 0 1 1 0 3.5M11.5 9.6c1.75.4 3 1.9 3 3.9h-2"),

    /** A hash sign, standing for a number, such as a reference. */
    HASH("M6.5 2.5l-1 11M10.5 2.5l-1 11M2.5 5.5h11M2.5 10.5h11"),

    /** A heart, standing for a like or a donation. */
    HEART("M8 13.5C4.5 11.25 1.5 8.75 1.5 5.75a3.25 3.25 0 0 1 6.5 0a3.25 3.25 0 0 1 6.5 0c0 3-3 5.5-6.5 7.75z"),

    /** A question mark in a circle, opening some help. */
    HELP("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM6.5 6.5a1.5 1.5 0 1 1 2.1 1.4c-.4.2-.6.5-.6.9v.6M8 11.25h.01"),

    /** A dash, hiding a tool window. */
    HIDE("M3.5 8.5h9"),

    /** Boxes branching from a box above, showing a hierarchy, such as an organization. */
    HIERARCHY("M6.5 1.5h3v3h-3zM1.5 11.5h3v3h-3zM6.5 11.5h3v3h-3zM11.5 11.5h3v3h-3zM8 4.5v7M3 11.5V8h10v3.5"),

    /** A clock in a circular arrow, showing what happened before. */
    HISTORY("M2.5 8a5.5 5.5 0 1 0 1.61-3.89L2.5 5.5M2.5 2.5v3h3M8 5v3l2 1.5"),

    /** A house, going to the start page. */
    HOME("M2.5 7.5L8 2.5l5.5 5M4 6.5v6a1 1 0 0 0 1 1h2v-4h2v4h2a1 1 0 0 0 1-1v-6"),

    /** A hook, standing for a webhook or another callback. */
    HOOK("M12 3a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM10.5 4.5v6a3.5 3.5 0 0 1-7 0V8l2 2"),
    /** An identity card, standing for an identity to check. */
    ID_CARD("M3 3.5h10a1.5 1.5 0 0 1 1.5 1.5v6a1.5 1.5 0 0 1-1.5 1.5H3A1.5 1.5 0 0 1 1.5 11V5A1.5 1.5 0 0 1 3 3.5zM7 7a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM3.5 10.5c.3-.9 1.1-1.5 2-1.5s1.7.6 2 1.5M9.5 6.5h3M9.5 9.5h2"),

    /** A landscape in a frame, standing for an image. */
    IMAGE("M3.5 2.5h9a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1zM12 5.5a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM2.5 11.5L6 8l2.5 2.5L10 9l3.5 3.5"),

    /** An arrow falling into a tray, importing something. */
    IMPORT("M8 2.5v7M5 6.5l3 3 3-3M2.5 10v2.5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1V10"),

    /** An arrow pointing down and left, standing for something received, such as a credit. */
    INCOMING("M11.5 4.5l-7 7M4.5 6.5v5h5"),

    /** An infinity sign, standing for no limit, such as an unlimited plan. */
    INFINITY("M8 8c-1.5-2-2.5-2.5-4-2.5a2.5 2.5 0 0 0 0 5c1.5 0 2.5-.5 4-2.5s2.5-2.5 4-2.5a2.5 2.5 0 0 1 0 5c-1.5 0-2.5-.5-4-2.5z"),

    /** An i in a circle, giving some information. */
    INFO("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM8 7.5V11M8 5h.01"),

    /** A key, standing for a credential. */
    KEY("M8.5 10.5a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM7.62 8.38L13.5 2.5M11.5 4.5l2 2M9.5 6.5l1.5 1.5"),

    /** A keyboard, standing for the keyboard shortcuts. */
    KEYBOARD("M2.5 4.5h11a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1h-11a1 1 0 0 1-1-1v-6a1 1 0 0 1 1-1zM4 6.5h.01M6 6.5h.01M8 6.5h.01M10 6.5h.01M12 6.5h.01M5 8.5h.01M7 8.5h.01M9 8.5h.01M11 8.5h.01M5.5 10.5h5"),

    /** Two stacked sheets, standing for layers. */
    LAYERS("M8 2.5l6.5 3.5L8 9.5L1.5 6zM1.5 9.5L8 13l6.5-3.5"),

    /** A light bulb, standing for an idea or a tip. */
    LIGHTBULB("M6 11.5c0-2-2.5-3-2.5-5.5a4.5 4.5 0 0 1 9 0c0 2.5-2.5 3.5-2.5 5.5zM6.5 13.5h3"),

    /** Two chain links, linking something. */
    LINK("M7 9a2.5 2.5 0 0 0 3.5 0l2-2a2.5 2.5 0 0 0-3.5-3.5l-.75.75M9 7a2.5 2.5 0 0 0-3.5 0l-2 2a2.5 2.5 0 0 0 3.5 3.5l.75-.75"),

    /** Square brackets around dots, standing for a list of values. */
    LIST("M5.5 2.5h-2v11h2M10.5 2.5h2v11h-2M6 8h.01M8 8h.01M10 8h.01"),

    /** A map pin, standing for a place, such as an address. */
    LOCATION("M12.5 6.5c0 3.5-4.5 8-4.5 8s-4.5-4.5-4.5-8a4.5 4.5 0 0 1 9 0zM9.5 6.5a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0z"),

    /** A closed padlock, locking something. */
    LOCK("M4.5 7.5h7a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1zM5.5 7.5V5a2.5 2.5 0 0 1 5 0v2.5"),

    /** An arrow leaving a door, logging out. */
    LOG_OUT("M6.5 2.5h-3a1 1 0 0 0-1 1v9a1 1 0 0 0 1 1h3M6.5 8h7M10.5 5l3 3-3 3"),

    /** An envelope, sending a message. */
    MAIL("M3.5 3.5h9a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM2.5 4.5L8 8.5l5.5-4"),

    /** A folded map, standing for a map, such as one of the branches. */
    MAP("M1.5 4l4-1.5 5 2 4-1.5v9.5l-4 1.5-5-2-4 1.5zM5.5 2.5V12M10.5 4.5V14"),

    /** A mask, standing for fraud or for masked data, such as a card number. */
    MASK("M8 6c-1.5-1-3.5-1.5-5-1.5-1 0-1.5.5-1.5 1.5 0 3 1.5 5.5 4 5.5 1.5 0 2-1.5 2.5-1.5s1 1.5 2.5 1.5c2.5 0 4-2.5 4-5.5 0-1-.5-1.5-1.5-1.5-1.5 0-3.5.5-5 1.5zM6.5 7.5a1.5 1 0 1 1-3 0a1.5 1 0 1 1 3 0zM12.5 7.5a1.5 1 0 1 1-3 0a1.5 1 0 1 1 3 0z"),
    /** Arrows pointing out to two corners, maximizing something, such as a tool window. */
    MAXIMIZE("M9.5 6.5l4-4M10 2.5h3.5V6M6.5 9.5l-4 4M6 13.5H2.5V10"),

    /** A megaphone, standing for an announcement. */
    MEGAPHONE("M5.5 5.5l6-3v11l-6-3h-3a1 1 0 0 1-1-1v-3a1 1 0 0 1 1-1zM5.5 5.5v5M3.5 10.5v4h2v-4M13.5 6.5a2 2 0 0 1 0 3"),

    /** Three lines, opening the main menu where the operating system has no menu bar of its own. */
    MENU("M2.5 4.5h11M2.5 8.5h11M2.5 12.5h11"),

    /** Two lines joining into an arrow, merging something. */
    MERGE("M5 5.5l3-3 3 3M8 2.5V8a2.5 2.5 0 0 1-.73 1.77L3.5 13.5M12.5 13.5l-3-3"),

    /** A microphone, standing for voice input or a recording. */
    MICROPHONE("M10.5 4v3a2.5 2.5 0 0 1-5 0V4a2.5 2.5 0 0 1 5 0zM3.5 7a4.5 4.5 0 0 0 9 0M8 11.5v3M5.5 14.5h5"),

    /** A mobile phone, standing for a mobile device. */
    MOBILE("M5.5 1.5h5a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1h-5a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM7.5 12.5h1"),

    /** A crescent moon, standing for the night, such as the dark theme. */
    MOON("M13.9 9.07A6 6 0 1 1 6.93 2.1a5 5 0 0 0 6.97 6.97z"),

    /** Three dots, opening a menu of more actions. */
    MORE("M4.5 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM9 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM13.5 8a1 1 0 1 1-2 0a1 1 0 1 1 2 0z"),

    /** A mountain, standing for the outdoors or a goal to reach. */
    MOUNTAIN("M1.5 13.5L6 2.5l3.25 7L11 6.5l3.5 7zM4.77 5.5l1.23 1 1.39-1"),

    /** Two notes, standing for music or entertainment. */
    MUSIC("M5.5 12.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM13.5 10.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM5.5 12.5v-9l8-2v9"),

    /** Braces, standing for an object holding values. */
    OBJECT("M6 2.5C4.9 2.5 4.5 3.1 4.5 4.2v1.9c0 1.1-.6 1.9-1.6 1.9c1 0 1.6.8 1.6 1.9v1.9c0 1.1.4 1.7 1.5 1.7M10 2.5c1.1 0 1.5.6 1.5 1.7v1.9c0 1.1.6 1.9 1.6 1.9c-1 0-1.6.8-1.6 1.9v1.9c0 1.1-.4 1.7-1.5 1.7"),

    /** An open folder, opening a file. */
    OPEN("M1.5 12.5v-8A1.5 1.5 0 0 1 3 3h3l1.5 1.5h5A1.5 1.5 0 0 1 14 6v1M1.5 12.5l2-5.5h11l-2 5.5z"),

    /** An arrow pointing up and right, standing for something sent, such as a debit. */
    OUTGOING("M4.5 11.5l7-7M6.5 4.5h5v5"),

    /** A taped box, standing for a parcel to deliver. */
    PACKAGE("M8 1.5l5.5 2.75v7.5L8 14.5l-5.5-2.75v-7.5zM2.5 4.25L8 7l5.5-2.75M8 7v7.5M5.25 2.88l5.5 2.75v3.75"),

    /** A painter's palette, standing for colors, such as a theme. */
    PALETTE("M8 14.5A6.5 6.5 0 1 1 14.5 8c0 1.66-1.34 2.5-3 2.5h-1a1.5 1.5 0 0 0-1.06 2.56a1.25 1.25 0 0 1-1.44 1.44zM5 8.5h.01M5.5 5.5h.01M8.5 4h.01M11.5 5.5h.01"),

    /** Asterisks over a line, standing for a password. */
    PASSWORD("M3.5 4v4M2 5l3 2M2 7l3-2M8 4v4M6.5 5l3 2M6.5 7l3-2M12.5 4v4M11 5l3 2M11 7l3-2M2.5 12.5h11"),

    /** A clipboard, pasting something. */
    PASTE("M5.5 3.5h-1a1 1 0 0 0-1 1v8a1 1 0 0 0 1 1h7a1 1 0 0 0 1-1v-8a1 1 0 0 0-1-1h-1M6 2.5h4v2H6z"),

    /** Two bars, pausing something running. */
    PAUSE("M5.5 3.5v9M10.5 3.5v9"),

    /** A chess pawn, standing for a strategy or a game. */
    PAWN("M10 3.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM5.5 6.5h5M6.5 6.5c0 2.5-.5 4.5-1.5 6h6c-1-1.5-1.5-3.5-1.5-6M3.5 12.5h9v2h-9z"),

    /** A payment terminal, standing for a payment at a point of sale. */
    PAYMENT_TERMINAL("M4.5 4.5h7a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1zM5.5 4.5v-3h5v3M5.5 6.5h5v2h-5zM5.5 10.5h.01M8 10.5h.01M10.5 10.5h.01M5.5 12.5h.01M8 12.5h.01M10.5 12.5h.01"),

    /** An hourglass, telling that something is pending, such as a payment. */
    PENDING("M4.5 2.5h7M4.5 13.5h7M5.5 2.5v2.5L8 8l-2.5 3v2.5M10.5 2.5v2.5L8 8l2.5 3v2.5"),

    /** A percent sign, standing for a rate, such as an interest rate. */
    PERCENT("M12.5 3.5l-9 9M6.5 5a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM12.5 11a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0z"),

    /** A head over shoulders, standing for a person, such as a user. */
    PERSON("M10.5 5a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0zM3.5 13.5c0-2.5 2-4.5 4.5-4.5s4.5 2 4.5 4.5z"),

    /** A telephone handset, calling someone. */
    PHONE("M2.5 2.5H7A6.5 6.5 0 0 0 7.47 4.93L5.62 5.68A8.5 8.5 0 0 0 10.32 10.38L11.07 8.53A6.5 6.5 0 0 0 13.5 9V13.5A11 11 0 0 1 2.5 2.5z"),

    /** A pie with a slice pulled out, showing the shares of a whole. */
    PIE_CHART("M7.5 3.5A5 5 0 1 0 12.5 8.5H7.5zM9.5 1.5A5 5 0 0 1 14.5 6.5H9.5z"),

    /** A piggy bank with a coin, standing for savings. */
    PIGGY_BANK("M12.5 9.5a5 3.5 0 1 1-10 0a5 3.5 0 1 1 10 0zM14 9.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM9 6.16L10 4.5L11 7M4.5 12.3V14.5M10.5 12.3V14.5M10 8.5h.01M8.5 3a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0z"),

    /** A pin, keeping a tab open and first. */
    PIN("M5.5 2.5h5M6.5 2.5v4l-2 3h7l-2-3v-4M8 9.5v4"),

    /** A plane, standing for travel, such as a flight. */
    PLANE("M8 1.5c.9 0 1.5 1.1 1.5 2.5v2.5l5 3v1.5l-5-1.5v2.5l2 1.25v1.25l-3.5-.75-3.5.75v-1.25l2-1.25v-2.5l-5 1.5v-1.5l5-3V4c0-1.4.6-2.5 1.5-2.5z"),

    /** A plug, standing for a connection or a plugin. */
    PLUG("M4.5 5.5h7V8a3.5 3.5 0 0 1-7 0zM6.5 5.5v-4M9.5 5.5v-4M8 11.5v3"),

    /** A plus over a minus, standing for an adjustment, such as of a balance. */
    PLUS_MINUS("M8 2.5v6M5 5.5h6M5 12.5h6"),
    /** A power symbol, turning something on or off. */
    POWER("M11.54 4.29a5.5 5.5 0 1 1-7.08 0M8 1.5v6"),

    /** A printer, printing something. */
    PRINT("M4.5 6.5v-4h7v4M4.5 11.5h-1a1 1 0 0 1-1-1v-3a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v3a1 1 0 0 1-1 1h-1M4.5 9.5h7v4h-7z"),

    /** A dot, standing for a single value. */
    PROPERTY("M10.5 8a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0z"),

    /** A puzzle piece, standing for an extension or an integration. */
    PUZZLE("M2.5 13.5v-9H6a1.5 1.5 0 1 1 2 0h3.5V8a1.5 1.5 0 1 1 0 2v3.5z"),

    /** A QR code, standing for a code to scan, such as the one of a bill. */
    QR_CODE("M2.5 2.5h4v4h-4zM9.5 2.5h4v4h-4zM2.5 9.5h4v4h-4zM4.5 4.5h.01M11.5 4.5h.01M4.5 11.5h.01M9.5 9.5h2M13.5 9.5h.01M11.5 11.5v2h2M9.5 13.5h.01"),

    /** Quotation marks, standing for a quote, such as a testimonial. */
    QUOTE("M2.5 3.5h4v4l-1.5 4h-2l1.5-4h-2zM9.5 3.5h4v4l-1.5 4h-2l1.5-4h-2z"),

    /** A receipt, standing for a proof of payment or a bill. */
    RECEIPT("M3.5 14.5v-13h9v13l-1.5-1-1.5 1-1.5-1-1.5 1-1.5-1-1.5 1zM5.5 4.5h5M5.5 7.5h5M5.5 10.5h3"),

    /** A page, standing for a record. */
    RECORD("M4.5 1.5h5l3 3v9a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1zM9.5 1.5v3h3M5.5 8.5h5M5.5 11.5h5"),

    /** A table, standing for the records listed. */
    RECORDS("M4 2.5h8A1.5 1.5 0 0 1 13.5 4v8a1.5 1.5 0 0 1-1.5 1.5H4A1.5 1.5 0 0 1 2.5 12V4A1.5 1.5 0 0 1 4 2.5zM2.5 6.5h11M2.5 10h11M6.5 6.5v7"),

    /** An arrow turning right, doing again what was undone. */
    REDO("M10.5 3.5l3 3-3 3M13.5 6.5h-7a3.5 3.5 0 0 0 0 7h3"),

    /** A circular arrow, loading again. */
    REFRESH("M12.76 10.75A5.5 5.5 0 1 1 11.89 4.11L13.5 5.5M13.5 2.5v3h-3"),

    /** A minus, removing something. */
    REMOVE("M3.5 8h9"),

    /** Two arrows in a loop, repeating something, such as a payment. */
    REPEAT("M2.5 7.5v-1a2 2 0 0 1 2-2h9M11 2l2.5 2.5L11 7M13.5 8.5v1a2 2 0 0 1-2 2h-9M5 9l-2.5 2.5L5 14"),

    /** Arrows pointing in from two corners, restoring something maximized. */
    RESTORE("M13.5 2.5l-4 4M9.5 3v3.5H13M2.5 13.5l4-4M6.5 13V9.5H3"),

    /** A road, standing for a route or a distance driven. */
    ROAD("M5.5 1.5L1.5 14.5M10.5 1.5l4 13M8 2v1.5M8 6v2M8 10.5v3"),

    /** A robot, standing for automation, such as a bot. */
    ROBOT("M3.5 5.5h9a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-6a1 1 0 0 1 1-1zM8 5.5v-2M9 2.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0zM5.5 8.5v1M10.5 8.5v1M6.5 11.5h3M1.5 8.5v2M14.5 8.5v2"),

    /** A ruler, standing for measurements or dimensions. */
    RULER("M1.5 4.5h13v7h-13zM3.5 4.5V8M5.5 4.5v2M7.5 4.5V8M9.5 4.5v2M11.5 4.5V8"),

    /** A triangle pointing right, running something. */
    RUN("M5 3.5v9l7.5-4.5z"),

    /** A safe, standing for safekeeping or custody. */
    SAFE("M3.5 2.5h9a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1zM10.5 7.5a2.5 2.5 0 1 1-5 0a2.5 2.5 0 1 1 5 0zM8 7.5h.01M4.5 12.5v2M11.5 12.5v2"),

    /** A floppy disk, saving something. */
    SAVE("M3.5 2.5h7l3 3v7a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1zM5.5 2.5v3h4v-3M5 13.5v-4h6v4"),

    /** Corners around a line, scanning something, such as a code or a document. */
    SCAN("M2.5 5.5v-2a1 1 0 0 1 1-1h2M10.5 2.5h2a1 1 0 0 1 1 1v2M13.5 10.5v2a1 1 0 0 1-1 1h-2M5.5 13.5h-2a1 1 0 0 1-1-1v-2M4.5 8h7"),

    /** A calendar with a clock, standing for something scheduled, such as a payment. */
    SCHEDULE("M7.5 13.5h-4a1 1 0 0 1-1-1v-8a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v3M2.5 6.5h11M5.5 2v3M10.5 2v3M14.5 11.5a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM11.5 10v1.5l1 1"),

    /** A magnifier, searching something. */
    SEARCH("M10.5 7a3.5 3.5 0 1 1-7 0a3.5 3.5 0 1 1 7 0zM9.5 9.5l4 4"),

    /** A paper plane, sending something, such as a payment order. */
    SEND("M13.5 2.5L7 9M13.5 2.5l-4 11L7 9 2.5 6.5z"),

    /** Two rack units, standing for a server. */
    SERVER("M3.5 2.5h9a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1zM3.5 9.5h9a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1zM5.5 4.5h2M10.5 4.5h.01M5.5 11.5h2M10.5 11.5h.01"),

    /** A gear, opening the settings. */
    SETTINGS("M12.76 6.46L14.38 6.76v2.48l-1.62.31A5 5 0 0 1 11.72 11.35l.55 1.56-2.15 1.24-1.08-1.25A5 5 0 0 1 6.96 12.89l-1.08 1.25-2.15-1.24.55-1.56A5 5 0 0 1 3.24 9.55L1.62 9.24V6.76l1.62-.31A5 5 0 0 1 4.28 4.65l-.55-1.56 2.15-1.24 1.08 1.25A5 5 0 0 1 9.04 3.11l1.08-1.25 2.15 1.24-.55 1.56A5 5 0 0 1 12.76 6.46zM10 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0z"),

    /** Three linked dots, sharing something. */
    SHARE("M13.5 3.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM6.5 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM13.5 12.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM6.18 6.92l3.64-2.34M6.18 9.08l3.64 2.34"),

    /** A shield, standing for protection, such as against fraud. */
    SHIELD("M8 1.5l5.5 2v4.5c0 3-2.5 5.3-5.5 6.5c-3-1.2-5.5-3.5-5.5-6.5V3.5z"),

    /** Two crossing arrows, shuffling something into a random order. */
    SHUFFLE("M1.5 4.5h2l7.5 7h3.5M1.5 11.5h2l7.5-7h3.5M12.5 2.5l2 2-2 2M12.5 9.5l2 2-2 2"),

    /** Rising bars, standing for the strength of a signal. */
    SIGNAL("M1.5 14.5V12M5.5 14.5V9M9.5 14.5V6M13.5 14.5V3"),

    /** A signpost, standing for directions or a guide. */
    SIGNPOST("M7.5 1.5v13M7.5 3.5H12l1.5 1.5L12 6.5H7.5M7.5 8.5H3L1.5 10L3 11.5h4.5M5.5 14.5h4"),

    /** A flashing light, standing for an emergency or an incident. */
    SIREN("M4.5 12.5V9a3.5 3.5 0 0 1 7 0v3.5M2.5 12.5h11v2h-11zM8 1.5V3M2.5 4l1.5 1.5M13.5 4L12 5.5"),

    /** A smiling face, standing for feedback or satisfaction. */
    SMILE("M14.5 8a6.5 6.5 0 1 1-13 0a6.5 6.5 0 1 1 13 0zM5.5 6.5h.01M10.5 6.5h.01M5.5 10c.6.9 1.5 1.5 2.5 1.5s1.9-.6 2.5-1.5"),

    /** Arrows pointing up and down, sorting what is listed. */
    SORT("M5 13V3M2.5 5.5L5 3l2.5 2.5M11 3v10M8.5 10.5L11 13l2.5-2.5"),

    /** Two sparkles, standing for something generated, such as a suggestion. */
    SPARKLES("M6.5 4.5C6.5 7.5 8.5 9.5 11.5 9.5C8.5 9.5 6.5 11.5 6.5 14.5C6.5 11.5 4.5 9.5 1.5 9.5C4.5 9.5 6.5 7.5 6.5 4.5zM12 1.5C12 3 13 4 14.5 4C13 4 12 5 12 6.5C12 5 11 4 9.5 4C11 4 12 3 12 1.5z"),

    /** A rubber stamp, approving something, such as a payment. */
    STAMP("M10 3.5a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM7 5.23L6.5 8.5M9 5.23L9.5 8.5M2.5 8.5h11v3h-11zM2.5 13.5h11"),

    /** A star, marking something as a favorite. */
    STAR("M8 2.3L9.53 6.2L13.71 6.45L10.47 9.1L11.53 13.15L8 10.9L4.47 13.15L5.53 9.1L2.29 6.45L6.47 6.2z"),

    /** A square, stopping something running. */
    STOP("M5 4h6a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z"),

    /** A shop with an awning, standing for a merchant. */
    STORE("M2.5 6.5L4 2.5h8l1.5 4M2.5 6.5a1.83 1.83 0 0 0 3.67 0a1.83 1.83 0 0 0 3.67 0a1.83 1.83 0 0 0 3.67 0M3.5 9v4.5h9V9M6.5 13.5v-3h3v3"),

    /** A tick in a circle, telling a success. */
    SUCCESS("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM5.5 8.25l1.75 1.75l3.25-3.5"),

    /** A sigma, standing for a total. */
    SUM("M11.5 5V3.5h-7L8.5 8l-4 4.5h7V11"),

    /** A sun, standing for the day, such as the light theme. */
    SUN("M11 8a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM8 1.5V3M8 13v1.5M1.5 8H3M13 8h1.5M3.4 3.4l1.06 1.06M11.54 11.54l1.06 1.06M3.4 12.6l1.06-1.06M11.54 4.46l1.06-1.06"),

    /** A headset, standing for support, such as a help desk. */
    SUPPORT("M1.5 7.5h2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1h-1a1 1 0 0 1-1-1zM1.5 7.5a6.5 6.5 0 0 1 13 0v3a1 1 0 0 1-1 1h-1a1 1 0 0 1-1-1v-2a1 1 0 0 1 1-1h2M14.5 10.5v1a3 3 0 0 1-3 3H9"),

    /** A tag, labelling something. */
    TAG("M2.5 3.5v4.09a1 1 0 0 0 .29.7l5.92 5.92a1 1 0 0 0 1.41 0l4.09-4.09a1 1 0 0 0 0-1.41L8.29 2.79a1 1 0 0 0-.7-.29H3.5a1 1 0 0 0-1 1zM6.5 5.5a1 1 0 1 1-2 0a1 1 0 1 1 2 0z"),

    /** A target, standing for a goal or for locating something. */
    TARGET("M14 8a6 6 0 1 1-12 0a6 6 0 1 1 12 0zM11 8a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM8 8h.01"),

    /** A prompt in a window, standing for a terminal or a console. */
    TERMINAL("M3.5 2.5h9a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1zM5.5 6l2 2-2 2M8.5 10h2"),

    /** A letter T, standing for text or a font. */
    TEXT("M3.5 4V2.5h9V4M8 2.5v11M6 13.5h4"),
    /** A thermometer, standing for a temperature or the weather. */
    THERMOMETER("M8.5 8.9V3a1.5 1.5 0 0 0-3 0v5.9a3 3 0 1 0 3 0zM7 11.5V6M10.5 3.5h2M10.5 6.5h2"),

    /** A raised thumb, approving or liking something. */
    THUMBS_UP("M4.5 7.5l2.5-5a1.5 1.5 0 0 1 2.5 1.5l-.5 2.5h3.75a1.5 1.5 0 0 1 1.45 1.85l-1.2 5a1.5 1.5 0 0 1-1.45 1.15H4.5zM1.5 7.5h3v7h-3z"),

    /** A stopwatch, timing something. */
    TIMER("M13 9a5 5 0 1 1-10 0a5 5 0 1 1 10 0zM6.5 1.5h3M8 1.5V4M8 9V6.5M11.5 5.5l1-1"),

    /** A train, standing for public transport. */
    TRAIN("M5.5 1.5h5a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2h-5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2zM3.5 6.5h9M5.5 9.5h.01M10.5 9.5h.01M5.5 12.5l-1.5 2M10.5 12.5l1.5 2"),

    /** A fir tree, standing for nature or a park. */
    TREE("M8 1.5L4 6.5h2l-3 5h10l-3-5h2zM8 11.5v3"),

    /** A line falling to an arrow, standing for a fall, such as a loss. */
    TREND_DOWN("M1.5 4.5l4 4 3-3 6 6M10.5 11.5h4v-4"),

    /** A line rising to an arrow, standing for a rise, such as a gain. */
    TREND_UP("M1.5 11.5l4-4 3 3 6-6M10.5 4.5h4v4"),

    /** A truck, standing for a delivery or a shipment. */
    TRUCK("M9.5 11.5V3.5h-8v8H3M6 11.5h4M13 11.5h1.5V9L12 6.5H9.5M6 12a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0zM13 12a1.5 1.5 0 1 1-3 0a1.5 1.5 0 1 1 3 0z"),

    /** An umbrella, standing for insurance or a cover. */
    UMBRELLA("M1.5 8.5a6.5 6.5 0 0 1 13 0a2.5 2.5 0 0 0-3.25 0a2.5 2.5 0 0 0-3.25 0a2.5 2.5 0 0 0-3.25 0a2.5 2.5 0 0 0-3.25 0zM8 8.5V13a1.5 1.5 0 0 1-3 0"),

    /** An arrow turning left, undoing the last change. */
    UNDO("M5.5 3.5L2.5 6.5l3 3M2.5 6.5h7a3.5 3.5 0 0 1 0 7h-3"),

    /** An open padlock, unlocking something. */
    UNLOCK("M4.5 7.5h7a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1zM5.5 7.5V5a2.5 2.5 0 0 1 4.67-1.25"),

    /** A video camera, standing for a video call or a recording. */
    VIDEO("M2.5 4.5h7a1 1 0 0 1 1 1v5a1 1 0 0 1-1 1h-7a1 1 0 0 1-1-1v-5a1 1 0 0 1 1-1zM10.5 7l4-2v6l-4-2"),

    /** An eye, viewing something. */
    VIEW("M1.5 8s2.5-4.5 6.5-4.5s6.5 4.5 6.5 4.5s-2.5 4.5-6.5 4.5S1.5 8 1.5 8zM10 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0z"),

    /** An eye crossed out, standing for something hidden. */
    VIEW_OFF("M1.5 8s2.5-4.5 6.5-4.5s6.5 4.5 6.5 4.5s-2.5 4.5-6.5 4.5S1.5 8 1.5 8zM10 8a2 2 0 1 1-4 0a2 2 0 1 1 4 0zM2.5 2.5l11 11"),

    /** A brick wall, standing for a barrier, such as a firewall. */
    WALL("M1.5 3.5h13v9h-13zM1.5 6.5h13M1.5 9.5h13M5.5 3.5v3M10.5 3.5v3M3.5 6.5v3M8 6.5v3M12.5 6.5v3M5.5 9.5v3M10.5 9.5v3"),

    /** A wallet, standing for a balance or an electronic wallet. */
    WALLET("M12.5 6.5v-2a1 1 0 0 0-1-1h-8a1 1 0 0 0-1 1v8a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1v-3M14.5 6.5h-4a1.5 1.5 0 0 0 0 3h4zM10.5 8h.01"),

    /** A magic wand, standing for a wizard or an automatic action. */
    WAND("M2.5 13.5l6-6M10.5 1.5V3M10.5 8v1.5M6.5 5.5H8M13 5.5h1.5M8.5 3.5l-1-1M12.5 3.5l1-1M12.5 7.5l1 1M10.5 5.5h.01"),

    /** An exclamation mark in a triangle, warning about something. */
    WARNING("M8 2.5l6 10.5H2zM8 6.5v3M8 11.5h.01"),

    /** Waves over a dot, standing for a wireless network or a connection. */
    WIRELESS("M8 12.5h.01M5.88 10.38a3 3 0 0 1 4.24 0M3.76 8.26a6 6 0 0 1 8.48 0M1.64 6.14a9 9 0 0 1 12.72 0"),

    /** A wrench, standing for tools or maintenance. */
    WRENCH("M4.32 2.55L5.93 4.16L4.16 5.93L2.55 4.32A3.5 3.5 0 0 0 7.18 8.95L11.62 13.38A1.25 1.25 0 0 0 13.38 11.62L8.95 7.18A3.5 3.5 0 0 0 4.32 2.55z"),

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
