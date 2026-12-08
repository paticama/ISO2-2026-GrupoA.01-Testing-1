package iso2.grupoa01.parking.ui;

import iso2.grupoa01.parking.domain.ParkingFeeCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit U6: ParkingConsole.run and the private askDateTime (tested through run).
 *
 * <p>Attempt levels: 0 = valid on first try; 1 = one format error ({@code abc})
 * then valid; 2 = one invalid calendar date ({@code 30/02/2026 09:00}) plus one
 * format error, then valid.
 *
 * <p>Outcome levels: 0 = normal stay 09:30 -> 11:30 ({@code Total cost: 4.50});
 * 1 = free stay 09:30 -> 09:50 ({@code Total cost: 0.00}); 2 = exit before entry
 * 11:30 -> 09:30 ({@code Error: Exit time cannot be earlier than entry time}).
 */
@DisplayName("ParkingConsole.run (U6)")
class ParkingConsoleTest {

    private static final String NL = System.lineSeparator();

    private static final String HEADER = "=== Parking cost calculator ===";
    private static final String ENTRY_PROMPT = "Entry time (dd/MM/yyyy HH:mm): ";
    private static final String EXIT_PROMPT = "Exit time (dd/MM/yyyy HH:mm): ";

    private static final String INVALID_DATE_INPUT = "30/02/2026 09:00";
    private static final String INVALID_FORMAT_INPUT = "abc";
    private static final String DATE_ERROR =
            "Error: Invalid date 30/02/2026: the day must be between 1 and 28";
    private static final String FORMAT_ERROR =
            "Error: invalid date/time, use the format dd/MM/yyyy HH:mm";
    private static final String EOF_ERROR = "Error: no more input, the program ends";

    /** Entry time, exit time and last printed line for each outcome level. */
    private static final String[][] OUTCOMES = {
            {"15/12/2026 09:30", "15/12/2026 11:30", "Total cost: 4.50"},
            {"15/12/2026 09:30", "15/12/2026 09:50", "Total cost: 0.00"},
            {"15/12/2026 11:30", "15/12/2026 09:30", "Error: Exit time cannot be earlier than entry time"}
    };

    /** Runs the console with the given input lines and returns everything printed. */
    private static String run(List<String> lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append('\n');
        }
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ParkingConsole console = new ParkingConsole(
                new ConsoleInput(new ByteArrayInputStream(text.toString().getBytes(StandardCharsets.UTF_8))),
                new ConsoleOutput(new PrintStream(buffer, true, StandardCharsets.UTF_8)),
                new ParkingFeeCalculator());
        console.run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Adds the input lines of one question with the given number of failed attempts. */
    private static void addInputs(List<String> inputs, int attempts, String validValue) {
        if (attempts == 2) {
            inputs.add(INVALID_DATE_INPUT);
        }
        if (attempts >= 1) {
            inputs.add(INVALID_FORMAT_INPUT);
        }
        inputs.add(validValue);
    }

    /** Adds the expected output of one question with the given number of failed attempts. */
    private static void addOutput(StringBuilder out, String prompt, int attempts) {
        if (attempts == 2) {
            out.append(prompt).append(DATE_ERROR).append(NL);
        }
        if (attempts >= 1) {
            out.append(prompt).append(FORMAT_ERROR).append(NL);
        }
        out.append(prompt);
    }

    /** Runs a full scenario and checks the whole console output. */
    private static void assertScenario(int entryAttempts, int exitAttempts, int outcome) {
        String[] o = OUTCOMES[outcome];
        List<String> inputs = new ArrayList<>();
        addInputs(inputs, entryAttempts, o[0]);
        addInputs(inputs, exitAttempts, o[1]);

        StringBuilder expected = new StringBuilder(HEADER).append(NL);
        addOutput(expected, ENTRY_PROMPT, entryAttempts);
        addOutput(expected, EXIT_PROMPT, exitAttempts);
        expected.append(o[2]).append(NL);

        assertEquals(expected.toString(), run(inputs));
    }

    // ------------------------------------------------------------------
    // Section 6 - each-use (3 stay tests + 2 EOF tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 6 - each-use (U6: 5 tests)")
    class EachUse {

