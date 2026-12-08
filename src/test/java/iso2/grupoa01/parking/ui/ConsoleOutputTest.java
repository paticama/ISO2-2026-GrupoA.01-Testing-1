package iso2.grupoa01.parking.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Unit U7: ConsoleOutput (13 tests). */
@DisplayName("ConsoleOutput (U7)")
class ConsoleOutputTest {

    private static final String NL = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private ConsoleOutput output;

    @BeforeEach
    void setUp() {
        buffer = new ByteArrayOutputStream();
        output = new ConsoleOutput(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String printed() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    // showMessage: 4 tests

    @Test
    @DisplayName("showMessage(\"Hello\") (EC)")
    void showMessageText() {
        output.showMessage("Hello");
        assertEquals("Hello" + NL, printed());
    }

    @Test
    @DisplayName("showMessage(\"\") (BVA)")
    void showMessageEmpty() {
        output.showMessage("");
        assertEquals(NL, printed());
    }

    @Test
    @DisplayName("showMessage(null) -> prints null (EG)")
    void showMessageNull() {
        output.showMessage(null);
        assertEquals("null" + NL, printed());
    }

    @Test
    @DisplayName("showMessage twice -> two lines (EC)")
    void showMessageTwice() {
        output.showMessage("first");
        output.showMessage("second");
        assertEquals("first" + NL + "second" + NL, printed());
    }

    // showPrompt: 3 tests

    @Test
    @DisplayName("showPrompt(\"Entry time: \") -> no newline (EC)")
    void showPromptText() {
        output.showPrompt("Entry time: ");
        assertEquals("Entry time: ", printed());
    }

    @Test
    @DisplayName("showPrompt(\"\") (BVA)")
    void showPromptEmpty() {
        output.showPrompt("");
        assertEquals("", printed());
    }

    @Test
    @DisplayName("showPrompt(null) -> prints null (EG)")
    void showPromptNull() {
        output.showPrompt(null);
        assertEquals("null", printed());
    }

    // showCost: 4 tests

    @ParameterizedTest(name = "showCost({0}) -> Total cost: {0}")
    @CsvSource({"0.00", "0.05", "4.50", "160.00"})
    void showCost(String cost) {
        output.showCost(new BigDecimal(cost));
        assertEquals("Total cost: " + cost + NL, printed());
    }

    // showError: 2 tests

    @Test
    @DisplayName("showError(\"boom\") -> Error: boom (EC)")
    void showErrorText() {
        output.showError("boom");
        assertEquals("Error: boom" + NL, printed());
    }

    @Test
    @DisplayName("showError(\"\") -> Error:  (BVA)")
    void showErrorEmpty() {
        output.showError("");
        assertEquals("Error: " + NL, printed());
    }
}
