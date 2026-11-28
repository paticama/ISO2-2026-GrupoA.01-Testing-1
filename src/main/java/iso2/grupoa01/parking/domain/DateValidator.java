package iso2.grupoa01.parking.domain;

/**
 * Checks that a day exists in its month and year, including leap years.
 *
 * <p>Two kinds of answer are offered: {@link #isValidDate} returns a
 * {@code boolean}, and {@link #validate} throws an
 * {@link InvalidDateException} that explains what is wrong.
 */
public class DateValidator {

    static final int MIN_YEAR = 1;
    static final int MAX_YEAR = 9999;
    static final int MONTHS_PER_YEAR = 12;
    static final int FEBRUARY = 2;

    /** True if the day, month and year form a date that exists. */
    public boolean isValidDate(int day, int month, int year) {
        return isYearInRange(year)
                && isMonthInRange(month)
                && isDayInRange(day, daysInMonth(month, year));
    }

    /**
     * Checks a date.
     *
     * @throws InvalidDateException if the year, the month or the day is out of range
     */
    public void validate(int day, int month, int year) {
        if (!isYearInRange(year)) {
            throw invalidDate(day, month, year,
                    "the year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
        // daysInMonth rejects an unknown month, so ask for it before checking the day.
        if (!isMonthInRange(month)) {
            throw invalidDate(day, month, year,
                    "the month must be between 1 and " + MONTHS_PER_YEAR);
        }
        int lastDay = daysInMonth(month, year);
        if (!isDayInRange(day, lastDay)) {
            throw invalidDate(day, month, year, "the day must be between 1 and " + lastDay);
        }
    }

    /**
     * Returns the number of days of a month: 28, 29, 30 or 31.
     *
     * @throws InvalidDateException if the month is not between 1 and 12
     */
    public int daysInMonth(int month, int year) {
        if (!isMonthInRange(month)) {
            throw new InvalidDateException(
                    "Invalid month " + month + ": it must be between 1 and " + MONTHS_PER_YEAR);
        }
        if (month == FEBRUARY) {
            return isLeapYear(year) ? 29 : 28;
        }
        if (isThirtyDayMonth(month)) {
            return 30;
        }
        return 31;
    }

    /**
     * True if the year is a leap year: divisible by 4 and not by 100,
     * or divisible by 400.
     */
    public boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    // The condition checks below are package-private so tests can call them directly.

    /** True if the year can be written with four digits and is not zero. */
    boolean isYearInRange(int year) {
        return year >= MIN_YEAR && year <= MAX_YEAR;
    }

    /** True if the month is between 1 (January) and 12 (December). */
    boolean isMonthInRange(int month) {
        return month >= 1 && month <= MONTHS_PER_YEAR;
    }

    /** True for April, June, September and November. */
    boolean isThirtyDayMonth(int month) {
        return month == 4 || month == 6 || month == 9 || month == 11;
    }

    /** True if the day is between 1 and the last day of the month. */
    boolean isDayInRange(int day, int lastDay) {
        return day >= 1 && day <= lastDay;
    }

    private InvalidDateException invalidDate(int day, int month, int year, String reason) {
        String date = String.format("%02d/%02d/%04d", day, month, year);
        return new InvalidDateException("Invalid date " + date + ": " + reason);
    }
}
