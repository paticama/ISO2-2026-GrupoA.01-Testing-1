package iso2.grupoa01.parking.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Units U9 (isValidDate, validate and private invalidDate), U10 (daysInMonth,
 * isLeapYear) and U11 (isYearInRange, isMonthInRange, isThirtyDayMonth,
 * isDayInRange).
 */
@DisplayName("DateValidator (U9, U10 & U11)")
class DateValidatorTest {

    private DateValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DateValidator();
    }

    /**
     * Expected outcome of a (day, month, year) row: {@code valid}, {@code year},
     * {@code month} or {@code day} (with the last day of the month).
     */
    void assertDate(int day, int month, int year, String expected, Integer lastDay) {
        if ("valid".equals(expected)) {
            assertTrue(validator.isValidDate(day, month, year), "isValidDate");
            assertDoesNotThrow(() -> validator.validate(day, month, year), "validate");
            return;
        }
        String reason = switch (expected) {
            case "year" -> "the year must be between 1 and 9999";
            case "month" -> "the month must be between 1 and 12";
            case "day" -> "the day must be between 1 and " + lastDay;
            default -> throw new IllegalArgumentException("Unknown outcome " + expected);
        };
        String message = String.format("Invalid date %02d/%02d/%04d: %s", day, month, year, reason);

        assertFalse(validator.isValidDate(day, month, year), "isValidDate");
        InvalidDateException e = assertThrows(InvalidDateException.class,
                () -> validator.validate(day, month, year), "validate");
        assertEquals(message, e.getMessage());
    }

    // ------------------------------------------------------------------
    // U9 - isValidDate & validate
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 6 - each-use (U9: 7 tests, run through both methods)")
    class EachUseU9 {

        @ParameterizedTest(name = "{0}: ({1}, {2}, {3}) -> {4} {5}")
        @CsvSource({
                "TC-U9-01, 0,  0,  2026,  month,",
                "TC-U9-02, 31, 13, 2028,  month,",
                "TC-U9-03, 1,  1,  0,     year,",
                "TC-U9-04, 28, 2,  10000, year,",
                "TC-U9-05, 29, 4,  1,     valid,",
                "TC-U9-06, 30, 12, 9999,  valid,",
                "TC-U9-07, 32, 1,  2026,  day,   31"
        })
        void isValidDateAndValidate(String id, int day, int month, int year,
                                    String expected, Integer lastDay) {
            assertDate(day, month, year, expected, lastDay);
        }
    }

    @Nested
    @DisplayName("Section 7 - pairwise (U9: 42 tests, run through both methods)")
    class PairwiseU9 {

        @ParameterizedTest(name = "#{0}: ({1}, {2}, {3}) -> {4} {5}")
        @CsvSource({
                "1,  1,  2,  10000, year,",
                "2,  28, 1,  0,     year,",
                "3,  29, 4,  0,     year,",
                "4,  0,  1,  1,     day,   31",
                "5,  28, 0,  10000, year,",
                "6,  28, 13, 1,     month,",
                "7,  30, 13, 9999,  month,",
                "8,  32, 13, 0,     year,",
                "9,  0,  0,  2026,  month,",
                "10, 31, 1,  2028,  valid,",
                "11, 32, 4,  1,     day,   30",
                "12, 28, 4,  2028,  valid,",
                "13, 32, 2,  2026,  day,   28",
                "14, 29, 13, 10000, year,",
                "15, 1,  12, 9999,  valid,",
                "16, 0,  4,  9999,  day,   30",
                "17, 29, 1,  2026,  valid,",
                "18, 31, 4,  10000, year,",
                "19, 0,  12, 10000, year,",
                "20, 30, 2,  0,     year,",
                "21, 0,  2,  2028,  day,   29",
                "22, 28, 2,  9999,  valid,",
                "23, 31, 13, 2026,  month,",
                "24, 29, 12, 2028,  valid,",
                "25, 30, 12, 1,     valid,",
                "26, 1,  4,  2026,  valid,",
                "27, 31, 0,  9999,  month,",
                "28, 30, 1,  10000, year,",
                "29, 31, 12, 0,     year,",
                "30, 28, 12, 2026,  valid,",
                "31, 29, 0,  1,     month,",
                "32, 32, 0,  2028,  month,",
                "33, 1,  0,  0,     year,",
                "34, 31, 2,  1,     day,   28",
                "35, 32, 1,  9999,  day,   31",
                "36, 1,  13, 2028,  month,",
                "37, 30, 4,  2026,  valid,",
                "38, 32, 12, 10000, year,",
                "39, 0,  13, 0,     year,",
                "40, 30, 0,  2028,  month,",
                "41, 1,  1,  1,     valid,",
                "42, 29, 2,  9999,  day,   28"
        })
        void isValidDateAndValidate(int id, int day, int month, int year,
                                    String expected, Integer lastDay) {
            assertDate(day, month, year, expected, lastDay);
        }
    }

    // ------------------------------------------------------------------
    // U10 - daysInMonth & isLeapYear
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 6 - each-use (U10 daysInMonth: 6 tests)")
    class EachUseDaysInMonth {

        @ParameterizedTest(name = "{0}: daysInMonth({1}, {2}) -> InvalidDateException")
        @CsvSource({
                "TC-U10-01, 0,  2026",
                "TC-U10-02, 13, 2028"
        })
        void invalidMonth(String id, int month, int year) {
            InvalidDateException e = assertThrows(InvalidDateException.class,
                    () -> validator.daysInMonth(month, year));
            assertEquals("Invalid month " + month + ": it must be between 1 and 12", e.getMessage());
        }

        @ParameterizedTest(name = "{0}: daysInMonth({1}, {2}) -> {3}")
        @CsvSource({
                "TC-U10-03, 1,  1,    31",
                "TC-U10-04, 2,  1900, 28",
                "TC-U10-05, 4,  2000, 30",
                "TC-U10-06, 12, 2026, 31"
        })
        void validMonth(String id, int month, int year, int expected) {
            assertEquals(expected, validator.daysInMonth(month, year));
        }
    }

    @Nested
    @DisplayName("Section 7 - pairwise (U10 daysInMonth: 30 combinations)")
    class PairwiseDaysInMonth {

        static Stream<Arguments> combinations() {
            int[] months = {0, 1, 2, 4, 12, 13};
            int[] years = {1, 1900, 2000, 2026, 2028};
            Set<Integer> leapYears = Set.of(2000, 2028);
            List<Arguments> list = new ArrayList<>();
            for (int month : months) {
                for (int year : years) {
                    Integer expected = switch (month) {
                        case 1, 12 -> 31;
                        case 2 -> leapYears.contains(year) ? 29 : 28;
                        case 4 -> 30;
                        default -> null; // exception
                    };
                    list.add(Arguments.of(month, year, expected));
                }
            }
            return list.stream();
        }

        @ParameterizedTest(name = "daysInMonth({0}, {1}) -> {2}")
        @MethodSource("combinations")
        void daysInMonth(int month, int year, Integer expected) {
            if (expected == null) {
                assertThrows(InvalidDateException.class, () -> validator.daysInMonth(month, year));
            } else {
                assertEquals(expected, validator.daysInMonth(month, year));
            }
        }
    }

    @Nested
    @DisplayName("U10 - isLeapYear (9 tests)")
    class LeapYear {

        @ParameterizedTest(name = "isLeapYear({0}) -> {1}")
        @CsvSource({
                "0,    true",   // EG: no range check
                "1,    false",
                "4,    true",
                "100,  false",
                "400,  true",
                "1900, false",  // EG: divisible by 100
                "2000, true",   // EG: divisible by 400
                "2026, false",
                "2028, true"
        })
        void isLeapYear(int year, boolean expected) {
            assertEquals(expected, validator.isLeapYear(year));
        }
    }

    // ------------------------------------------------------------------
    // U11 - package-private predicates
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("U11 - single-variable predicates (28 tests)")
    class SingleVariablePredicates {

        @ParameterizedTest(name = "isYearInRange({0}) -> {1}")
        @CsvSource({
                "-1,    false",  // EG
                "0,     false",
                "1,     true",
                "2,     true",
                "9998,  true",
                "9999,  true",
                "10000, false"
        })
        void isYearInRange(int year, boolean expected) {
            assertEquals(expected, validator.isYearInRange(year));
        }

        @ParameterizedTest(name = "isMonthInRange({0}) -> {1}")
        @CsvSource({
                "-1, false",  // EG
                "0,  false",
                "1,  true",
                "2,  true",
                "11, true",
                "12, true",
                "13, false"
        })
        void isMonthInRange(int month, boolean expected) {
            assertEquals(expected, validator.isMonthInRange(month));
        }

        static IntStream monthsZeroToThirteen() {
            return IntStream.rangeClosed(0, 13);
        }

        @ParameterizedTest(name = "isThirtyDayMonth({0})")
        @MethodSource("monthsZeroToThirteen")
        void isThirtyDayMonth(int month) {
            boolean expected = month == 4 || month == 6 || month == 9 || month == 11;
            assertEquals(expected, validator.isThirtyDayMonth(month));
        }
    }

    @Nested
    @DisplayName("Section 6 - each-use (U11 isDayInRange: 9 tests)")
    class EachUseDayInRange {

        @ParameterizedTest(name = "{0}: isDayInRange({1}, {2}) -> {3}")
        @CsvSource({
                "TC-U11-01, -1, 28, false",
                "TC-U11-02, 0,  29, false",
                "TC-U11-03, 1,  30, true",
                "TC-U11-04, 2,  31, true",
                "TC-U11-05, 28, 28, true",
                "TC-U11-06, 29, 29, true",
                "TC-U11-07, 30, 30, true",
                "TC-U11-08, 31, 31, true",
                "TC-U11-09, 32, 31, false"
        })
        void isDayInRange(String id, int day, int lastDay, boolean expected) {
            assertEquals(expected, validator.isDayInRange(day, lastDay));
        }
    }

    @Nested
    @DisplayName("Section 7 - pairwise (U11 isDayInRange: 36 combinations)")
    class PairwiseDayInRange {

        static Stream<Arguments> combinations() {
            int[] days = {-1, 0, 1, 2, 28, 29, 30, 31, 32};
            int[] lastDays = {28, 29, 30, 31};
            List<Arguments> list = new ArrayList<>();
            for (int day : days) {
                for (int lastDay : lastDays) {
                    list.add(Arguments.of(day, lastDay, day >= 1 && day <= lastDay));
                }
            }
            return list.stream();
        }

        @ParameterizedTest(name = "isDayInRange({0}, {1}) -> {2}")
        @MethodSource("combinations")
        void isDayInRange(int day, int lastDay, boolean expected) {
            assertEquals(expected, validator.isDayInRange(day, lastDay));
        }
    }

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (DC-16 .. DC-36)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 8 - decision coverage (D9 .. D21)")
    class DecisionCoverage {

        @Test
        @DisplayName("DC-16: isValidDate(1, 1, 2026) -> D9 = T")
        void dc16() {
            assertTrue(validator.isValidDate(1, 1, 2026));
        }

        @Test
        @DisplayName("DC-17: isValidDate(1, 1, 0) -> D9 = F")
        void dc17() {
            assertFalse(validator.isValidDate(1, 1, 0));
        }

        @Test
        @DisplayName("DC-18: validate(1, 1, 0) -> D10 = T (year exception)")
        void dc18() {
            InvalidDateException e = assertThrows(InvalidDateException.class,
                    () -> validator.validate(1, 1, 0));
            assertEquals("Invalid date 01/01/0000: the year must be between 1 and 9999", e.getMessage());
        }

        @Test
        @DisplayName("DC-19: validate(1, 13, 2026) -> D10 = F, D11 = T (month exception)")
        void dc19() {
            InvalidDateException e = assertThrows(InvalidDateException.class,
                    () -> validator.validate(1, 13, 2026));
            assertEquals("Invalid date 01/13/2026: the month must be between 1 and 12", e.getMessage());
        }

        @Test
        @DisplayName("DC-20: validate(32, 1, 2026) -> D10 = F, D11 = F, D12 = T (day exception)")
        void dc20() {
            InvalidDateException e = assertThrows(InvalidDateException.class,
                    () -> validator.validate(32, 1, 2026));
            assertEquals("Invalid date 32/01/2026: the day must be between 1 and 31", e.getMessage());
        }

        @Test
        @DisplayName("DC-21: validate(31, 12, 2026) -> D10 = F, D11 = F, D12 = F (no exception)")
        void dc21() {
            assertDoesNotThrow(() -> validator.validate(31, 12, 2026));
        }

        @Test
        @DisplayName("DC-22: daysInMonth(13, 2026) -> D13 = T (month exception)")
        void dc22() {
            assertThrows(InvalidDateException.class, () -> validator.daysInMonth(13, 2026));
        }

        @ParameterizedTest(name = "{0}: daysInMonth({1}, {2}) -> {3}")
        @CsvSource({
                "DC-23, 2, 2028, 29",  // D13 = F, D14 = T, D15 = T
                "DC-24, 2, 2026, 28",  // D13 = F, D14 = T, D15 = F
                "DC-25, 4, 2026, 30",  // D13 = F, D14 = F, D16 = T
                "DC-26, 1, 2026, 31"   // D13 = F, D14 = F, D16 = F
        })
        void daysInMonth(String id, int month, int year, int expected) {
            assertEquals(expected, validator.daysInMonth(month, year));
        }

        @Test
        @DisplayName("DC-27: isLeapYear(2028) -> D17 = T")
        void dc27() {
            assertTrue(validator.isLeapYear(2028));
        }

        @Test
        @DisplayName("DC-28: isLeapYear(2026) -> D17 = F")
        void dc28() {
            assertFalse(validator.isLeapYear(2026));
        }

        @Test
        @DisplayName("DC-29: isYearInRange(1) -> D18 = T")
        void dc29() {
            assertTrue(validator.isYearInRange(1));
        }

        @Test
        @DisplayName("DC-30: isYearInRange(0) -> D18 = F")
        void dc30() {
            assertFalse(validator.isYearInRange(0));
        }

        @Test
        @DisplayName("DC-31: isMonthInRange(1) -> D19 = T")
        void dc31() {
            assertTrue(validator.isMonthInRange(1));
        }

        @Test
        @DisplayName("DC-32: isMonthInRange(0) -> D19 = F")
        void dc32() {
            assertFalse(validator.isMonthInRange(0));
        }

        @Test
        @DisplayName("DC-33: isThirtyDayMonth(4) -> D20 = T")
        void dc33() {
            assertTrue(validator.isThirtyDayMonth(4));
        }

        @Test
        @DisplayName("DC-34: isThirtyDayMonth(1) -> D20 = F")
        void dc34() {
            assertFalse(validator.isThirtyDayMonth(1));
        }

        @Test
        @DisplayName("DC-35: isDayInRange(1, 28) -> D21 = T")
        void dc35() {
            assertTrue(validator.isDayInRange(1, 28));
        }

        @Test
        @DisplayName("DC-36: isDayInRange(0, 28) -> D21 = F")
        void dc36() {
            assertFalse(validator.isDayInRange(0, 28));
        }
    }

    // ------------------------------------------------------------------
    // Section 9 - MC/DC (MC-04 .. MC-25)
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Section 9 - MC/DC D9: isValidDate = A && B && C")
    class McDcIsValidDate {

        @ParameterizedTest(name = "{0}: isValidDate({1}, {2}, {3}) -> {4}")
        @CsvSource({
                "MC-04, 1,  1,  2026, true",   // base case: T T T
                "MC-05, 1,  1,  0,    false",  // A = F
                "MC-06, 1,  13, 2026, false",  // A = T, B = F
                "MC-07, 32, 1,  2026, false"   // A = T, B = T, C = F
        })
        void isValidDate(String id, int day, int month, int year, boolean expected) {
            assertEquals(expected, validator.isValidDate(day, month, year));
        }
    }

    @Nested
    @DisplayName("Section 9 - MC/DC D17: isLeapYear = (a && b) || c")
    class McDcIsLeapYear {

        @ParameterizedTest(name = "{0}: isLeapYear({1}) -> {2}")
        @CsvSource({
                "MC-08, 2028, true",   // a = T, b = T, c = F (base case)
                "MC-09, 2026, false",  // a = F            (a: MC-08 vs MC-09)
                "MC-10, 1900, false",  // a = T, b = F, c = F (b: MC-08 vs MC-10)
                "MC-11, 2000, true"    // a = T, b = F, c = T (c: MC-10 vs MC-11)
        })
        void isLeapYear(String id, int year, boolean expected) {
            assertEquals(expected, validator.isLeapYear(year));
        }
    }

    @Nested
    @DisplayName("Section 9 - MC/DC D18: isYearInRange = A && B")
    class McDcIsYearInRange {

        @ParameterizedTest(name = "{0}: isYearInRange({1}) -> {2}")
        @CsvSource({
                "MC-12, 2026,  true",
                "MC-13, 0,     false",
                "MC-14, 10000, false"
        })
        void isYearInRange(String id, int year, boolean expected) {
            assertEquals(expected, validator.isYearInRange(year));
        }
    }

    @Nested
    @DisplayName("Section 9 - MC/DC D19: isMonthInRange = A && B")
    class McDcIsMonthInRange {

        @ParameterizedTest(name = "{0}: isMonthInRange({1}) -> {2}")
        @CsvSource({
                "MC-15, 6,  true",
                "MC-16, 0,  false",
                "MC-17, 13, false"
        })
        void isMonthInRange(String id, int month, boolean expected) {
            assertEquals(expected, validator.isMonthInRange(month));
        }
    }

    @Nested
    @DisplayName("Section 9 - MC/DC D20: isThirtyDayMonth = A || B || C || D")
    class McDcIsThirtyDayMonth {

        @Test
        @DisplayName("MC-18: isThirtyDayMonth(1) -> false (base case)")
        void mc18() {
            assertFalse(validator.isThirtyDayMonth(1));
        }

        @ParameterizedTest(name = "{0}: isThirtyDayMonth({1}) -> true")
        @CsvSource({
                "MC-19, 4",   // A = T
                "MC-20, 6",   // A = F, B = T
                "MC-21, 9",   // A = F, B = F, C = T
                "MC-22, 11"   // A = F, B = F, C = F, D = T
        })
        void thirtyDayMonths(String id, int month) {
            assertTrue(validator.isThirtyDayMonth(month));
        }
    }

    @Nested
    @DisplayName("Section 9 - MC/DC D21: isDayInRange = A && B")
    class McDcIsDayInRange {

        @ParameterizedTest(name = "{0}: isDayInRange({1}, {2}) -> {3}")
        @CsvSource({
                "MC-23, 15, 30, true",
                "MC-24, 0,  30, false",
                "MC-25, 31, 30, false"
        })
        void isDayInRange(String id, int day, int lastDay, boolean expected) {
            assertEquals(expected, validator.isDayInRange(day, lastDay));
        }
    }
}
