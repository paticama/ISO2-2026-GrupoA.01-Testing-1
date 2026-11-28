package iso2.grupoa01.parking.ui;

import iso2.grupoa01.parking.domain.DateValidator;
import iso2.grupoa01.parking.domain.InvalidDateException;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the user's input from the console.
 *
 * <p>The input stream is received in the constructor, so tests can pass
 * their own text instead of the keyboard.
 */
public class ConsoleInput {

    /** Spanish date/time format the user must type, e.g. 15/12/2026 09:30. */
    public static final String DATE_TIME_PATTERN = "dd/MM/yyyy HH:mm";

    // "uuuu" is the year in STRICT mode.
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    // Shape of the text; the groups are the day, the month and the year.
    private static final Pattern SHAPE =
            Pattern.compile("(\\d{2})/(\\d{2})/(\\d{4}) \\d{2}:\\d{2}");

    private final Scanner scanner;
    private final DateValidator dateValidator = new DateValidator();

    public ConsoleInput(InputStream in) {
        this.scanner = new Scanner(in);
    }

    /**
     * Reads one line and converts it to a date/time.
     *
     * @throws DateTimeParseException if the text does not follow {@link #DATE_TIME_PATTERN}
     *                                or the time does not exist
     * @throws InvalidDateException   if the date does not exist, e.g. 30/02/2026
     * @throws NoSuchElementException if there are no more lines to read
     */
    public LocalDateTime readDateTime() {
        String text = scanner.nextLine().trim();
        Matcher matcher = SHAPE.matcher(text);
        if (!matcher.matches()) {
            throw new DateTimeParseException("Wrong date/time format", text, 0);
        }
        dateValidator.validate(
                Integer.parseInt(matcher.group(1)),
                Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3)));
        return LocalDateTime.parse(text, FORMATTER);
    }
}
