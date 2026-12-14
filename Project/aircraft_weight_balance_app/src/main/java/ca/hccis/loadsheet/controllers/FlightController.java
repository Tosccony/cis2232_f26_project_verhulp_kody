package ca.hccis.loadsheet.controllers;

import ca.hccis.loadsheet.bo.FlightBO;
import ca.hccis.loadsheet.entity.Flight;
import ca.hccis.loadsheet.entity.FlightDetails;
import ca.hccis.loadsheet.entity.SearchAirport;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the Live Flights pages (Assignment 4), which show data from two apis. Everything
 * shown on a page is also displayed to the console.
 *
 * @author Kody Verhulp
 * @since 20261207
 */
@Controller
@RequestMapping("/flights")
public class FlightController {

    private static final Logger logger = LoggerFactory.getLogger(FlightController.class);
    private static final int DEFAULT_DISTANCE = 100;
    private static final int MAX_DISTANCE = 250;

    /**
     * Send the user to the search form.
     *
     * @param model holds the airports for the drop-down and the default distance
     * @return view for live flights
     * @author Kody Verhulp
     * @since 20261207
     */
    @GetMapping("")
    public String home(Model model) {
        addSearch(model, SearchAirport.CYYG, DEFAULT_DISTANCE);
        return "flights/list";
    }

    /**
     * Call the api for the planes near an airport, and show them under the search form.
     *
     * @param model    holds the search, the planes found, or the message when the api can't be reached
     * @param airport  airport to search around
     * @param distance how far to search, in nautical miles
     * @return view for live flights
     * @author Kody Verhulp
     * @since 20261207
     */
    @GetMapping("/search")
    public String search(Model model, @RequestParam SearchAirport airport,
                         @RequestParam(defaultValue = "" + DEFAULT_DISTANCE) int distance) {
        distance = Math.clamp(distance, 1, MAX_DISTANCE);
        addSearch(model, airport, distance);
        try {
            List<Flight> flights = FlightBO.findNearby(airport, distance);
            System.out.println("\n" + flights.size() + " flights within " + distance + " nm of " + airport.getCity());
            flights.forEach(flight -> System.out.println("\n" + flight));
            model.addAttribute("flights", flights);
            model.addAttribute("flightsJson", FlightBO.toJson(flights));
        } catch (IOException | JsonParseException e) {
            logger.error("Live flights search failed", e);
            model.addAttribute("messageError", "The live flights service isn't answering. Please try again in a minute.");
        }
        return "flights/list";
    }

    /**
     * The planes near an airport as json. The map on the page asks for this every few seconds so it can
     * move the planes; only the number of flights goes to the console.
     *
     * @param airport  airport to search around
     * @param distance how far to search, in nautical miles
     * @return the planes as json, or 502 Bad Gateway when the api can't be reached
     * @author Kody Verhulp
     * @since 20261207
     */
    @GetMapping(value = "/data", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public String data(@RequestParam SearchAirport airport, @RequestParam int distance) {
        try {
            List<Flight> flights = FlightBO.findNearby(airport, Math.clamp(distance, 1, MAX_DISTANCE));
            System.out.println("Map updated: " + flights.size() + " flights near " + airport.getCity());
            return FlightBO.toJson(flights);
        } catch (IOException | JsonParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The live flights service isn't answering", e);
        }
    }

    /**
     * Call both apis for one plane: where it is now, then its owner, photo and route.
     *
     * @param model holds the plane, its owner, photo and route, or the message when the api can't be reached
     * @param hex   the plane's hex code, from the search results
     * @return view for the flight's details
     * @author Kody Verhulp
     * @since 20261207
     */
    @GetMapping("/{hex:[0-9a-fA-F]{6}}")
    public String details(Model model, @PathVariable String hex) {
        try {
            Flight flight = FlightBO.findOne(hex);
            System.out.println("\n" + (flight == null ? hex + " isn't in the air any more" : flight));
            model.addAttribute("flight", flight);

            FlightDetails details = FlightBO.findDetails(hex, flight == null ? "" : flight.callsign());
            System.out.println(details.aircraft() == null ? "Aircraft: not on file" : details.aircraft());
            System.out.println(details.route() == null ? "Route: not on file" : details.route());
            model.addAttribute("details", details);
        } catch (IOException | JsonParseException e) {
            logger.error("Flight details failed", e);
            model.addAttribute("messageError", "Some of this flight's details couldn't be loaded. Please try again in a minute.");
        }
        return "flights/details";
    }

    private void addSearch(Model model, SearchAirport airport, int distance) {
        model.addAttribute("airports", SearchAirport.values());
        model.addAttribute("distances", List.of(25, 50, 100, 250));
        model.addAttribute("airport", airport);
        model.addAttribute("distance", distance);
    }
}
