package iso2.grupoa01.parking.ui;

import iso2.grupoa01.parking.domain.InvalidDateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Unit U5: ConsoleInput.readDateTime (22 input lines). */
@DisplayName("ConsoleInput.readDateTime (U5)")
class ConsoleInputTest {

    private static ConsoleInput inputOf(String text) {
        return new ConsoleInput(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Nested
    @DisplayName("Valid lines (#1 - #5)")
    class Valid {

        @ParameterizedTest(name = "#{0}: \"{1}\" -> {2}")
        @CsvSource(delimiter = '|', ignoreLeadingAndTrailingWhitespace = false, value = {
                "1|15/12/2026 09:30|2026-12-15T09:30",       // EC valid
                "2|   15/12/2026 09:30   |2026-12-15T09:30", // EG spaces (trim)
                "3|01/01/0001 00:00|0001-01-01T00:00",       // BVA lower
                "4|31/12/9999 23:59|9999-12-31T23:59",       // BVA upper
                "5|29/02/2028 12:00|2028-02-29T12:00"        // EG leap year
        })
        void readsDate(int id, String line, String expected) {
            assertEquals(LocalDateTime.parse(expected), inputOf(line + "\n").readDateTime());
        }
    }

    @Nested
    @DisplayName("Invalid calendar dates -> InvalidDateException (#6 - #12)")
    class InvalidCalendarDate {

        @ParameterizedTest(name = "#{0}: \"{1}\" -> {2}")
        @CsvSource(delimiter = '|', value = {
                "6 |29/02/2026 12:00|Invalid date 29/02/2026: the day must be between 1 and 28",   // EG non-leap
                "7 |31/04/2026 10:00|Invalid date 31/04/2026: the day must be between 1 and 30",   // EG 30-day
                "8 |00/12/2026 10:00|Invalid date 00/12/2026: the day must be between 1 and 31",   // BVA day 0
                "9 |32/12/2026 10:00|Invalid date 32/12/2026: the day must be between 1 and 31",   // BVA day 32
                "10|15/00/2026 10:00|Invalid date 15/00/2026: the month must be between 1 and 12", // BVA month 0
                "11|15/13/2026 10:00|Invalid date 15/13/2026: the month must be between 1 and 12", // BVA month 13
                "12|15/12/0000 10:00|Invalid date 15/12/0000: the year must be between 1 and 9999" // BVA year 0
        })
        void throwsInvalidDate(int id, String line, String message) {
            InvalidDateException e = assertThrows(InvalidDateException.class,
                    () -> inputOf(line + "\n").readDateTime());
            assertEquals(message, e.getMessage());
        }
    }

    @Nested
    @DisplayName("Invalid time -> DateTimeParseException (#13 - #14)")
    class InvalidTime {

        @ParameterizedTest(name = "#{0}: \"{1}\"")
        @CsvSource(delimiter = '|', value = {
                "13|15/12/2026 24:00",  // BVA hour 24
                "14|15/12/2026 09:60"   // BVA minute 60
        })
        void throwsParseException(int id, String line) {
            assertThrows(DateTimeParseException.class, () -> inputOf(line + "\n").readDateTime());
        }
    }

    @Nested
    @DisplayName("Wrong format -> DateTimeParseException(\"Wrong date/time format\") (#15 - #21)")
    class WrongFormat {

        @ParameterizedTest(name = "#{0}: \"{1}\"")
        @CsvSource(delimiter = '|', value = {
                "15|2026-12-15 09:30",   // EC wrong format
                "16|15/12/26 09:30",     // EG 2-digit year
                "17|15/12/10000 09:30",  // EG 5-digit year
                "18|5/12/2026 9:30",     // EG no zero-padding
                "19|15/12/2026",         // EG missing time
                "20|''",                 // EG empty line
                "21|abc"                 // EC non-date
        })
        void throwsWrongFormat(int id, String line) {
            DateTimeParseException e = assertThrows(DateTimeParseException.class,
                    () -> inputOf(line + "\n").readDateTime());
            assertEquals("Wrong date/time format", e.getMessage());
            assertEquals(line, e.getParsedString());
        }
    }

    @Test
    @DisplayName("#22: no more input (EOF) -> NoSuchElementException")
    void eof() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").readDateTime());
    }

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (D6)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 8 - decision coverage (D6 = !matcher.matches())")
    class DecisionCoverage {

        @Test
        @DisplayName("DC-09: readDateTime(\"abc\") -> D6 = T -> DateTimeParseException")
        void dc09() {
            assertThrows(DateTimeParseException.class, () -> inputOf("abc\n").readDateTime());
        }

        @Test
        @DisplayName("DC-10: readDateTime(\"15/12/2026 09:30\") -> D6 = F -> 2026-12-15T09:30")
        void dc10() {
            assertEquals(LocalDateTime.of(2026, 12, 15, 9, 30),
                    inputOf("15/12/2026 09:30\n").readDateTime());
        }
    }
}
