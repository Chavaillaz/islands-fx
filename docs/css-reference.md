# Styling reference

What the stylesheets of an application can rely on: the colors every theme defines, the style classes and
pseudo-classes the workbench and the controls carry, and the style classes an application gives its own nodes. These
names stay the same within a major version, a stylesheet of the application or a theme derived from one of the library
styling them. What the skins hold beyond them may change from one release to the next.

A stylesheet of the application comes after the stylesheets of the theme, and overrides them:

```css
.root {
    -accent: #3F9F6A;
}

.tool-window-header {
    -fx-padding: 6px 8px 6px 12px;
}
```

## Colors

Every theme defines these colors, under these names. A theme derived from another one overrides those it wants, and a
stylesheet of the application uses them as any looked-up color.

| Color                                              | Stands for                                              |
|----------------------------------------------------|---------------------------------------------------------|
| `-main-window-bg`                                  | the window behind the islands                           |
| `-island-bg`, `-island-border`                     | an island, and the lines inside it                      |
| `-control-border`                                  | the outline of the inputs and buttons                   |
| `-popup-bg`, `-popup-border`                       | menus, popovers and popups                              |
| `-tooltip-bg`, `-tooltip-border`                   | tooltips                                                |
| `-notification-bg`, `-notification-border`         | the balloons of the notifications                       |
| `-text-default`                                    | text                                                    |
| `-text-muted`, `-text-secondary`                   | text less prominent, the second the least               |
| `-text-disabled`                                   | text disabled                                           |
| `-text-link`                                       | links                                                   |
| `-text-error`, `-text-warning`, `-text-success`    | text telling an error, a warning, or a success          |
| `-text-over-accent`                                | text and marks standing on the accent                   |
| `-accent`                                          | the accent, which the application can change            |
| `-selection-active`, `-selection-inactive`         | the selection of a list or a table, focused or not      |
| `-selection-hovered`                               | the row under the mouse                                 |
| `-toolbar-hovered`, `-toolbar-pressed`             | a flat button under the mouse, or pressed               |
| `-toolbar-border`                                  | the separators of the main toolbar                      |
| `-tab-selected-bg`, `-tab-selected-border`         | the tab selected, and the segment selected              |
| `-scrollbar-thumb`, `-scrollbar-thumb-hovered`     | the thumb of a scroll bar                               |
| `-icon-default`, `-icon-muted`                     | the strokes of icons                                    |
| `-icon-blue`, `-icon-orange`, `-icon-purple`       | the strokes of the icons of a kind, such as records     |
| `-control-error-border`                            | the outline of an input failing validation by an error  |
| `-control-error-border-inactive`                   | the same, while not focused                             |
| `-control-warning-border`                          | the outline of an input failing validation by a warning |
| `-control-warning-border-inactive`                 | the same, while not focused                             |
| `-feedback-error-bg`, `-feedback-error-border`     | the tooltip telling an error of validation              |
| `-feedback-warning-bg`, `-feedback-warning-border` | the tooltip telling a warning of validation             |
| `-tone-neutral-bg`, `-tone-neutral-text`           | what tells how things stand, of the neutral tone        |
| `-tone-info-bg`, `-tone-info-text`                 | the same, of the info tone                              |
| `-tone-success-bg`, `-tone-success-text`           | the same, of the success tone                           |
| `-tone-warning-bg`, `-tone-warning-text`           | the same, of the warning tone                           |
| `-tone-danger-bg`, `-tone-danger-text`             | the same, of the danger tone                            |
| `-chart-1`, `-chart-2`, `-chart-3`, `-chart-4`     | the series of a chart, in turn                          |
| `-chart-5`, `-chart-6`, `-chart-7`, `-chart-8`     | the same, from the fifth on; the ninth starts over      |

A row of a table tinted after its tone (`ToneRows`) is painted with `-row-tint`, which a stylesheet changes rather than
the background of the row, so that the row under the mouse and the selection still show over it:

```css
.table-row-cell:invalid {
    -row-tint: -tone-danger-bg;
}
```

The charts of JavaFX color their series with `-chart-1` to `-chart-8`, which the base stylesheet gives to the colors
of Modena they look up, `CHART_COLOR_1` to `CHART_COLOR_8`. The area of a series shows its color at an opacity of 20%.

## Tones

A node telling how things stand carries the pseudo-class of its `Tone`: `:neutral`, `:info`, `:success`, `:warning` or
`:danger`. Badges, banners, notifications, toasts and the rows tinted by `ToneRows` carry them.

## Style classes for the nodes of the application

| Style class                                     | Given to                  | Makes it                                  |
|-------------------------------------------------|---------------------------|-------------------------------------------|
| `.edge-to-edge`                                 | a list, a tree or a table | unframed, deep in an island               |
| `.edge-to-edge`                                 | a banner                  | square, along the edge of an island       |
| `.align-right`                                  | a column of a table       | aligned on the right, its header included |
| `.text-muted`, `.text-secondary`                | a label or a text         | less prominent                            |
| `.text-error`, `.text-warning`, `.text-success` | a label or a text         | colored after how things stand            |
| `.text-bold`, `.text-small`, `.text-large`      | a label or a text         | bold, smaller or larger                   |
| `.monospace`                                    | a label or a text         | in the monospaced font of the system      |

