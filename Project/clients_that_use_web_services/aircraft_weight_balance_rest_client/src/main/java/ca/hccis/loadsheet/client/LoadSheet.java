package ca.hccis.loadsheet.client;

/**
 * A load sheet as the REST service sends and receives it (JSON, converted by Gson). Fields left null
 * are not sent, so the service answers "is required" for any entry left blank. totalWeight,
 * centreOfGravity and loadStatus come back from the service, which always calculates them itself.
 *
 * @author Kody Verhulp
 * @since 20261204
 */
public class LoadSheet {

    private Integer loadSheetId;
    private String flightDate;
    private String tailNumber;
    private String pilotName;
    private Double emptyWeight;
    private Double emptyArm;
    private Double frontSeatWeight;
    private Double rearSeatWeight;
    private Double baggageWeight;
    private Double fuelLoaded;
    private Double totalWeight;
    private Double centreOfGravity;
    private String loadStatus;

    public Integer getLoadSheetId() {
        return loadSheetId;
    }

    public String getFlightDate() {
        return flightDate;
    }

    public void setFlightDate(String flightDate) {
        this.flightDate = flightDate;
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public void setTailNumber(String tailNumber) {
        this.tailNumber = tailNumber;
    }

    public String getPilotName() {
        return pilotName;
    }

    public void setPilotName(String pilotName) {
        this.pilotName = pilotName;
    }

    public Double getEmptyWeight() {
        return emptyWeight;
    }

    public void setEmptyWeight(Double emptyWeight) {
        this.emptyWeight = emptyWeight;
    }

    public Double getEmptyArm() {
        return emptyArm;
    }

    public void setEmptyArm(Double emptyArm) {
        this.emptyArm = emptyArm;
    }

    public Double getFrontSeatWeight() {
        return frontSeatWeight;
    }

    public void setFrontSeatWeight(Double frontSeatWeight) {
        this.frontSeatWeight = frontSeatWeight;
    }

    public Double getRearSeatWeight() {
        return rearSeatWeight;
    }

    public void setRearSeatWeight(Double rearSeatWeight) {
        this.rearSeatWeight = rearSeatWeight;
    }

    public Double getBaggageWeight() {
        return baggageWeight;
    }

    public void setBaggageWeight(Double baggageWeight) {
        this.baggageWeight = baggageWeight;
    }

    public Double getFuelLoaded() {
        return fuelLoaded;
    }

    public void setFuelLoaded(Double fuelLoaded) {
        this.fuelLoaded = fuelLoaded;
    }

    /**
     * Column headings that line up with toRow().
     *
     * @return the heading line
     * @author Kody Verhulp
     * @since 20261204
     */
    public static String rowHeading() {
        return String.format("%4s  %-10s  %-8s  %-20s  %9s  %6s  %s", "Id", "Date", "Aircraft", "Pilot",
                "Total lb", "CG in", "Status");
    }

    /**
     * The load sheet on one line, for the list of all load sheets.
     *
     * @return one line under rowHeading()
     * @author Kody Verhulp
     * @since 20261204
     */
    public String toRow() {
        return String.format("%4d  %-10s  %-8s  %-20.20s  %,9.1f  %6.2f  %s", loadSheetId, flightDate, tailNumber,
                pilotName, totalWeight, centreOfGravity, loadStatus);
    }

    /**
     * Every field, one labelled line each, with units.
     *
     * @return the load sheet details
     * @author Kody Verhulp
     * @since 20261204
     */
    @Override
    public String toString() {
        return String.format("""
                        Load sheet %d
                          Flight date:       %s
                          Tail number:       %s
                          Pilot:             %s
                          Empty weight:      %,.1f lb (arm %.2f in)
                          Front seats:       %,.1f lb
                          Rear seats:        %,.1f lb
                          Baggage:           %,.1f lb
                          Fuel:              %.1f US gal
                          Total weight:      %,.1f lb
                          Centre of gravity: %.2f in
                          Status:            %s""",
                loadSheetId, flightDate, tailNumber, pilotName, emptyWeight, emptyArm, frontSeatWeight,
                rearSeatWeight, baggageWeight, fuelLoaded, totalWeight, centreOfGravity, loadStatus);
    }
}
