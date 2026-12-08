package ca.hccis.loadsheet.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One weight and balance load sheet for a single flight (a row of the load_sheet table).
 * A JPA entity for the crud pages, the REST services and GraphQL, and the same class the jdbc report
 * reads into. The columns have the same names as the fields. totalWeight, centreOfGravity and
 * loadStatus are calculated (LoadSheetBO), so they have no validation. The @Schema notes are for
 * Swagger: an example value for each entry, and the calculated fields marked read only. The JSON
 * lists the fields in the same order as the table.
 *
 * @author Kody Verhulp
 * @since 20261030
 */
@Entity
@Table(name = "load_sheet")
@JsonPropertyOrder({"loadSheetId", "flightDate", "tailNumber", "pilotName", "emptyWeight", "emptyArm",
        "frontSeatWeight", "rearSeatWeight", "baggageWeight", "fuelLoaded", "totalWeight", "centreOfGravity",
        "loadStatus"})
public class LoadSheet {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Set by the database")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int loadSheetId;

    @NotBlank(message = "is required")
    @Pattern(regexp = "^$|\\d{4}-\\d{2}-\\d{2}", message = "must be a date in the form yyyy-MM-dd")
    @Schema(example = "2026-09-01", description = "Date of the flight (yyyy-MM-dd); not in the future")
    private String flightDate;

    @NotBlank(message = "is required")
    @Size(max = 10, message = "can be at most 10 characters")
    @Schema(example = "CGKDV", description = "Aircraft registration")
    private String tailNumber;

    @NotBlank(message = "is required")
    @Size(max = 100, message = "can be at most 100 characters")
    @Schema(example = "Alex Martin", description = "Pilot in command")
    private String pilotName;

    @NotNull(message = "is required")
    @Positive(message = "must be greater than 0")
    @Schema(example = "1680", description = "Empty weight in lb")
    private Double emptyWeight;

    @NotNull(message = "is required")
    @Positive(message = "must be greater than 0")
    @Schema(example = "39.1", description = "Empty CG arm in inches aft of the datum")
    private Double emptyArm;

    @NotNull(message = "is required")
    @PositiveOrZero(message = "can not be negative")
    @Schema(example = "340", description = "Pilot and front passenger in lb")
    private Double frontSeatWeight;

    @NotNull(message = "is required")
    @PositiveOrZero(message = "can not be negative")
    @Schema(example = "190", description = "Rear passengers in lb")
    private Double rearSeatWeight = 0.0;

    @NotNull(message = "is required")
    @PositiveOrZero(message = "can not be negative")
    @Schema(example = "45", description = "Baggage in lb")
    private Double baggageWeight = 0.0;

    @NotNull(message = "is required")
    @PositiveOrZero(message = "can not be negative")
    @Schema(example = "40", description = "Usable fuel in US gallons")
    private Double fuelLoaded;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Calculated: loaded weight in lb")
    private double totalWeight;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Calculated: loaded CG in inches aft of the datum")
    private double centreOfGravity;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Calculated: PASS or FAIL against the Cessna 172S limits")
    private String loadStatus;

    public int getLoadSheetId() {
        return loadSheetId;
    }

    public void setLoadSheetId(int loadSheetId) {
        this.loadSheetId = loadSheetId;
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

    public double getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(double totalWeight) {
        this.totalWeight = totalWeight;
    }

    public double getCentreOfGravity() {
        return centreOfGravity;
    }

    public void setCentreOfGravity(double centreOfGravity) {
        this.centreOfGravity = centreOfGravity;
    }

    public String getLoadStatus() {
        return loadStatus;
    }

    public void setLoadStatus(String loadStatus) {
        this.loadStatus = loadStatus;
    }

    /**
     * One labelled line per load sheet. Used when the report is written to a file.
     *
     * @return the load sheet as one readable line
     * @author Kody Verhulp
     * @since 20261030
     */
    @Override
    public String toString() {
        return String.format("Flight date: %s | Tail number: %s | Pilot: %s | Front seats: %.1f lb | Rear seats: %.1f lb"
                        + " | Baggage: %.1f lb | Fuel: %.1f US gal | Total weight: %.1f lb | CG: %.2f in | Status: %s",
                flightDate, tailNumber, pilotName, frontSeatWeight, rearSeatWeight,
                baggageWeight, fuelLoaded, totalWeight, centreOfGravity, loadStatus);
    }
}
