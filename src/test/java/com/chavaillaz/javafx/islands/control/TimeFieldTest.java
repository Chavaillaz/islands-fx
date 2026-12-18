package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.converter.LocalTimeStringConverter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("TimeField")
class TimeFieldTest {

    private static final LocalTime HELD = LocalTime.of(9, 30);

    private final TimeField field = new TimeField(HELD);
    private final VBox root = new VBox(field);

    TimeFieldTest() {
        new Scene(root, 300, 100);
        root.applyCss();
        root.layout();
    }

    @Test
    @DisplayName("Shows a clock before the time it holds")
    void showsClockBeforeTime() {
        assertThat(field.getStyleClass()).contains("text-field", "time-field");
        assertThat(field.getText()).isEqualTo("09:30");
        Node text = field.getChildrenUnmodifiable().filtered(Pane.class::isInstance).getFirst();
        assertThat(field.getChildrenUnmodifiable()).filteredOn(IconView.class::isInstance).singleElement()
                .satisfies(icon -> {
                    assertThat(((IconView) icon).getIcon()).isEqualTo(Icons.CLOCK);
                    assertThat(icon.getStyleClass()).contains("time-field-icon");
                    assertThat(icon.getBoundsInParent().getMaxX()).isLessThan(text.getLayoutX());
                });
        assertThat(new TimeField().getText()).isEmpty();
    }

