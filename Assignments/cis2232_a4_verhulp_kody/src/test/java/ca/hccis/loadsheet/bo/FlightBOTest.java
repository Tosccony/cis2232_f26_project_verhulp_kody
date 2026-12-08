package ca.hccis.loadsheet.bo;

import ca.hccis.loadsheet.entity.Flight;
import ca.hccis.loadsheet.entity.FlightDetails;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests turning the json from the two flight apis into objects. The json is saved here, so the
 * tests don't need the internet.
 *
 * @author Kody Verhulp
 * @since 20261207
 */
public class FlightBOTest {

    @Test
    public void flightsAreReadClosestFirst() {
        List<Flight> flights = FlightBO.parseFlights("""
                {"now": 1796695584.001, "aircraft": [
                  {"hex":"76cdc3","flight":"SIA25   ","r":"9V-SNC","desc":"BOEING 777-300ER","alt_baro":33000,"gs":617.1,"dst":243.236},
                  {"hex":"c06a76","flight":"TSC680  ","r":"C-GOIF","desc":"AIRBUS A-321neo","alt_baro":33025,"gs":543.2,"dst":200.158}
                ]}""");

        assertEquals(List.of("TSC680", "SIA25"), flights.stream().map(Flight::callsign).toList());
        assertEquals("AIRBUS A-321neo", flights.get(0).planeText());
        assertEquals("33,025 ft", flights.get(0).altitudeText());
        assertEquals("200 nm", flights.get(0).distanceText());
    }

    @Test
    public void missingAttributesAreUnknown() {
        Flight flight = FlightBO.parseFlights("{\"ac\":[{\"hex\":\"c06a76\",\"alt_baro\":\"ground\"}]}").get(0);

        assertEquals("On the ground", flight.altitudeText());
        assertEquals("Unknown", flight.callsignText());
        assertEquals("Unknown", flight.speedText());
        assertTrue(flight.toString().contains("Owner:         Unknown"));
    }

    @Test
    public void nothingFoundIsAnEmptyList() {
        assertTrue(FlightBO.parseFlights("{\"aircraft\":[]}").isEmpty());
        assertTrue(FlightBO.parseFlights(null).isEmpty());
    }

    @Test
    public void routeIsReadFromTheNestedObjects() {
        FlightDetails details = FlightBO.parseDetails("""
                {"response":{"flightroute":{"callsign":"TSC680",
                  "airline":{"name":"Air Transat","icao":"TSC","iata":"TS","country":"Canada","callsign":"TRANSAT"},
                  "origin":{"municipality":"Montréal","icao_code":"CYUL","elevation":118},
                  "destination":{"municipality":"Lisbon","icao_code":"LPPT","elevation":374}}}}""");

        assertEquals("Air Transat", details.route().airline().name());
        assertEquals("Montréal", details.route().origin().city());
        assertEquals("Lisbon", details.route().destination().city());
        assertNull(details.aircraft());
        assertNull(FlightBO.parseDetails(null).route());
    }
}
