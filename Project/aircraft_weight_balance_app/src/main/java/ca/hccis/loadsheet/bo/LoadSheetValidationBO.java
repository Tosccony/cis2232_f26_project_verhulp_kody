package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.LoadSheet;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.TreeMap;

/**
 * Business rule validation: the checks the annotations on LoadSheet can't do.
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
     * Business rule: the fuel loaded can't be more than the Cessna 172S tanks hold (53 US gallons usable,
     * from the topic document). A blank or negative amount is left to the annotations on LoadSheet.
     *
     * @param fuelLoaded US gallons
     * @return the error message, or null when the amount is fine
     * @author Kody Verhulp
     * @since 20261213
     */
    public static String validateFuelLoaded(Double fuelLoaded) {
        if (fuelLoaded != null && fuelLoaded > LoadSheetBO.USABLE_FUEL_CAPACITY) {
            return String.format("can not be more than the %.0f US gal the tanks hold",
                    LoadSheetBO.USABLE_FUEL_CAPACITY);
        }
        return null;
    }

    /**
     * Run the business rules above (flight date, fuel capacity) and add any errors to bindingResult, so they
     * show under the field the same way as the annotation messages. Used by the form, REST and GraphQL.
     *
     * @param loadSheet     the load sheet that was entered or sent
     * @param bindingResult the results of the annotation checks
     * @author Kody Verhulp
     * @since 20261213
     */
    public static void validate(LoadSheet loadSheet, BindingResult bindingResult) {
        String dateError = validateFlightDate(loadSheet.getFlightDate());
        if (dateError != null) {
            bindingResult.rejectValue("flightDate", "flightDate.invalid", dateError);
        }
        String fuelError = validateFuelLoaded(loadSheet.getFuelLoaded());
        if (fuelError != null) {
            bindingResult.rejectValue("fuelLoaded", "fuelLoaded.overCapacity", fuelError);
        }
    }

    /**
     * Every validation message for a load sheet sent to the REST service or GraphQL: the annotation
     * checks already in bindingResult, plus the business rules (added to bindingResult by validate).
     *
     * @param loadSheet     the load sheet that was sent
     * @param bindingResult the results of the annotation checks
     * @return field name to message, in field name order (e.g. fuelLoaded: can not be negative);
     * empty when the load sheet is valid
     * @author Kody Verhulp
     * @since 20261204
     */
    public static Map<String, String> getErrors(LoadSheet loadSheet, BindingResult bindingResult) {
        validate(loadSheet, bindingResult);
        Map<String, String> errors = new TreeMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.merge(error.getField(), error.getDefaultMessage(), (first, second) -> first + "; " + second);
        }
        return errors;
    }
}
