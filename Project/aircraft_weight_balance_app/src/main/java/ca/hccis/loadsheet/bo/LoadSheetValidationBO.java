package ca.hccis.loadsheet.bo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Validation the annotations on LoadSheet can't do.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetValidationBO {

    /**
     * Check the flight date is a real calendar date (not 2026-02-30) and is not in the future.
     * A blank or badly formed date is left to the annotations on LoadSheet.
     *
     * @param flightDate yyyy-MM-dd
     * @return the error message, or null when the date is fine
     * @author Kody Verhulp
     * @since 20261120
     */
    public static String validateFlightDate(String flightDate) {
        if (flightDate == null || !flightDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            if (LocalDate.parse(flightDate).isAfter(LocalDate.now())) {
                return "can not be in the future";
            }
        } catch (DateTimeParseException e) {
            return "is not a real date";
        }
        return null;
    }
}
