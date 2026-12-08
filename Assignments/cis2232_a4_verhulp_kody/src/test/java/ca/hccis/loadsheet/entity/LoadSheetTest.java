package ca.hccis.loadsheet.entity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the Spring Validation annotations on LoadSheet (no Spring or database needed).
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private LoadSheet validLoadSheet() {
        LoadSheet loadSheet = new LoadSheet();
        loadSheet.setFlightDate("2026-09-01");
        loadSheet.setTailNumber("CGKDV");
        loadSheet.setPilotName("Alex Martin");
        loadSheet.setEmptyWeight(1680.0);
        loadSheet.setEmptyArm(39.1);
        loadSheet.setFrontSeatWeight(340.0);
        loadSheet.setFuelLoaded(40.0);
        return loadSheet;
    }

    @Test
    public void validLoadSheetHasNoErrors() {
        assertTrue(validator.validate(validLoadSheet()).isEmpty());
    }

    @Test
    public void blankRequiredTextHasOneErrorEach() {
        LoadSheet loadSheet = validLoadSheet();
        loadSheet.setFlightDate("");
        loadSheet.setTailNumber(" ");
        loadSheet.setPilotName("");
        assertEquals(3, validator.validate(loadSheet).size());
    }

    @Test
    public void badDateFormatAndNegativeNumbersAreRejected() {
        LoadSheet loadSheet = validLoadSheet();
        loadSheet.setFlightDate("01/09/2026");
        loadSheet.setEmptyWeight(0.0);
        loadSheet.setBaggageWeight(-1.0);
        loadSheet.setFuelLoaded(-5.0);
        assertEquals(4, validator.validate(loadSheet).size());
    }

    @Test
    public void blankNumberIsRequired() {
        LoadSheet loadSheet = validLoadSheet();
        loadSheet.setFuelLoaded(null);
        assertEquals(1, validator.validate(loadSheet).size());
    }
}
