package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.Flight;
import ca.hccis.loadsheet.entity.FlightDetails;
import ca.hccis.loadsheet.entity.SearchAirport;
import ca.hccis.loadsheet.util.CisUtilityNetwork;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

/**
 * Gets live flights from two free apis and turns their json into objects:
 * adsb.fi (the planes in the air now) and adsbdb.com (a plane's owner and photo, and a flight's route).
 *
 * @author Kody Verhulp
 * @since 20261207
 */
public class FlightBO {

    private static final String FLIGHTS_API = "https://opendata.adsb.fi/api/v2";
    private static final String DETAILS_API = "https://api.adsbdb.com/v0";
    private static final Gson gson = new Gson();

    /** The outside of the adsb.fi json: the list is "aircraft" in a search and "ac" when asking for one plane. */
    private record FlightList(@SerializedName(value = "aircraft", alternate = "ac") List<Flight> flights) {
    }

    /** The outside of the adsbdb.com json. */
    private record DetailsResponse(FlightDetails response) {
    }

    /**
     * Find the planes flying near an airport.
     *
     * @param airport  airport to search around
     * @param distance how far to search, in nautical miles (the api allows up to 250)
     * @return the planes, closest first
     * @throws IOException if the api can't be reached
     * @author Kody Verhulp
     * @since 20261207
     */
    public static List<Flight> findNearby(SearchAirport airport, int distance) throws IOException {
        return parseFlights(CisUtilityNetwork.connectToApi(FLIGHTS_API + "/lat/" + airport.getLatitude()
                + "/lon/" + airport.getLongitude() + "/dist/" + distance));
    }

    /**
     * Find one plane by its hex code.
     *
     * @param hex the plane's hex code
     * @return the plane, or null when it isn't in the air any more
     * @throws IOException if the api can't be reached
     * @author Kody Verhulp
     * @since 20261207
     */
    public static Flight findOne(String hex) throws IOException {
        List<Flight> flights = parseFlights(CisUtilityNetwork.connectToApi(FLIGHTS_API + "/hex/" + hex));
        return flights.isEmpty() ? null : flights.get(0);
    }

    /**
     * Find the owner, photo and route of a plane found by the first api. The plane and the route are two
     * calls, because asking for both at once gives nothing at all when only one of them is on file.
     *
     * @param hex      the plane's hex code
     * @param callsign its flight number, or blank if it isn't sending one
     * @return the details; either half is null when it isn't on file
     * @throws IOException if the api can't be reached
     * @author Kody Verhulp
     * @since 20261207
     */
    public static FlightDetails findDetails(String hex, String callsign) throws IOException {
        FlightDetails plane = parseDetails(CisUtilityNetwork.connectToApi(DETAILS_API + "/aircraft/" + hex));
        FlightDetails flight = callsign.isBlank() ? parseDetails(null)
                : parseDetails(CisUtilityNetwork.connectToApi(DETAILS_API + "/callsign/"
                        + URLEncoder.encode(callsign, StandardCharsets.UTF_8)));
        return new FlightDetails(plane.aircraft(), flight.route());
    }

    /**
     * Turn flights back into json, for the map on the page. Gson uses the api's names for the attributes.
     *
     * @param flights the planes
     * @return the json
     * @author Kody Verhulp
     * @since 20261207
     */
    public static String toJson(List<Flight> flights) {
        return gson.toJson(flights);
    }

    static List<Flight> parseFlights(String json) {
        FlightList list = json == null ? null : gson.fromJson(json, FlightList.class);
        if (list == null || list.flights() == null) {
            return List.of();
        }
        return list.flights().stream()
                .sorted(Comparator.comparing(Flight::distance, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    static FlightDetails parseDetails(String json) {
        return json == null ? new FlightDetails(null, null) : gson.fromJson(json, DetailsResponse.class).response();
    }
}