    @Test
    @DisplayName("Keeps its size from one layout to the next, however wide it is laid out")
    void keepsItsSize() {
        double minWidth = field.minWidth(-1);
        double prefWidth = field.prefWidth(-1);
        for (int pass = 0; pass < 3; pass++) {
            field.resize(600, 30);
            field.layout();
        }

        assertThat(field.minWidth(-1)).isEqualTo(minWidth).isGreaterThan(IconView.GRID).isLessThan(prefWidth);
        assertThat(field.prefWidth(-1)).isEqualTo(prefWidth);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"930, 09:30", "0930, 09:30", "9:30, 09:30", "9.30, 09:30", "9h30, 09:30", "9H30, 09:30",
            "9 30, 09:30", "9h, 09:00", "21, 21:00", "21:5, 21:05", "123, 01:23", "0, 00:00", "' 7:45 ', 07:45"})
    @DisplayName("Reads the times typed in many ways on the enter key")
    void readsTimesTyped(String typed, String written) {
        field.setText(typed);
        field.fireEvent(key(KeyCode.ENTER));

        assertThat(field.getValue()).isEqualTo(LocalTime.parse(written));
        assertThat(field.getText()).isEqualTo(written);
        assertThat(field.getCaretPosition()).isEqualTo(written.length());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"25:00", "12:60", "2400", "12345", "9:30:15", "9::30", "noon"})
    @DisplayName("Gives way to the time it held when the text is not a time")
    void givesWayToTimeHeld(String typed) {
        field.setText(typed);
        field.fireEvent(key(KeyCode.ENTER));

        assertThat(field.getValue()).isEqualTo(HELD);
        assertThat(field.getText()).isEqualTo("09:30");
    }

    @Test
    @DisplayName("Keeps the seconds of its time until another time is typed")
    void keepsSecondsUntilTyped() {
        field.setValue(LocalTime.of(9, 30, 45));
        int[] changes = new int[1];
        field.valueProperty().addListener((observable, previous, time) -> changes[0]++);

        field.fireEvent(key(KeyCode.ENTER));
        assertThat(field.getValue()).isEqualTo(LocalTime.of(9, 30, 45));
        assertThat(changes[0]).isZero();

        field.positionCaret(1);
        field.fireEvent(key(KeyCode.UP));
        assertThat(field.getValue()).isEqualTo(LocalTime.of(10, 30, 45));

        field.setText("1115");
        field.fireEvent(key(KeyCode.ENTER));
        assertThat(field.getValue()).isEqualTo(LocalTime.of(11, 15));
    }

    @Test
    @DisplayName("Empties its time along with its text, and writes the time it is given")
    void emptiesAndWritesTime() {
        field.setText(" ");
        field.fireEvent(new ActionEvent());
        assertThat(field.getValue()).isNull();
        assertThat(field.getText()).isEmpty();

        field.setValue(LocalTime.of(16, 0));
        assertThat(field.getText()).isEqualTo("16:00");
    }

    @Test
    @DisplayName("Reads the time typed once it loses the focus")
    void readsOnFocusLoss() {
        TextField other = new TextField();
        root.getChildren().add(other);
        Stage stage = new Stage();
        stage.setScene(root.getScene());
        stage.show();
        try {
            field.requestFocus();
            field.setText("1745");
            other.requestFocus();

            assertThat(field.getValue()).isEqualTo(LocalTime.of(17, 45));
            assertThat(field.getText()).isEqualTo("17:45");
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Moves the hour or the minute the caret stands in with the arrow keys")
    void movesHourOrMinute() {
        field.positionCaret(1);
        field.fireEvent(key(KeyCode.UP));
        assertThat(field.getValue()).isEqualTo(LocalTime.of(10, 30));
        assertThat(field.getCaretPosition()).isEqualTo(1);

        field.positionCaret(4);
        field.fireEvent(key(KeyCode.DOWN));
        field.fireEvent(key(KeyCode.KP_DOWN));
        assertThat(field.getText()).isEqualTo("10:28");
        assertThat(field.getCaretPosition()).isEqualTo(4);

        field.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.UP, true, false, false, false));
        assertThat(field.getText()).isEqualTo("10:28");
    }

    @Test
    @DisplayName("Goes round midnight")
    void goesRoundMidnight() {
        field.setValue(LocalTime.of(23, 59));
        field.positionCaret(4);
        field.fireEvent(key(KeyCode.UP));
        assertThat(field.getText()).isEqualTo("00:00");

        field.positionCaret(0);
        field.fireEvent(key(KeyCode.DOWN));
        assertThat(field.getText()).isEqualTo("23:00");
    }

    @Test
    @DisplayName("Reads the time typed before moving it, or starts from the current time without one")
    void readsBeforeMoving() {
        field.setText("1415");
        field.positionCaret(4);
        field.fireEvent(key(KeyCode.UP));
        assertThat(field.getText()).isEqualTo("14:16");

        field.clear();
        LocalTime before = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        field.fireEvent(key(KeyCode.UP));
        LocalTime after = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        assertThat(field.getValue()).isIn(before, after);
    }

    @Test
    @DisplayName("Leaves its time alone while not editable")
    void leavesTimeAloneNotEditable() {
        field.setEditable(false);
        field.setText("10:00");

        field.fireEvent(key(KeyCode.UP));
        field.fireEvent(key(KeyCode.ESCAPE));

        assertThat(field.getValue()).isEqualTo(HELD);
        assertThat(field.getText()).isEqualTo("10:00");
    }

    @Test
    @DisplayName("Leaves a bound time alone, and changes one bound both ways")
    void leavesBoundTimeAlone() {
        ObjectProperty<LocalTime> model = new SimpleObjectProperty<>(LocalTime.of(8, 0));
        field.valueProperty().bind(model);
        field.positionCaret(1);
        field.fireEvent(key(KeyCode.UP));
        field.setText("1115");
        field.fireEvent(key(KeyCode.ENTER));
        assertThat(field.getValue()).isEqualTo(LocalTime.of(8, 0));
        assertThat(field.getText()).isEqualTo("08:00");

        field.valueProperty().unbind();
        field.valueProperty().bindBidirectional(model);
        field.setText("1115");
        field.fireEvent(key(KeyCode.ENTER));
        field.fireEvent(key(KeyCode.UP));
        assertThat(model.get()).isEqualTo(LocalTime.of(11, 16));
    }

    @Test
    @DisplayName("Restores its time on the escape key, which goes on once nothing was typed")
    void restoresOnEscape() {
        int[] reached = new int[1];
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> reached[0]++);
        field.setText("10");

        field.fireEvent(key(KeyCode.ESCAPE));
        assertThat(field.getText()).isEqualTo("09:30");
        assertThat(reached[0]).isZero();

        field.fireEvent(key(KeyCode.ESCAPE));
        assertThat(reached[0]).isOne();
        field.setValue(null);
        field.setText(null);
        field.fireEvent(key(KeyCode.ESCAPE));
        assertThat(reached[0]).isEqualTo(2);
    }

    @Test
    @DisplayName("Writes and reads its time through the converter given")
    void usesConverterGiven() {
        field.setConverter(new LocalTimeStringConverter(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH), null));
        assertThat(field.getText()).isEqualTo("9:30 AM");

        field.setText("7:15 PM");
        field.fireEvent(new ActionEvent());
        assertThat(field.getValue()).isEqualTo(LocalTime.of(19, 15));
        field.positionCaret(field.getLength());
        field.fireEvent(key(KeyCode.UP));
        assertThat(field.getText()).isEqualTo("7:16 PM");

        field.converterProperty().set(null);
        assertThat(field.getText()).isEqualTo("19:16");
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        field.setSkin(new TimeFieldSkin(field));

        assertThat(field.getChildrenUnmodifiable()).filteredOn(IconView.class::isInstance).hasSize(1);
    }

    private static KeyEvent key(KeyCode code) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false);
    }
}