## The workbench

| Part                                | Style classes and pseudo-classes                                                    |
|-------------------------------------|-------------------------------------------------------------------------------------|
| the workbench                       | `.workbench`                                                                        |
| the main toolbar                    | `.main-toolbar`                                                                     |
| the groups of its items             | `.toolbar-items`, and `.toolbar-left`, `.toolbar-center` or `.toolbar-right`        |
| the title widget                    | `.title-widget`, its initials `.title-badge`, its title `.title-name`               |
| a stripe of tool window buttons     | `.stripe`, and `.stripe-left` or `.stripe-right`, its groups `.stripe-group`        |
| a button of a stripe                | `.stripe-button`, `:selected` while its tool window shows, `:dragged` while dragged |
| where a button dragged goes         | `.stripe-drop-marker`                                                               |
| the pane of the islands             | `.islands`, `:left-stripe` and `:right-stripe` while that stripe shows              |
| a gap dragged to resize             | `.island-divider`                                                                   |
| an island                           | `.island`, the one of the content `.content-island`                                 |
| a tool window                       | `.tool-window`, its header `.tool-window-header`, its title `.tool-window-title`    |
| the header of the content           | `.content-header`, its tab `.content-header-tab`                                    |
| the tabs of the content             | `.content-tabs`, the bar of their actions `.content-tabs-actions`                   |
| an editor tab                       | `.tab`, `.pinned` while pinned, `.modified` while holding changes not saved         |
| the status bar                      | `.status-bar`, its widgets `.status-widgets`                                        |
| the path of the status bar          | the breadcrumbs, `.status-bar .breadcrumbs`                                         |
| the status of a task                | `.task-status`, `:running` or `:failed`                                             |
| the background tasks                | `.background-tasks`, its button `.background-tasks-summary`                         |
| how many other tasks run            | `.background-tasks-others`                                                          |
| the list of the tasks               | `.background-tasks-popover`, a task `.background-task`                              |
| the parts of a task listed          | `.background-task-title`, `.background-task-message`, `.background-task-cancel`     |
| the notifications                   | `.notification-layer`, a notification `.notification` and its tone                 |
| the header of a notification        | `.notification-icon`, `.notification-title`                                         |
| the rest of a notification          | `.notification-text`, `.notification-actions`, `.notification-action`               |
| the search of the actions           | `.action-search-layer`, `.action-search`                                            |
| its field and its list              | `.action-search-field`, `.action-search-list`                                       |
| an action found                     | `.action-search-cell`, `.action-search-secondary`, `.action-search-shortcut`        |
| the shortcut editor                 | `.shortcut-editor`, its field `.shortcut-editor-filter`                             |
| its button and its list             | `.shortcut-editor-reset`, `.shortcut-editor-list`                                   |
| an action listed                    | `.shortcut-editor-cell`, `:recording` while recording its shortcut                  |
| the parts of an action listed       | its menus `.shortcut-editor-path`, its shortcut `.shortcut-editor-shortcut`         |
| the shortcut of an action listed    | `:modified` once the user changed it, `:conflict` while another action has it       |

## The controls

| Control                             | Style classes and pseudo-classes                                                    |
|-------------------------------------|-------------------------------------------------------------------------------------|
| a badge                             | `.badge` and its tone                                                               |
| breadcrumbs                         | `.breadcrumbs`, an item `.breadcrumb`, the last one `:current`                      |
| the other parts of breadcrumbs      | `.breadcrumb-separator`, the button of the hidden items `.breadcrumb-overflow`      |
| a banner                            | `.banner` and its tone                                                              |
| the parts of a banner               | `.banner-icon`, `.banner-text`, `.banner-action`, `.banner-close`                   |
| an empty state                      | `.empty-state`, `.empty-state-title`, `.empty-state-text`                           |
| the actions of an empty state       | `.empty-state-actions`, `.empty-state-action`, `.empty-state-shortcut`              |
| a search field                      | `.search-field`, `.search-field-icon`, `.search-field-clear`                        |
| a time field                        | `.time-field`, its clock `.time-field-icon`                                         |
| a switch                            | `.toggle-switch`, `:selected` while on, `.toggle-switch-track`, `.toggle-switch-thumb` |
| segmented buttons                   | `.segmented-button`, around the toggle buttons it joins                             |
| a popover                           | `.popover`, `.popover-title`                                                        |
| a toast                             | `.toast` and its tone, its icon `.toast-icon`, its text `.toast-text`               |
| a button of an action               | `.action-button`, a dropdown `.dropdown-button`                                     |
| a button joined to a menu           | `.split-button`, around the button of the action and its arrow `.split-arrow`       |
| an icon                             | `.icon` and the one of its name, such as `.icon-save`, its outline `.icon-shape`    |
| an input failing validation         | `:error` or `:warning`                                                              |
| the tooltip telling the problem     | `.validation-tooltip`, and `.error` or `.warning`                                   |
| the icon of an alert                | `.dialog-icon`                                                                      |
