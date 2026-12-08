package ca.hccis.loadsheet.entity;

import com.google.gson.annotations.SerializedName;

import static ca.hccis.loadsheet.entity.Flight.number;
import static ca.hccis.loadsheet.entity.Flight.textOrUnknown;

/**
 * The details of one plane, from the adsbdb.com api. The records match the json, which has objects
 * inside objects: a flight route has an airline and two airports (origin and destination).
 *
 * @param aircraft the plane itself, or null when the api doesn't have it
 * @param route    where the flight goes, or null when the api doesn't have it
 * @author Kody Verhulp
 * @since 20261207
 */
public record FlightDetails(Aircraft aircraft, @SerializedName("flightroute") Route route) {

    public record Aircraft(
            String manufacturer,
            String type,
            @SerializedName("icao_type") String typeCode,
            String registration,
            @SerializedName("registered_owner") String owner,
            @SerializedName("registered_owner_country_name") String ownerCountry,
            @SerializedName("url_photo") String photo,
            @SerializedName("url_photo_thumbnail") String photoThumbnail) {

        public String planeText() {
            return textOrUnknown(manufacturer) + " " + textOrUnknown(type);
        }

        public String ownerText() {
            return textOrUnknown(owner) + " (" + textOrUnknown(ownerCountry) + ")";
        }

        @Override
        public String toString() {
            return "Aircraft"
                    + "\n  Plane:         " + planeText()
                    + "\n  Type code:     " + textOrUnknown(typeCode)
                    + "\n  Registration:  " + textOrUnknown(registration)
                    + "\n  Owner:         " + ownerText()
                    + "\n  Photo:         " + textOrUnknown(photo);
        }
    }

    public record Route(
            String callsign,
            Airline airline,
            Airport origin,
            Airport destination) {

        @Override
        public String toString() {
            return "Route for " + callsign
                    + "\n" + (airline == null ? "Airline: Unknown" : airline)
                    + "\nFrom " + origin
                    + "\nTo " + destination;
        }
    }

    public record Airline(String name, String icao, String iata, String country, String callsign) {

        @Override
        public String toString() {
            return "Airline"
                    + "\n  Name:          " + textOrUnknown(name)
                    + "\n  Country:       " + textOrUnknown(country)
                    + "\n  Codes:         " + textOrUnknown(icao) + " / " + textOrUnknown(iata)
                    + "\n  Radio name:    " + textOrUnknown(callsign);
        }
    }

    public record Airport(
            String name,
            @SerializedName("municipality") String city,
            @SerializedName("country_name") String country,
            @SerializedName("icao_code") String icao,
            @SerializedName("iata_code") String iata,
            Double elevation,
            Double latitude,
            Double longitude) {

        public String elevationText() {
            return number(elevation, "ft");
        }

        @Override
        public String toString() {
            return "airport"
                    + "\n  Name:          " + textOrUnknown(name)
                    + "\n  City:          " + textOrUnknown(city)
                    + "\n  Country:       " + textOrUnknown(country)
                    + "\n  Codes:         " + textOrUnknown(icao) + " / " + textOrUnknown(iata)
                    + "\n  Elevation:     " + elevationText()
                    + "\n  Position:      " + latitude + ", " + longitude;
        }
    }
}
