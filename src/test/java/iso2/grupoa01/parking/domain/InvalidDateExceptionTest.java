package iso2.grupoa01.parking.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Unit U12: InvalidDateException (2 tests). */
@DisplayName("InvalidDateException (U12)")
class InvalidDateExceptionTest {

    @Test
    @DisplayName("\"x\" -> message kept, instance of IllegalArgumentException (EC)")
    void keepsMessage() {
        InvalidDateException e = new InvalidDateException("x");
        assertEquals("x", e.getMessage());
        assertInstanceOf(IllegalArgumentException.class, e);
    }

    @Test
    @DisplayName("null -> getMessage() is null (EG)")
    void nullMessage() {
        assertNull(new InvalidDateException(null).getMessage());
    }
}
