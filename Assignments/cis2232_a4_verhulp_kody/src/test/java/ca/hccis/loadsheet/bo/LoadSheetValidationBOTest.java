package ca.hccis.loadsheet.bo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests for the flight date business validation (no database needed).
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetValidationBOTest {

    @Test
    public void pastDateIsFine() {
        assertNull(LoadSheetValidationBO.validateFlightDate("2026-09-01"));
        assertNull(LoadSheetValidationBO.validateFlightDate(LocalDate.now().toString()));
    }

    @Test
    public void futureDateIsRejected() {
        assertEquals("can not be in the future",
                LoadSheetValidationBO.validateFlightDate(LocalDate.now().plusDays(1).toString()));
    }

    @Test
    public void impossibleDateIsRejected() {
        assertEquals("is not a real date", LoadSheetValidationBO.validateFlightDate("2026-02-30"));
    }

    @Test
    public void blankOrBadlyFormedIsLeftToTheAnnotations() {
        assertNull(LoadSheetValidationBO.validateFlightDate(""));
        assertNull(LoadSheetValidationBO.validateFlightDate("Sept 1"));
    }
}
