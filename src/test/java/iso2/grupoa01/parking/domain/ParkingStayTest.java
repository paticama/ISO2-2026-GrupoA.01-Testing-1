package iso2.grupoa01.parking.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Units U1 (ParkingStay constructor, getters, isMissing, isExitBeforeEntry)
 * and U2 (ParkingStay.getDurationInMinutes).
 */
@DisplayName("ParkingStay (U1 & U2)")
class ParkingStayTest {

    /** Reference entry E1 = 15/12/2026 09:30. */
    static final LocalDateTime E1 = LocalDateTime.of(2026, 12, 15, 9, 30);

    static final String REQUIRED = "Entry and exit times are required";
    static final String EARLIER = "Exit time cannot be earlier than entry time";

    // ------------------------------------------------------------------
    // Section 4 - test values with expected results (U1 helpers)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 4 - U1 helper values")
    class HelperValues {

        @Test
        @DisplayName("isMissing(null) -> true")
        void isMissingNull() {
            assertTrue(ParkingStay.isMissing(null));
        }

        @Test
        @DisplayName("isMissing(15/12/2026 09:30) -> false")
        void isMissingNonNull() {
            assertFalse(ParkingStay.isMissing(E1));
        }

        @ParameterizedTest(name = "isExitBeforeEntry(E1, E1 {0} s) -> {1}")
        @CsvSource({
                "-86400, true",   // entry - 1 day (EC earlier)
                "-1,     true",   // entry - 1 s (BVA below)
                "0,      false",  // equal timestamps (BVA limit, EG)
                "1,      false",  // entry + 1 s (BVA above)
                "86400,  false"   // entry + 1 day (EC later)
        })
        void isExitBeforeEntry(long offsetSeconds, boolean expected) {
            assertEquals(expected, ParkingStay.isExitBeforeEntry(E1, E1.plusSeconds(offsetSeconds)));
        }
    }

    // ------------------------------------------------------------------
    // Section 6 - each-use (U1: 6 tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 6 - each-use (U1)")
    class EachUse {

