package com.chavaillaz.javafx.islands.control;

import static java.util.Objects.requireNonNullElse;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.scene.control.Skin;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;

import org.jspecify.annotations.Nullable;

/**
 * A text field after a clock, taking a time of day such as the hour of a meeting.
 * <p>
 * The time is read on the enter key or once the field loses the focus, typed in many ways such as {@code 930},
 * {@code 9:30} or {@code 9h30}, and written back through the {@link #converterProperty() converter}. Text that is not
 * a time gives way to the time held. Text left as written is not read again, so the time keeps the seconds the text
 * does not show. The up and down arrow keys move the hour or the minute the caret stands in. The escape key restores
 * the time held, and goes on to the window once nothing was typed, such as closing a dialog.
 * <p>
 * It carries the style classes {@code text-field} and {@code time-field}, and its clock {@code time-field-icon}.
 */
public final class TimeField extends TextField {

    private static final StringConverter<LocalTime> DEFAULT_CONVERTER = new TimeConverter();

    private final ObjectProperty<@Nullable LocalTime> value = new SimpleObjectProperty<>(this, "value");
    private final ObjectProperty<StringConverter<LocalTime>> converter =
            new SimpleObjectProperty<>(this, "converter", DEFAULT_CONVERTER);

    /**
     * Creates a field holding no time.
     */
    public TimeField() {
        this(null);
    }

    /**
     * Creates a field holding the time given.
     *
     * @param value the time, {@code null} for none
     */
    public TimeField(@Nullable LocalTime value) {
        getStyleClass().add("time-field");
        this.value.set(value);
        this.value.subscribe(time -> write());
        converter.subscribe(given -> write());
        focusedProperty().subscribe((was, focused) -> {
            if (!focused) {
                commit();
            }
        });
        addEventFilter(ActionEvent.ACTION, event -> commit());
        addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
    }

    /**
     * Gives the time the field holds. Bound one way, the time is only shown: the arrow keys leave it alone, and the
     * text typed gives way to it. Bound both ways, it takes the time typed.
     *
     * @return the property of the time, holding {@code null} for none
     */
    public ObjectProperty<@Nullable LocalTime> valueProperty() {
        return value;
    }

    /**
     * Gives the time the field holds.
     *
     * @return the time, {@code null} for none
     */
    public @Nullable LocalTime getValue() {
        return value.get();
    }

    /**
     * Changes the time the field holds.
     *
     * @param value the time, {@code null} for none
     */
    public void setValue(@Nullable LocalTime value) {
        this.value.set(value);
    }

    /**
     * Gives how the time is written and read.
     *
     * @return the property of the converter, writing a time as {@code 09:30} and reading it typed in many ways unless
     *         told otherwise, or while {@code null}
     */
    public ObjectProperty<StringConverter<LocalTime>> converterProperty() {
        return converter;
    }

    /**
     * Gives how the time is written and read.
     *
     * @return the converter
     */
    public StringConverter<LocalTime> getConverter() {
        return requireNonNullElse(converter.get(), DEFAULT_CONVERTER);
    }

    /**
     * Changes how the time is written and read.
     *
     * @param converter the converter
     */
    public void setConverter(StringConverter<LocalTime> converter) {
        this.converter.set(converter);
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new TimeFieldSkin(this);
    }

    private void onKeyPressed(KeyEvent event) {
        if (!isEditable()) {
            return;
        }
        int amount = switch (event.getCode()) {
            case UP, KP_UP -> 1;
            case DOWN, KP_DOWN -> -1;
            default -> 0;
        };
        boolean modified = event.isShiftDown() || event.isControlDown() || event.isAltDown() || event.isMetaDown();
        if (amount != 0 && !modified && !value.isBound()) {
            step(amount);
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE && !written().equals(requireNonNullElse(getText(), ""))) {
            write();
            event.consume();
        }
    }

    /**
     * Moves the hour, the minute or the second the caret stands in, told by the separators before it, starting from
     * the current time when none is held.
     */
    private void step(int amount) {
        int caret = getCaretPosition();
        commit();
        LocalTime time = getValue();
        if (time == null) {
            setValue(LocalTime.now().truncatedTo(ChronoUnit.MINUTES));
        } else {
            long separators = getText().substring(0, Math.min(caret, getLength())).chars()
                    .filter(TimeField::isSeparator)
                    .count();
            setValue(switch ((int) separators) {
                case 0 -> time.plusHours(amount);
                case 1 -> time.plusMinutes(amount);
                default -> time.plusSeconds(amount);
            });
        }
        positionCaret(Math.min(caret, getLength()));
    }

    /**
     * Reads the time typed and writes it back, keeping the one held while bound, or when the text is left as written
     * or is not a time.
     */
    private void commit() {
        String text = requireNonNullElse(getText(), "");
        if (!value.isBound() && !text.equals(written())) {
            try {
                setValue(getConverter().fromString(text));
            } catch (RuntimeException unreadable) {
                // The time held stays, its text written back below
            }
        }
        write();
    }

    private void write() {
        String text = written();
        if (!text.equals(getText())) {
            setText(text);
            end();
        }
    }

    private String written() {
        LocalTime time = getValue();
        return time == null ? "" : getConverter().toString(time);
    }

    private static boolean isSeparator(int character) {
        return !Character.isLetterOrDigit(character) && !Character.isWhitespace(character);
    }

    /**
     * Writes a time as {@code 09:30}, and reads it from {@code 9:30}, {@code 9.30}, {@code 9h30}, {@code 930},
     * {@code 0930}, or {@code 9} for the hour alone. Blank text stands for no time.
     */
    private static final class TimeConverter extends StringConverter<LocalTime> {

        private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");
        private static final Pattern TIME =
                Pattern.compile("(\\d{1,2})(?:[:.h ](\\d{1,2})?|(\\d{2}))?", Pattern.CASE_INSENSITIVE);

        @Override
        public String toString(@Nullable LocalTime time) {
            return time == null ? "" : FORMAT.format(time);
        }

        @Override
        public @Nullable LocalTime fromString(@Nullable String text) {
            String typed = requireNonNullElse(text, "").strip();
            if (typed.isEmpty()) {
                return null;
            }
            Matcher matcher = TIME.matcher(typed);
            if (!matcher.matches()) {
                throw new DateTimeParseException("Not a time of day", typed, 0);
            }
            String minutes = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
            return LocalTime.of(Integer.parseInt(matcher.group(1)), minutes == null ? 0 : Integer.parseInt(minutes));
        }
    }
}
