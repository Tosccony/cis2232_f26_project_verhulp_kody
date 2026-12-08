package ca.hccis.loadsheet.entity;

import com.google.gson.annotations.SerializedName;

/**
 * One plane in the air right now, from the adsb.fi api. @SerializedName is the api's name for the
 * attribute. Any of them can be missing (null) apart from hex, so the ...Text methods, used by both
 * the pages and the console, show "Unknown" for those.
 *
 * @param hex          the plane's unique transponder code, used to look up its details
 * @param altitude     feet above sea level, or the word "ground"
 * @param groundSpeed  knots
 * @param heading      degrees (0 is north)
 * @param verticalRate feet per minute: positive when climbing, negative when descending
 * @param distance     nautical miles from the airport searched (missing when one plane is looked up)
 * @author Kody Verhulp
 * @since 20261207
 */
public record Flight(
        String hex,
        @SerializedName("flight") String callsign,
        @SerializedName("r") String registration,
        @SerializedName("t") String typeCode,
        @SerializedName("desc") String description,
        @SerializedName("ownOp") String owner,
        String year,
        @SerializedName("alt_baro") String altitude,
        @SerializedName("gs") Double groundSpeed,
        @SerializedName("track") Double heading,
        @SerializedName("baro_rate") Double verticalRate,
        String squawk,
        @SerializedName("lat") Double latitude,
        @SerializedName("lon") Double longitude,
        @SerializedName("dst") Double distance) {

    /** The api pads the callsign with spaces, e.g. "TSC680  ". */
    public Flight {
        callsign = callsign == null ? "" : callsign.trim();
    }

    public String callsignText() {
        return textOrUnknown(callsign);
    }

    public String planeText() {
        return textOrUnknown(description == null ? typeCode : description);
    }

    public String registrationText() {
        return textOrUnknown(registration);
    }

    public String ownerText() {
        return textOrUnknown(owner);
    }

    public String altitudeText() {
        if ("ground".equals(altitude)) {
            return "On the ground";
        }
        return altitude == null ? "Unknown" : number(Double.valueOf(altitude), "ft");
    }

    public String speedText() {
        return number(groundSpeed, "kt");
    }

    public String headingText() {
        return number(heading, "degrees");
    }

    public String verticalRateText() {
        return number(verticalRate, "ft/min");
    }

    public String distanceText() {
        return number(distance, "nm");
    }

    public String positionText() {
        return latitude == null || longitude == null ? "Unknown" : String.format("%.4f, %.4f", latitude, longitude);
    }

    static String textOrUnknown(String value) {
        return value == null || value.isBlank() ? "Unknown" : value;
    }

    static String number(Double value, String unit) {
        return value == null ? "Unknown" : String.format("%,.0f %s", value, unit);
    }

    /**
     * Every attribute on its own labelled line, for the console.
     */
    @Override
    public String toString() {
        return "Flight " + callsignText()
                + "\n  Plane:         " + planeText()
                + "\n  Type code:     " + textOrUnknown(typeCode)
                + "\n  Registration:  " + registrationText()
                + "\n  Owner:         " + ownerText()
                + "\n  Year built:    " + textOrUnknown(year)
                + "\n  Altitude:      " + altitudeText()
                + "\n  Ground speed:  " + speedText()
                + "\n  Heading:       " + headingText()
                + "\n  Vertical rate: " + verticalRateText()
                + "\n  Squawk code:   " + textOrUnknown(squawk)
                + "\n  Position:      " + positionText()
                + (distance == null ? "" : "\n  Distance:      " + distanceText())
                + "\n  Hex code:      " + hex;
    }
}
