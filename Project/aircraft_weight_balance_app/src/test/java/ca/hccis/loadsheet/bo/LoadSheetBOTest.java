package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.LoadSheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Check that the calculation brought over from assignment 2 gives the topic document's worked example.
 *
 * @author Kody Verhulp
 * @since 20261120
 */
public class LoadSheetBOTest {

    @Test
    public void workedExample() {
        LoadSheet loadSheet = new LoadSheet();
        loadSheet.setEmptyWeight(1680);
        loadSheet.setEmptyArm(39.1);
        loadSheet.setFrontSeatWeight(340);
        loadSheet.setRearSeatWeight(190);
        loadSheet.setBaggageWeight(45);
        loadSheet.setFuelLoaded(40);

        LoadSheetBO.calculate(loadSheet);

        assertEquals(2495.0, loadSheet.getTotalWeight(), 0.01);
        assertEquals(43.26, loadSheet.getCentreOfGravity(), 0.01);
        assertEquals("PASS", loadSheet.getLoadStatus());
    }
}
