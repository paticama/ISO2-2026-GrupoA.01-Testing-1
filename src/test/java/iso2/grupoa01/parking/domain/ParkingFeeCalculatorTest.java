package iso2.grupoa01.parking.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Units U3 (ParkingFeeCalculator.calculateCost) and U4 (package-private helpers).
 *
 * <p>Valid stays are parameterized as {@code exit = E + D x 1440 min + R min + S s},
 * where E is the entry reference, D the complete 24 h blocks, R the remaining
 * minutes and S the leftover seconds.
 */
@DisplayName("ParkingFeeCalculator (U3 & U4)")
class ParkingFeeCalculatorTest {

    /** E1 = 15/12/2026 09:30 (normal date). */
    static final LocalDateTime E1 = LocalDateTime.of(2026, 12, 15, 9, 30);
    /** E2 = 31/12/2026 23:50 (crosses month and year). */
    static final LocalDateTime E2 = LocalDateTime.of(2026, 12, 31, 23, 50);
    /** E3 = 28/02/2028 23:30 (crosses 29 February of a leap year). */
    static final LocalDateTime E3 = LocalDateTime.of(2028, 2, 28, 23, 30);

    private ParkingFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ParkingFeeCalculator();
    }

    static LocalDateTime entry(String label) {
        return switch (label) {
            case "E1" -> E1;
            case "E2" -> E2;
            case "E3" -> E3;
            default -> throw new IllegalArgumentException("Unknown entry " + label);
        };
    }

    static LocalDateTime exit(LocalDateTime entry, long d, long r, long s) {
        return entry.plusMinutes(d * 1440 + r).plusSeconds(s);
    }

    /** Runs one valid stay and checks the expected cost (exact value and 2 decimals). */
    void assertCost(String e, long d, long r, long s, long t, String expected) {
        LocalDateTime entry = entry(e);
        LocalDateTime exit = exit(entry, d, r, s);
        assertEquals(t, new ParkingStay(entry, exit).getDurationInMinutes(), "T (min)");
        assertEquals(new BigDecimal(expected), calculator.calculateCost(entry, exit));
    }

    // ------------------------------------------------------------------
    // Section 6 - each-use (U3: 11 fee tests + 2 delegation tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 6 - each-use (U3: 13 tests)")
    class EachUse {

        @ParameterizedTest(name = "{0}: E={1}, D={2}, R={3}, S={4}, T={5} -> {6}")
        @CsvSource({
                "TC-U3-01, E1, 0, 0,    0,  0,     0.00",
                "TC-U3-02, E2, 1, 29,   59, 1469,  21.45",
                "TC-U3-03, E3, 2, 30,   0,  2910,  41.50",
                "TC-U3-04, E1, 7, 31,   59, 10111, 141.55",
                "TC-U3-05, E2, 0, 399,  0,  399,   18.45",
                "TC-U3-06, E3, 1, 400,  59, 1840,  40.00",
                "TC-U3-07, E1, 2, 401,  0,  3281,  60.00",
                "TC-U3-08, E2, 0, 429,  59, 429,   19.95",
                "TC-U3-09, E3, 0, 430,  0,  430,   20.00",
                "TC-U3-10, E1, 0, 431,  59, 431,   20.00",
                "TC-U3-11, E2, 7, 1439, 0,  11519, 160.00"
        })
        void calculateCost(String id, String e, long d, long r, long s, long t, String expected) {
            assertCost(e, d, r, s, t, expected);
        }

        @Test
        @DisplayName("TC-U3-12: entry = null -> InvalidStayException")
        void tcU3_12() {
            assertThrows(InvalidStayException.class, () -> calculator.calculateCost(null, E1));
        }

        @Test
        @DisplayName("TC-U3-13: exit = E1 - 1 min -> InvalidStayException")
        void tcU3_13() {
            assertThrows(InvalidStayException.class,
                    () -> calculator.calculateCost(E1, E1.minusMinutes(1)));
        }
    }

    // ------------------------------------------------------------------
    // Section 7 - pairwise (U3: 44 tests + 2 delegation tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 7 - pairwise (U3: 44 + 2 tests)")
    class Pairwise {

        @ParameterizedTest(name = "#{0}: E={1}, D={2}, R={3}, S={4}, T={5} -> {6}")
        @CsvSource({
                "1,  E1, 0, 0,    0,  0,     0.00",
                "2,  E1, 1, 29,   59, 1469,  21.45",
                "3,  E2, 0, 30,   59, 30,    0.00",
                "4,  E2, 1, 31,   0,  1471,  21.55",
                "5,  E3, 2, 0,    59, 2880,  40.00",
                "6,  E3, 7, 29,   0,  10109, 141.45",
                "7,  E1, 2, 30,   0,  2910,  41.50",
                "8,  E1, 7, 31,   59, 10111, 141.55",
                "9,  E2, 2, 399,  0,  3279,  59.95",
                "10, E2, 7, 400,  0,  10480, 160.00",
                "11, E3, 0, 399,  59, 399,   18.45",
                "12, E3, 1, 400,  59, 1840,  40.00",
                "13, E1, 0, 401,  0,  401,   18.55",
                "14, E1, 0, 429,  0,  429,   19.95",
                "15, E1, 0, 430,  0,  430,   20.00",
                "16, E1, 0, 431,  0,  431,   20.00",
                "17, E1, 0, 1439, 0,  1439,  20.00",
                "18, E2, 1, 401,  59, 1841,  40.00",
                "19, E2, 1, 429,  59, 1869,  40.00",
                "20, E2, 1, 430,  59, 1870,  40.00",
                "21, E2, 1, 431,  59, 1871,  40.00",
                "22, E2, 1, 1439, 59, 2879,  40.00",
                "23, E1, 0, 400,  0,  400,   18.50",
                "24, E1, 1, 399,  0,  1839,  39.95",
                "25, E2, 0, 29,   0,  29,    0.00",
                "26, E2, 1, 0,    0,  1440,  20.00",
                "27, E3, 0, 31,   0,  31,    0.05",
                "28, E3, 1, 30,   0,  1470,  21.50",
                "29, E3, 2, 401,  0,  3281,  60.00",
                "30, E3, 2, 429,  0,  3309,  60.00",
                "31, E3, 2, 430,  0,  3310,  60.00",
                "32, E3, 2, 431,  0,  3311,  60.00",
                "33, E3, 2, 1439, 0,  4319,  60.00",
                "34, E1, 2, 29,   0,  2909,  41.45",
                "35, E1, 2, 31,   0,  2911,  41.55",
                "36, E1, 2, 400,  0,  3280,  60.00",
                "37, E1, 7, 0,    0,  10080, 140.00",
                "38, E1, 7, 30,   0,  10110, 141.50",
                "39, E1, 7, 399,  0,  10479, 159.95",
                "40, E1, 7, 401,  0,  10481, 160.00",
                "41, E1, 7, 429,  0,  10509, 160.00",
                "42, E1, 7, 430,  0,  10510, 160.00",
                "43, E1, 7, 431,  0,  10511, 160.00",
                "44, E1, 7, 1439, 0,  11519, 160.00"
        })
        void calculateCost(int id, String e, long d, long r, long s, long t, String expected) {
            assertCost(e, d, r, s, t, expected);
        }

        @Test
        @DisplayName("Delegation: (null, E1) -> InvalidStayException")
        void delegationNullEntry() {
            assertThrows(InvalidStayException.class, () -> calculator.calculateCost(null, E1));
        }

        @Test
        @DisplayName("Delegation: (E1, E1 - 1 min) -> InvalidStayException")
        void delegationExitBeforeEntry() {
            assertThrows(InvalidStayException.class,
                    () -> calculator.calculateCost(E1, E1.minusMinutes(1)));
        }
    }

    // ------------------------------------------------------------------
    // Section 4 / 6 / 7 - U4 helpers (29 single-variable tests)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("U4 - helpers (29 tests)")
    class Helpers {

        @ParameterizedTest(name = "isWithinFirstDay({0}) -> {1}")
        @CsvSource({
                "0,    true",   // BVA
                "1,    true",   // BVA
                "1439, true",   // BVA
                "1440, false",  // BVA
                "1441, false",  // BVA
                "2880, false"   // EC
        })
        void isWithinFirstDay(long totalMinutes, boolean expected) {
            assertEquals(expected, calculator.isWithinFirstDay(totalMinutes));
        }

        @ParameterizedTest(name = "isWithinFreePeriod({0}) -> {1}")
        @CsvSource({
                "0,    true",   // BVA
                "29,   true",   // BVA
                "30,   true",   // BVA
                "31,   false",  // BVA
                "1439, false"   // EC
        })
        void isWithinFreePeriod(long minutes, boolean expected) {
            assertEquals(expected, calculator.isWithinFreePeriod(minutes));
        }

        @ParameterizedTest(name = "exceedsDailyCap({0}) -> {1}")
        @CsvSource({
                "0.00,  false",  // BVA
                "19.95, false",  // BVA
                "20.00, false",  // BVA
                "20.0,  false",  // EG: scale 1, verifies compareTo instead of equals
                "20.05, true",   // BVA
                "72.00, true"    // EC
        })
        void exceedsDailyCap(String cost, boolean expected) {
            assertEquals(expected, calculator.exceedsDailyCap(new BigDecimal(cost)));
        }

        @ParameterizedTest(name = "minutesAfterFreePeriod({0}) -> {1}")
        @CsvSource({
                "0,    0",     // BVA
                "29,   0",     // BVA
                "30,   0",     // BVA
                "31,   1",     // BVA
                "1439, 1409"   // EC
        })
        void minutesAfterFreePeriod(long minutes, long expected) {
            assertEquals(expected, calculator.minutesAfterFreePeriod(minutes));
        }

        @ParameterizedTest(name = "partialDayCost({0}) -> {1}")
        @CsvSource({
                "0,    0.00",   // BVA
                "1,    0.05",   // BVA
                "399,  19.95",  // BVA
                "400,  20.00",  // BVA (exactly the cap)
                "401,  20.00",  // BVA (capped)
                "1440, 20.00",  // EC
                "-1,   -0.05"   // EG: documents the lack of a negative guard
        })
        void partialDayCost(long billableMinutes, String expected) {
            assertEquals(new BigDecimal(expected), calculator.partialDayCost(billableMinutes));
        }
    }

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (DC-04 .. DC-08)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 8 - decision coverage (D3, D4, D5)")
    class DecisionCoverage {

        @ParameterizedTest(name = "{0}: calculateCost with T = {1} min -> {2}")
        @CsvSource({
                "DC-04, 30,   0.00",   // D3 = T, D4 = T, D5 = F
                "DC-05, 31,   0.05",   // D3 = T, D4 = F, D5 = F
                "DC-06, 431,  20.00",  // D3 = T, D4 = F, D5 = T
                "DC-07, 1500, 23.00",  // D3 = F, D4 = n/a, D5 = F
                "DC-08, 1841, 40.00"   // D3 = F, D4 = n/a, D5 = T
        })
        void calculateCost(String id, long totalMinutes, String expected) {
            assertEquals(new BigDecimal(expected),
                    calculator.calculateCost(E1, E1.plusMinutes(totalMinutes)));
        }
    }
}
