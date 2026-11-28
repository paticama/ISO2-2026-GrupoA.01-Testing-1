package iso2.grupoa01.parking.domain;

/**
 * Thrown when a date does not exist: the year or the month is out of range,
 * or the day is not valid for that month and year (for example 30/02/2026).
 */
public class InvalidDateException extends IllegalArgumentException {

    public InvalidDateException(String message) {
        super(message);
    }
}