        @ParameterizedTest(name = "{0}: entry attempts = {1}, exit attempts = {2}, outcome = {3}")
        @CsvSource({
                "TC-U6-01, 0, 0, 0",  // valid / valid / normal -> Total cost: 4.50
                "TC-U6-02, 1, 1, 1",  // format err / format err / free -> Total cost: 0.00
                "TC-U6-03, 2, 2, 2"   // date + format / date + format / exit < entry
        })
        void stay(String id, int entryAttempts, int exitAttempts, int outcome) {
            assertScenario(entryAttempts, exitAttempts, outcome);
        }

        @Test
        @DisplayName("TC-U6-04: EOF on entry -> blank line + Error: no more input, the program ends")
        void tcU6_04() {
            assertEquals(HEADER + NL + ENTRY_PROMPT + NL + EOF_ERROR + NL, run(List.of()));
        }

        @Test
        @DisplayName("TC-U6-05: valid entry, EOF on exit -> blank line + Error: no more input, the program ends")
        void tcU6_05() {
            assertEquals(HEADER + NL + ENTRY_PROMPT + EXIT_PROMPT + NL + EOF_ERROR + NL,
                    run(List.of("15/12/2026 09:30")));
        }
    }

    // ------------------------------------------------------------------
    // Section 7 - pairwise (9 Latin-square tests + 2 EOF tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 7 - pairwise (U6: 9 Latin-square + 2 EOF tests)")
    class Pairwise {

        @ParameterizedTest(name = "#{0}: entry attempts = {1}, exit attempts = {2}, outcome = {3}")
        @CsvSource({
                "1, 0, 0, 0",
                "2, 0, 1, 1",
                "3, 0, 2, 2",
                "4, 1, 0, 1",
                "5, 1, 1, 2",
                "6, 1, 2, 0",
                "7, 2, 0, 2",
                "8, 2, 1, 0",
                "9, 2, 2, 1"
        })
        void latinSquare(int id, int entryAttempts, int exitAttempts, int outcome) {
            assertScenario(entryAttempts, exitAttempts, outcome);
        }

        @Test
        @DisplayName("TC-U6-04: EOF on entry")
        void eofOnEntry() {
            assertEquals(HEADER + NL + ENTRY_PROMPT + NL + EOF_ERROR + NL, run(List.of()));
        }

        @Test
        @DisplayName("TC-U6-05: EOF on exit")
        void eofOnExit() {
            assertEquals(HEADER + NL + ENTRY_PROMPT + EXIT_PROMPT + NL + EOF_ERROR + NL,
                    run(List.of("15/12/2026 09:30")));
        }
    }

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (D7, D8)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 8 - decision coverage (D7, D8)")
    class DecisionCoverage {

        @Test
        @DisplayName("DC-11: run() with valid entry <= exit -> D7 normal, D8 normal -> Total cost")
        void dc11() {
            assertScenario(0, 0, 0);
        }

        @Test
        @DisplayName("DC-12: run() with entry > exit -> D7 InvalidStayException")
        void dc12() {
            assertScenario(0, 0, 2);
        }

        @Test
        @DisplayName("DC-13: run() with empty stream -> D7 NoSuchElementException")
        void dc13() {
            assertEquals(HEADER + NL + ENTRY_PROMPT + NL + EOF_ERROR + NL, run(List.of()));
        }

        @Test
        @DisplayName("DC-14: run() with 30/02/2026 09:00 then valid -> D8 InvalidDateException retry")
        void dc14() {
            String out = run(List.of(INVALID_DATE_INPUT, "15/12/2026 09:30", "15/12/2026 11:30"));
            assertEquals(HEADER + NL
                    + ENTRY_PROMPT + DATE_ERROR + NL
                    + ENTRY_PROMPT + EXIT_PROMPT + "Total cost: 4.50" + NL, out);
        }

        @Test
        @DisplayName("DC-15: run() with abc then valid -> D8 DateTimeParseException retry")
        void dc15() {
            String out = run(List.of(INVALID_FORMAT_INPUT, "15/12/2026 09:30", "15/12/2026 11:30"));
            assertEquals(HEADER + NL
                    + ENTRY_PROMPT + FORMAT_ERROR + NL
                    + ENTRY_PROMPT + EXIT_PROMPT + "Total cost: 4.50" + NL, out);
        }
    }
}
