package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.LoadSheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The two unit tests of the project's calculation (Sprint 5): total weight, centre of gravity and PASS/FAIL.
 * Expected values are worked out by hand from the topic document.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetBOTest {

    /**
     * The topic document's worked example: 2495 lb, CG 43.26 in, inside every limit, so PASS.
     *
     * @author Kody Verhulp
     * @since 20261120
     */
    @Test
    public void workedExample() {
        LoadSheet loadSheet = new LoadSheet();
        loadSheet.setEmptyWeight(1680.0);
        loadSheet.setEmptyArm(39.1);
        loadSheet.setFrontSeatWeight(340.0);
        loadSheet.setRearSeatWeight(190.0);
        loadSheet.setBaggageWeight(45.0);
        loadSheet.setFuelLoaded(40.0);

        LoadSheetBO.calculate(loadSheet);

        assertEquals(2495.0, loadSheet.getTotalWeight(), 0.01);
        assertEquals(43.26, loadSheet.getCentreOfGravity(), 0.0);
        assertEquals("PASS", loadSheet.getLoadStatus());
    }

    /**
     * The worked example with full tanks (53 gal): 1680 + 340 + 190 + 45 + 53 x 6 = 2573 lb, over the 2550 lb
     * maximum gross weight, so FAIL even though the CG (111677 / 2573 = 43.40 in) is inside its limits.
     *
     * @author Kody Verhulp
     * @since 20261213
     */
    @Test
    public void overMaxGrossWeightFails() {
        LoadSheet loadSheet = new LoadSheet();
        loadSheet.setEmptyWeight(1680.0);
        loadSheet.setEmptyArm(39.1);
        loadSheet.setFrontSeatWeight(340.0);
        loadSheet.setRearSeatWeight(190.0);
        loadSheet.setBaggageWeight(45.0);
        loadSheet.setFuelLoaded(53.0);

        double centreOfGravity = LoadSheetBO.calculate(loadSheet);

        assertEquals(2573.0, loadSheet.getTotalWeight(), 0.01);
        assertEquals(43.40, centreOfGravity, 0.0);
        assertEquals("FAIL", loadSheet.getLoadStatus());
    }
}
