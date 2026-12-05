package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.LoadSheet;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.TreeMap;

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

    /**
     * Every validation message for a load sheet sent to the REST service or GraphQL: the annotation
     * checks already in bindingResult, plus the flight date check above (added to bindingResult).
     *
     * @param loadSheet     the load sheet that was sent
     * @param bindingResult the results of the annotation checks
     * @return field name to message, in field name order (e.g. fuelLoaded: can not be negative);
     * empty when the load sheet is valid
     * @author Kody Verhulp
     * @since 20261204
     */
    public static Map<String, String> getErrors(LoadSheet loadSheet, BindingResult bindingResult) {
        String dateError = validateFlightDate(loadSheet.getFlightDate());
        if (dateError != null) {
            bindingResult.rejectValue("flightDate", "flightDate.invalid", dateError);
        }
        Map<String, String> errors = new TreeMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.merge(error.getField(), error.getDefaultMessage(), (first, second) -> first + "; " + second);
        }
        return errors;
    }
}