        @Test
        @DisplayName("TC-U1-01: (null, E1 + 1 day) -> InvalidStayException (required)")
        void tcU1_01() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(null, E1.plusDays(1)));
            assertEquals(REQUIRED, e.getMessage());
        }

        @Test
        @DisplayName("TC-U1-02: (E1, null) -> InvalidStayException (required)")
        void tcU1_02() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(E1, null));
            assertEquals(REQUIRED, e.getMessage());
        }

        @Test
        @DisplayName("TC-U1-03: (E1, E1 - 1 day) -> InvalidStayException (earlier)")
        void tcU1_03() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(E1, E1.minusDays(1)));
            assertEquals(EARLIER, e.getMessage());
        }

        @Test
        @DisplayName("TC-U1-04: (E1, E1 - 1 s) -> InvalidStayException (earlier)")
        void tcU1_04() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(E1, E1.minusSeconds(1)));
            assertEquals(EARLIER, e.getMessage());
        }

        @Test
        @DisplayName("TC-U1-05: (E1, E1) -> valid stay, 0 min")
        void tcU1_05() {
            ParkingStay stay = new ParkingStay(E1, E1);
            assertAll(
                    () -> assertSame(E1, stay.getEntry()),
                    () -> assertSame(E1, stay.getExit()),
                    () -> assertEquals(0, stay.getDurationInMinutes()));
        }

        @Test
        @DisplayName("TC-U1-06: (E1, E1 + 1 s) -> valid stay, 0 min")
        void tcU1_06() {
            LocalDateTime exit = E1.plusSeconds(1);
            ParkingStay stay = new ParkingStay(E1, exit);
            assertAll(
                    () -> assertSame(E1, stay.getEntry()),
                    () -> assertSame(exit, stay.getExit()),
                    () -> assertEquals(0, stay.getDurationInMinutes()));
        }
    }

    // ------------------------------------------------------------------
    // Section 4 / 6 / 7 - U2 getDurationInMinutes (6 deltas)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("U2 - getDurationInMinutes")
    class Duration {

        @ParameterizedTest(name = "delta = {0} s -> {1} min")
        @CsvSource({
                "0,     0",     // BVA
                "59,    0",     // BVA + EG
                "60,    1",     // BVA
                "119,   1",     // EG: truncates, does not round
                "3600,  60",    // EC
                "86400, 1440"   // BVA: one full day
        })
        void durationInMinutes(long deltaSeconds, long expectedMinutes) {
            ParkingStay stay = new ParkingStay(E1, E1.plusSeconds(deltaSeconds));
            assertEquals(expectedMinutes, stay.getDurationInMinutes());
        }
    }

    // ------------------------------------------------------------------
    // Section 7 - pairwise U1 (2 entries x 6 exits = 12 tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 7 - pairwise (U1: 12 tests)")
    class Pairwise {

        static Stream<Arguments> combinations() {
            String[] entries = {"null", "E1"};
            // exit label, offset in seconds relative to E1 (null = exit is null)
            Object[][] exits = {
                    {"null", null},
                    {"E1 - 1 day", -86400L},
                    {"E1 - 1 s", -1L},
                    {"E1", 0L},
                    {"E1 + 1 s", 1L},
                    {"E1 + 1 day", 86400L}
            };
            List<Arguments> list = new ArrayList<>();
            for (String entry : entries) {
                for (Object[] exit : exits) {
                    list.add(Arguments.of(entry, exit[0], exit[1]));
                }
            }
            return list.stream();
        }

        @ParameterizedTest(name = "entry = {0}, exit = {1}")
        @MethodSource("combinations")
        void constructor(String entryLabel, String exitLabel, Long exitOffset) {
            LocalDateTime entry = "null".equals(entryLabel) ? null : E1;
            LocalDateTime exit = exitOffset == null ? null : E1.plusSeconds(exitOffset);

            if (entry == null || exit == null) {
                InvalidStayException e = assertThrows(InvalidStayException.class,
                        () -> new ParkingStay(entry, exit));
                assertEquals(REQUIRED, e.getMessage());
            } else if (exitOffset < 0) {
                InvalidStayException e = assertThrows(InvalidStayException.class,
                        () -> new ParkingStay(entry, exit));
                assertEquals(EARLIER, e.getMessage());
            } else {
                ParkingStay stay = new ParkingStay(entry, exit);
                assertAll(
                        () -> assertSame(entry, stay.getEntry()),
                        () -> assertSame(exit, stay.getExit()),
                        () -> assertEquals(exitOffset / 60, stay.getDurationInMinutes()));
            }
        }
    }

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (DC-01 .. DC-03)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 8 - decision coverage (D1, D2)")
    class DecisionCoverage {

        @Test
        @DisplayName("DC-01: ParkingStay(null, E1) -> D1 = T")
        void dc01() {
            assertThrows(InvalidStayException.class, () -> new ParkingStay(null, E1));
        }

        @Test
        @DisplayName("DC-02: ParkingStay(E1, E1 - 1 min) -> D1 = F, D2 = T")
        void dc02() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(E1, E1.minusMinutes(1)));
            assertEquals(EARLIER, e.getMessage());
        }

        @Test
        @DisplayName("DC-03: ParkingStay(E1, E1 + 60 min) -> D1 = F, D2 = F")
        void dc03() {
            assertEquals(60, new ParkingStay(E1, E1.plusMinutes(60)).getDurationInMinutes());
        }
    }

    // ------------------------------------------------------------------
    // Section 9 - MC/DC (D1: A || B)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 9 - MC/DC (D1 = isMissing(entry) || isMissing(exit))")
    class McDc {

        @Test
        @DisplayName("MC-01: (null, E1) -> A = T -> D1 = T")
        void mc01() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(null, E1));
            assertEquals(REQUIRED, e.getMessage());
        }

        @Test
        @DisplayName("MC-02: (E1, null) -> A = F, B = T -> D1 = T")
        void mc02() {
            InvalidStayException e = assertThrows(InvalidStayException.class,
                    () -> new ParkingStay(E1, null));
            assertEquals(REQUIRED, e.getMessage());
        }

        @Test
        @DisplayName("MC-03: (E1, E1 + 1 h) -> A = F, B = F -> D1 = F")
        void mc03() {
            assertEquals(60, new ParkingStay(E1, E1.plusHours(1)).getDurationInMinutes());
        }
    }
}
