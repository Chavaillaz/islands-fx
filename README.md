# Islands FX

![Quality Gate](https://github.com/chavaillaz/islands-fx/actions/workflows/code-quality.yml/badge.svg)
![Dependency Check](https://github.com/chavaillaz/islands-fx/actions/workflows/dependency-check.yml/badge.svg)
[![Maven Central](https://maven-badges.sml.io/sonatype-central/com.chavaillaz/islands-fx/badge.svg?subject=Maven%20Central&color=blue)](https://maven-badges.sml.io/sonatype-central/com.chavaillaz/islands-fx)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Light and dark themes for JavaFX applications, and the workbench of their main window: its toolbar standing in the
title bar, its content and tool windows in rounded islands.

![The main window of an application in the dark theme, its orders in a tool window on the left, three of them open in
tabs in the middle, the first one pinned and the one selected under a banner telling its payment is overdue, its
properties on the right and a log below, two notifications over the bottom right corner](docs/screenshots/workbench-dark.png)

- **Workbench**: the main toolbar standing in the title bar of the window, beside the buttons of the operating system,
  the tool windows docked in rounded islands beside the content or under it, their buttons on stripes along the sides,
  and the status bar with its breadcrumbs and the tasks running. The user moves a tool window to another side by
  dragging its button. The main menu stands in the menu bar of macOS, and elsewhere in a menu opened by the first
  button of the main toolbar. The tabs of the content pin, and ask before closing with changes not saved.
  Notifications show over the window, a search finds any action and what the application adds, such as its records,
  and the window opens as the user left it.
- **Themes**: a light and a dark one, or the one following the appearance of the operating system, applied to every
  window of the application, its dialogs included, with the standard controls and charts of JavaFX styled flat to
  match. An application derives its own from them, and chooses their accent color.
- **Actions**: what the user can do, described once and shown as menu items, toolbar buttons or tool window buttons
  that follow whether it is enabled or selected. A registry knows them by identifier: their shortcuts work wherever
  the focus stands in the window, a part of the window can have actions of its own, and the user changes their
  shortcuts in an editor.
- **Controls**: a badge, a banner, breadcrumbs, an empty state, a search field, a time field, a switch, segmented
  buttons, a popover, a toast, dropdown and split buttons, the rows of tables tinted after a tone, the inputs failing
  validation marked, and style classes for the texts.
- **Icons**: outlines drawn on a grid of 16 pixels and colored by the theme, to which an application adds its own.

It is not a framework: an application keeps its own structure, controllers and FXML, and builds its main window from
these parts, which are controls of JavaFX.

## Requirements

- **Java 25** or later
- **JavaFX 27** or later, which the application provides: the title bar of the window is a `HeaderBar` of JavaFX 27

## Installation

The dependency is available in Maven Central, along with JavaFX, which the application provides:

```xml
<dependency>
    <groupId>com.chavaillaz</groupId>
    <artifactId>islands-fx</artifactId>
    <version>1.1.0</version>
</dependency>
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>27.0.1.1</version>
</dependency>
```

On the module path, the library is the module `com.chavaillaz.javafx.islands`, which requires JavaFX, the preferences API
of Java (`java.prefs`) and the JSpecify API transitively:

```java
requires com.chavaillaz.javafx.islands;
```

The module of JSpecify is then needed at run time as well, which the dependency brings: an application declaring
JSpecify itself keeps it in the `compile` scope, the `provided` one leaving it out of the run, which then fails.

### Snapshots

Every push to `master` passing the code quality checks publishes its snapshot, under the version of its POM, to
[GitHub Packages](https://github.com/chavaillaz/islands-fx/packages), for an application to try a change before
its release. Maven downloads the latest build of that version once it looks for a newer one: once a day, or at
every build run with `-U`. GitHub asks for a token to download from it, even for a public package: a personal
access token (classic) with the `read:packages` scope, which goes in the settings of Maven (`~/.m2/settings.xml`)
under the identifier of the repository the application declares:

```xml
<repository>
    <id>github-islands-fx</id>
    <url>https://maven.pkg.github.com/chavaillaz/islands-fx</url>
    <releases>
        <enabled>false</enabled>
    </releases>
</repository>
```

```xml
<server>
    <id>github-islands-fx</id>
    <username>YOUR_GITHUB_USERNAME</username>
    <password>YOUR_TOKEN</password>
</server>
```

## Showcase

The showcase is the main window of an application taking orders, laid out by the workbench, and a gallery of the
controls of JavaFX and of the library, each in its usual states, in the theme the user chooses in its menus. It stands
among the tests, from which a clone of the repository opens it:

```shell
mvn -Pshowcase
```

![The search of the actions over the main window, in the light theme](docs/screenshots/workbench-light.png)

![The gallery of the controls in the light theme](docs/screenshots/controls-light.png)

![The gallery of the controls in the dark theme](docs/screenshots/controls-dark.png)

## Usage

### The main window

```java
private WorkbenchWindow window;

@Override
public void start(Stage stage) {
    ThemeManager themes = new ThemeManager(ThemeMode.SYSTEM);
    themes.install();

    Workbench workbench = new Workbench();
    window = WorkbenchWindow.builder(stage, workbench, themes)
            .state(StateStore.of(Preferences.userNodeForPackage(App.class)))
            .build();
    workbench.getMainToolbar().getLeftItems().add(new TitleWidget("Record Explorer"));
    workbench.getToolWindows().add(ToolWindow.builder("records", "Records", Icons.RECORDS, recordsTable)
            .accelerator(KeyCombination.keyCombination("Shortcut+1"))
            .build());
    workbench.setContent(detailsTree);
    workbench.getStatusBar().getPath().setAll("Records", "SO-10042");
    workbench.getMainMenu().setAll(ActionMenus.createMenus(List.of(
            ActionGroup.of("View", workbench.getToolWindows().getFirst().getToggleAction(), themes.createMenu()))));
    window.show();
}

@Override
public void stop() {
    window.save();
}
```

The `WorkbenchWindow` makes the workbench the scene of the stage in the theme chosen, so that it never shows
unthemed: the stage takes the `EXTENDED` style, its main toolbar standing in the title bar. `show()` shows it as the
user left it, once the tool windows are docked and the actions registered, and the state is saved once the window
hides, and from `Application.stop()`, since `Platform.exit()` hides no window. The workbench follows its lists as they
change: the tool windows dock as they are added and leave once removed, and the menus of the main menu can change
while the window shows. The `ThemeManager` applies the theme to the windows opened afterwards, dialogs included.

The main menu stands in the menu bar of macOS, and elsewhere in a menu opened by the first button of the main toolbar.
An application keeping it in the main toolbar on macOS as well creates its workbench with
`new Workbench(MainMenuPlacement.MAIN_TOOLBAR)`.

A tool window docks on the left, unless told otherwise: on the right, or under the content, such as a log or the
output of a task (`.anchor(ToolWindowAnchor.BOTTOM)`), its button at the bottom of the left stripe. The tool windows
showing on a side share it: stacked on the left and the right, side by side at the bottom, each taking its share
(`setWeight`), which dragging the gap between two of them changes. The user moves a tool window to another side by
dragging its button to another stripe, a line marking where it goes, or from the menu of its button (`setAnchor` from
the code). Its title, actions and content can change once docked (`setTitle`, `getActions()`, `setContent`), such
as a count of what it lists, its header, button and menu items following. The workbench gives the tool window docked
under an identifier (`getToolWindow("records")`), and a tool window removed from its list leaves the window with its
island, button and shortcuts.

A view slow to build, or seldom opened, is given as a supplier, called the first time its tool window shows: a tool
window the user keeps hidden costs nothing.

```java
ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, this::createLogView)
        .anchor(ToolWindowAnchor.BOTTOM)
        .build();
```

A tool window the user shows, through its button, menu item or shortcut, takes the focus, and gives it back to the
content once hidden. The escape key in a tool window gives the focus back to the content, the tool window staying
shown, and `Shift+Escape` hides it as well. Showing it from the code, such as when restoring the tool windows the user
left showing, leaves the focus where it stands.

The content can be headed by a `ContentHeader`, a tab naming what it shows beside the buttons of its actions, and the
status bar can tell how a task of the application stands with a `TaskStatus`, which follows a `Task` of JavaFX by
itself. Tasks running side by side show in `BackgroundTasks`: the latest one beside its progress, how many others
run, and a click listing them all in a popover, each beside a button cancelling it. A task leaves it once done:

```java
ContentHeader header = new ContentHeader("SO-10042", Icons.RECORD);
header.getActions().setAll(expandAll, collapseAll);

TaskStatus loading = new TaskStatus();
BackgroundTasks tasks = new BackgroundTasks();
workbench.getStatusBar().getWidgets().addAll(tasks, loading);
loading.follow(loadTask);
tasks.getWorkers().add(exportTask);
```

The items an application opens side by side show in `ContentTabs`, a tab pane whose tabs look as those of an editor:
a tab closes by its button, showing on the tab under the mouse and the one selected, or by the middle button, and
moves by dragging, the buttons of the actions applying to the content standing at the end of the row. The menu of a
tab closes it, the others, those on its right or all of them, and a long title ends with an ellipsis, the tooltip of
the tab giving it whole. An `EditorTab` shows an item the user edits: it pins, standing first with a pin for its close
button and staying open when the others close, and tells whether it holds changes not saved, a dot then standing for
its close button:

```java
EditorTab tab = new EditorTab("SO-10042", editor.getNode());
tab.modifiedProperty().bind(editor.modifiedProperty());
tab.setSaver(editor::save);
ContentTabs tabs = new ContentTabs(tab);
tabs.getActions().setAll(edit, copy, delete);
workbench.setContent(tabs);
```

An editor tab holding changes not saved asks before it closes whether to save them, its saver telling whether it did.
`tabs.close(tab)` closes a tab as its button does, such as from an action closing the item selected: a tab showing no
close button stays open, and the close request handler of another one can keep it open. `closeOthers`,
`closeToTheRight` and `closeAll` close several, those pinned left open.

The workbench shows notifications in balloons over the bottom right corner of the window: they go away by
themselves, or stay until closed for a warning or a danger, and offer links to their actions. Five show at most, the
next ones waiting for one of them to go:

```java
workbench.showNotification(Notification.builder(Tone.DANGER, "Could not load the records")
        .text(exception.getMessage())
        .actions(retry)
        .build());
```

A notification changes while it shows, its balloon following its tone, title, text and actions, such as one telling a
task running that turns into one telling it done. Another tone or timeout starts its timeout again:

```java
Notification export = Notification.builder(Tone.INFO, "Exporting the orders").timeout(Duration.INDEFINITE).build();
workbench.showNotification(export);
// Once exported, it goes away after the timeout of its tone
export.setTone(Tone.SUCCESS);
export.setTitle("Orders exported to orders.csv");
export.setTimeout(null);
```

The window opens as the user left it: its bounds, the theme chosen, the side, place, sizes and visibility of each
tool window, the shortcuts the user changed, and the tabs open, which it opens again through their identifier
(`Tab.getId()`). Before it closes, it asks once whether to save the changes of the editor tabs, and its quit action
(`window.getQuitAction()`) closes it the same way before leaving the application:

```java
window = WorkbenchWindow.builder(stage, workbench, themes)
        .state(StateStore.of(Preferences.userNodeForPackage(App.class)))
        .tabs(tabs, id -> openOrder(id))
        .build();
```

An application wiring its window itself uses the parts on their own: `workbench.createScene(stage)`,
`themes.apply(scene)`, and a `WorkbenchState` restoring the window before it shows, once the tool windows are docked
and the actions registered (`restore(stage, workbench, themes)`, then `restoreTabs(tabs, opener)`), saved from
`Application.stop()`.

The state is plain data (`WindowState`), which a `StateStore` keeps as text values: in the preferences of the user,
under a node of their own, in a file of properties (`StateStore.of(path)`), or anywhere an application implements.
The values carry the version of their format, so that a state written by a later release of the library is left
out rather than misread.

### Actions

```java
Action refresh = Action.builder("records.refresh", "Refresh")
        .description("Loads the records again")
        .icon(Icons.REFRESH)
        .accelerator(KeyCombination.keyCombination("Shortcut+R"))
        .disabled(loading)
        .handler(model::refresh)
        .build();

ButtonBase button = ActionButtons.create(refresh);    // a borderless toolbar button
MenuItem item = ActionMenus.createItem(refresh);      // a menu item, with its shortcut
```

A toggle action is given the state it shows with `selected(...)`, its handler changing that state: it is shown as a
check menu item or a toggle button. Its text and description can follow values as well (`text(...)`,
`description(...)`), which the menu items, buttons and links showing it follow.

An `ActionGroup` holds actions, separators and other groups, shown as a menu, a submenu, a context menu or the menu
of a dropdown button. They follow its text and elements as they change, such as the files opened lately:

```java
ActionGroup recent = ActionGroup.of("Open Recent");
workbench.getMainMenu().setAll(ActionMenus.createMenus(List.of(ActionGroup.of("File", open, recent))));
recent.getElements().setAll(history.stream().map(this::reopen).toList());
```

The shortcut of an action works wherever the focus stands in the window once the registry of the window knows the
action: those of its tool windows and of its main menu, and those the application registers, such as the actions of
its own toolbars, each of an identifier no other action of the window has:

```java
workbench.getActionRegistry().getActions().addAll(refresh, save);
```

The actions of a view the application closes are removed from the list, their shortcuts stopping with them. A part of
the window, such as an editor, has actions of its own, known while the focus stands in it: their shortcuts come first
there, so that the same shortcut performs the action of the editor holding the focus.

```java
ActionRegistry.getContextActions(editorNode).setAll(saveThisDocument, format);
```

The registry gives an action by its identifier (`getAction("records.refresh")`). A shortcut can change once the action
is built (`setAccelerator`), such as to keys the user chose, the menu items and tooltips following, and the state of
the window keeps the shortcuts changed.

A `ShortcutEditor` lets the user change them: it lists the actions the registry knows, records the next shortcut
pressed for the one chosen, removes or resets shortcuts, and marks those that two actions share. An application shows
it in its settings or in a dialog:

```java
Dialog<Void> keymap = new Dialog<>();
keymap.getDialogPane().setContent(new ShortcutEditor(workbench.getActionRegistry()));
keymap.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
keymap.show();
```

`Shortcut+Shift+A` opens the search of these actions over the window: the words typed list the actions whose text,
menu or description holds them, the best matches first, and the enter key performs the one selected. The action
opening it, `workbench.getSearchAction()`, can stand in a menu or a toolbar as well.

The search finds what the application holds as well, such as its records, through the providers it adds: each gives
the actions opening what the words typed stand for, which the search lists after the actions found.

```java
workbench.getSearchProviders().add(query -> orders.stream()
        .filter(order -> order.matches(query))
        .map(order -> Action.builder("order.open." + order.number(), order.number())
                .description(order.customer())
                .icon(Icons.RECORD)
                .handler(() -> open(order))
                .build())
        .toList());
```

### Icons

The icons of the library are the constants of `Icons`: arrows and chevrons, editing and running actions, status signs,
charts, and common things such as files, people, dates or a database. Others stand for banking, payments and deliveries,
such as cards, transfers or parcels, and for tools, media, travel and leisure, such as a palette, a camera or a plane.
An application adds its own with an enumeration implementing `Icon`, each constant giving an SVG path drawn on a grid of
16 by 16 pixels:

```java
public enum AppIcons implements Icon {
    BOLT("M9.5 1.5l-6 8h4l-1 5 6-8h-4z");

    private final String path;

    AppIcons(String path) {
        this.path = path;
    }

    @Override
    public String path() {
        return path;
    }
}
```

An icon is stroked in the color of `-icon-default`, which its style class, `icon-` followed by its name in lowercase
(`icon-bolt`), can change.

### Controls

A few controls complete those of JavaFX:

- `Badge`: a short text tinted after its tone, such as the status of a record.
- `Banner`: a bar telling something about its view, tinted after its tone, with links to its actions, closable.
- `Breadcrumbs`: the path to what a view shows, each item leading back to it, the middle ones folded into a menu
  short of room. The status bar shows its path with them.
- `EmptyState`: what an area shows while it has nothing to show, with links to the actions filling it.
- `SearchField`: a text field between a magnifier and a button clearing it, as the escape key does.
- `TimeField`: a text field after a clock, taking a time of day typed as `930`, `9:30` or `9h30`, the arrow keys
  moving its hour or minute.
- `ToggleSwitch`: a switch turning something on or off, its text before its track.
- `SegmentedButton`: toggle buttons joined in a row, one of them selected.
- `Popover`: a panel floating next to a node, below it or on the side the screen leaves room on.
- `Toast`: a short message over the bottom of a window, tinted after its tone, going away by itself.
- `ActionButtons.createDropdown(group)`: a toolbar button opening the menu of a group, showing its toggle action
  selected, such as the configuration an application runs.
- `ActionButtons.createSplit(action, group)`: a toolbar button performing an action, joined to an arrow opening the
  menu of a group, such as the other ways to run an application.

Like the workbench, its main toolbar and its status bar, they are controls of JavaFX: an application changes them
through their properties, and styles them through the colors, style classes and pseudo-classes of the
[styling reference](docs/css-reference.md). Their skins are internal, and may change from one release to the next.

```java
Banner stale = new Banner(Tone.WARNING, "The records are two hours old");
stale.getActions().add(refresh);

Popover details = new Popover(customerCard);
details.setTitle("Customer");
details.show(customerLink);

Toast.show(window, "Copied to the clipboard", Tone.SUCCESS);
```

The rows of a table are tinted after the tone of their item, the row under the mouse and the selection still showing
over the tint:

```java
orders.setRowFactory(ToneRows.forTable(order -> order.isLate() ? Tone.DANGER : null));
```

### FXML

The controls of the library can be declared in FXML, an icon by the name of one of the `Icons`, or with
`fx:constant` for one of the application. So can the actions, their groups and the tool windows, whose content and
actions are the elements `content` and `actions`. A menu or a button shows a group or an action through a static
property:

```xml
<fx:define>
    <Action fx:id="refresh" id="records.refresh" text="Refresh" icon="REFRESH" accelerator="Shortcut+R"
            onAction="#refresh"/>
    <Action fx:id="wrap" id="view.wrap" text="Word Wrap" toggle="true" onAction="#toggleWrap"/>
    <ActionGroup fx:id="view" text="View">
        <fx:reference source="refresh"/>
        <ActionSeparator fx:constant="INSTANCE"/>
        <fx:reference source="wrap"/>
    </ActionGroup>
</fx:define>
<Workbench fx:id="workbench">
    <toolWindows>
        <ToolWindow id="records" title="Records" icon="RECORDS" accelerator="Shortcut+1">
            <content>
                <TableView fx:id="records"/>
            </content>
            <actions>
                <fx:reference source="refresh"/>
            </actions>
        </ToolWindow>
    </toolWindows>
    <mainMenu>
        <Menu ActionMenus.group="$view"/>
    </mainMenu>
    <ContentTabs>
        <EditorTab text="SO-10042" pinned="true"/>
    </ContentTabs>
</Workbench>
<Button ActionButtons.action="$refresh"/>
<TitleWidget title="Record Explorer"/>
<IconView icon="SAVE" size="20"/>
<Badge text="Paid" tone="SUCCESS"/>
<Banner tone="WARNING" text="The records are two hours old"/>
<ToggleSwitch text="Word wrap" selected="true"/>
<SegmentedButton>
    <ToggleButton text="List"/>
    <ToggleButton text="Grid"/>
</SegmentedButton>
<EmptyState title="No record selected" text="Select a record to see its details here"/>
<Breadcrumbs>
    <String fx:value="Orders"/>
    <String fx:value="SO-10042"/>
</Breadcrumbs>
<Button fx:id="saveButton" text="Save"/>
```

The actions and the tool windows are made through their constructor, so FXML binds none of their properties: the
controller binds the state of an action, such as `wrap.selectedProperty().bind(editor.wrapTextProperty())`. A button
an FXML file declares without an action looks as the buttons of actions once decorated, its text moving to its
tooltip:

```java
ActionButtons.decorate(saveButton, Icons.SAVE);
```

### Validation

An input the user filled in wrong is marked by `Validation`: its outline takes the color of the problem, stronger
while it has the focus, and its tooltip tells the problem, until the mark is cleared:

```java
name.textProperty().subscribe(text -> {
    if (text.isBlank()) {
        Validation.setError(name, "The name is required");
    } else {
        Validation.clear(name);
    }
});
```

A warning (`setWarning`) marks a value that is doubtful rather than wrong. The marks are the pseudo-classes `:error`
and `:warning`, which the stylesheets of an application can use as well.

### Themes

The `ThemeManager` applies the light theme or the dark one, as the user chooses in the menu it creates, or as the
operating system shows. An application gives its own theme for either, derived from one of the library by a
stylesheet overriding some of its colors, and changes the accent color, such as to the one of the operating system:

```java
themes.setDarkTheme(Theme.DARK.derive("contrast", App.class.getResource("contrast.css").toExternalForm()));
themes.accentProperty().bind(Platform.getPreferences().accentColorProperty());
```

The themes are stylesheets of the scene, which JavaFX applies over the values set from code: a property they style,
such as the padding of a button or the text color of a table cell, is changed by a stylesheet of the application, a
style class or `setStyle`, rather than by its setter.

### Style classes

Lists, trees, tables and tree tables are framed as text fields are, unless they fill an island, which frames them
already: the content of the window, a tool window, or a tab of `ContentTabs`. A few style classes, which the nodes of
an application take, change how the themes style them:

| Style class                                  | Given to                  | Makes it                                  |
|----------------------------------------------|---------------------------|-------------------------------------------|
| `edge-to-edge`                               | a list, a tree or a table | unframed, deep in an island               |
| `align-right`                                | a column of a table       | aligned on the right, its header included |
| `text-muted`, `text-secondary`               | a label or a text         | less prominent                            |
| `text-error`, `text-warning`, `text-success` | a label or a text         | colored after how things stand            |
| `text-bold`, `text-small`, `text-large`      | a label or a text         | bold, smaller or larger                   |
| `monospace`                                  | a label or a text         | in the monospaced font of the system      |

### Colors

The stylesheets of an application can use the colors of the themes, which every theme defines under the same names,
such as `-accent`, `-island-bg`, `-text-secondary` or `-tone-danger-bg`, and `-chart-1` to `-chart-8` for the series
of charts. A row of a table is painted with `-row-tint`, which a stylesheet changes rather than its background, so that
the row under the mouse and the selection still show over it:

```css
.table-row-cell:invalid {
    -row-tint: -tone-danger-bg;
}
```

The [styling reference](docs/css-reference.md) lists every color, style class and pseudo-class the stylesheets can
rely on, which stay the same within a major version.

### Languages

The texts the library shows, such as the theme menu or the tooltips of its buttons, are in English, French or
German, after the language of the display (`Locale.Category.DISPLAY`), and in English for any other language.

An application adds the texts of another language, or changes some of those of a language the library speaks, before
building its windows. The keys are those of `Translations.keys()`, and a text it leaves out stays the library's:

```properties
# app/islands_it.properties
theme.menu=Tema
theme.light=Chiaro
theme.dark=Scuro
toolWindow.toggle=Mostra o nasconde la finestra degli strumenti {0}
```

```java
Translations.add(Locale.ITALIAN, ResourceBundle.getBundle("app.islands", Locale.ITALIAN));
```

The texts added for a language apply to each of its countries, unless one has texts of its own. A text holding
placeholders, such as `{0}`, is a pattern of `MessageFormat`, in which an apostrophe is written twice: `add` refuses
one that is not a valid pattern, and logs the keys the library does not have, such as misspelled ones.

## Contributing

A feature request or a bug report is welcome as an issue, and a change as a pull request from a fork.

The build needs **JDK 25 or later** and Maven 3.9 or later, and says so on an older one. Everything it checks runs
with:

```shell
mvn verify
```

A change is ready once that passes, which takes:

- **Tests covering it.** They assert with [AssertJ](https://assertj.github.io/doc/), and each is named by a
  sentence saying what the library does (its `@DisplayName`). The controls are tested on the headless platform of
  JavaFX, which needs no display. A test still running after a minute fails, and so does a test styling controls
  once JavaFX records a CSS error, such as a color no theme defines.
- **Imports in order**, which Checkstyle verifies (see [checkstyle.xml](checkstyle.xml)): the static ones,
  then those of `java`, `javax`, `jakarta` and `javafx`, then those of third parties, then those of
  `com.chavaillaz`, each group sorted alphabetically and separated from the next by a blank line, with no star
  import and none left unused.
- **No compiler warning.** Every check of the compiler is on (`-Xlint:all`), and a warning fails the build,
  on JDK 25 as on any later one, whose compiler adds checks of its own.
- **Dependency versions converging.** Two dependencies asking for different versions of a third one, the test
  ones included, fail the build, rather than Maven taking whichever it reaches first: the version is then managed
  in the POM, the newest one asked for unless something rules it out.

Every pull request, and every push to `master`, is built that way on Java 25 and on every later long-term
support version, with the coverage of the tests measured, and failing once they cover less than 80% of the lines
or of the branches of the library: `mvn clean -Pcoverage verify` writes the same report to `target/site/jacoco`,
the `clean` keeping the data of an earlier build out of it.

The screenshots of this page are renders of the showcase on the headless platform of JavaFX, which its test writes
once given their folder. A change to the look renders them again with:

```shell
mvn test -Dtest=ShowcaseTest -Dshowcase.screenshots=docs/screenshots
```

### Releasing

A release is made by the maintainer, from a clean working tree: `sh release.sh` asks for the version, sets it
in the POM and in the dependency this page shows, and pushes that commit as a tag of the same name. `master`
then takes the README naming the new version, and moves to the next minor version, such as `2.2.0-SNAPSHOT`
after `2.1.0`, unless it builds a later one already, each in a commit of its own to push with the next ones:
Maven sorts the snapshot of a version before its release.
Publishing a GitHub release for that tag then starts the [workflow](.github/workflows/maven-publish.yml)
building, signing and publishing the artifacts to Maven Central, and publishing the JAR to GitHub Packages. The
same workflow publishes the snapshot of `master` to GitHub Packages once the code quality checks pass on a push,
and can be run by hand on a branch to publish the snapshot of that branch.

## License

This project is under Apache 2.0 License.
