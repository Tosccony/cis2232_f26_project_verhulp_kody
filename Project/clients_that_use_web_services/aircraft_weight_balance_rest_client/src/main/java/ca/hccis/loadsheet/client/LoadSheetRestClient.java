package ca.hccis.loadsheet.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Scanner;

/**
 * Console app to test the load sheet REST services of the Aircraft Weight and Balance app: view all,
 * view one, add, update and delete. Every call prints the method, the url and the http response code,
 * and the service's messages are shown when it refuses a request (400 Bad Request, 404 Not Found).
 * <p>
 * Start the web app first. The url can be changed with a program argument, e.g.
 * http://localhost:8081/api/LoadSheetService/v1/loadSheets
 *
 * @author Kody Verhulp
 * @since 20261204
 */
public class LoadSheetRestClient {

    private static final String DEFAULT_URL = "http://localhost:8080/api/LoadSheetService/v1/loadSheets";
    private static final String MENU = """

            Load Sheet REST Client
            V) View all load sheets
            O) View one load sheet
            A) Add a load sheet
            U) Update a load sheet
            D) Delete a load sheet
            X) Exit""";

    private static final Scanner input = new Scanner(System.in);
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();
    private static String serviceUrl = DEFAULT_URL;

    public static void main(String[] args) {
        if (args.length > 0) {
            serviceUrl = args[0];
        }
        System.out.println("Calling the load sheet REST service at " + serviceUrl);
        String choice;
        do {
            System.out.println(MENU);
            choice = ask("Choice").toUpperCase();
            switch (choice) {
                case "V" -> viewAll();
                case "O" -> viewOne();
                case "A" -> add();
                case "U" -> update();
                case "D" -> delete();
                case "X" -> System.out.println("Goodbye");
                default -> System.out.println("Please choose V, O, A, U, D or X.");
            }
        } while (!choice.equals("X"));
    }

    /**
     * GET all: show the load sheets as a table, one per line.
     *
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void viewAll() {
        HttpResponse<String> response = send("GET", serviceUrl, null);
        if (response == null) {
            return;
        }
        if (response.statusCode() == 200) {
            LoadSheet[] loadSheets = gson.fromJson(response.body(), LoadSheet[].class);
            System.out.println(LoadSheet.rowHeading());
            for (LoadSheet loadSheet : loadSheets) {
                System.out.println(loadSheet.toRow());
            }
            System.out.println(loadSheets.length + " load sheet(s)");
        } else if (response.statusCode() == 204) {
            System.out.println("There are no load sheets.");
        } else {
            showProblem(response);
        }
    }

    /**
     * GET one: show every field of the load sheet the user picks.
     *
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void viewOne() {
        LoadSheet loadSheet = get(askId());
        if (loadSheet != null) {
            System.out.println(loadSheet);
        }
    }

    /**
     * POST: the user types the entries and the service adds the load sheet. On 201 the saved load
     * sheet comes back with its id and the calculated total weight, CG and status.
     *
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void add() {
        LoadSheet loadSheet = new LoadSheet();
        System.out.println("Enter the load sheet (leave an entry blank to see the service's message):");
        enterDetails(loadSheet);
        HttpResponse<String> response = send("POST", serviceUrl, gson.toJson(loadSheet));
        if (response == null) {
            return;
        }
        if (response.statusCode() == 201) {
            System.out.println("Added at " + response.headers().firstValue("Location").orElse(""));
            System.out.println(gson.fromJson(response.body(), LoadSheet.class));
        } else {
            showProblem(response);
        }
    }

    /**
     * PUT: show the current load sheet, let the user change any entry (Enter keeps it), and send it
     * back. The service recalculates total weight, CG and status.
     *
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void update() {
        int id = askId();
        LoadSheet loadSheet = get(id);
        if (loadSheet == null) {
            return;
        }
        System.out.println(loadSheet);
        System.out.println("Type a new value, or press Enter to keep the one in [brackets]:");
        enterDetails(loadSheet);
        HttpResponse<String> response = send("PUT", serviceUrl + "/" + id, gson.toJson(loadSheet));
        if (response == null) {
            return;
        }
        if (response.statusCode() == 200) {
            System.out.println("Updated");
            System.out.println(gson.fromJson(response.body(), LoadSheet.class));
        } else {
            showProblem(response);
        }
    }

    /**
     * DELETE the load sheet the user picks.
     *
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void delete() {
        int id = askId();
        HttpResponse<String> response = send("DELETE", serviceUrl + "/" + id, null);
        if (response == null) {
            return;
        }
        if (response.statusCode() == 200) {
            System.out.println("Load sheet " + id + " deleted.");
        } else {
            showProblem(response);
        }
    }

    /**
     * GET one load sheet.
     *
     * @param id the load sheet id
     * @return the load sheet, or null (with the service's message shown) if it couldn't be read
     * @author Kody Verhulp
     * @since 20261204
     */
    private static LoadSheet get(int id) {
        HttpResponse<String> response = send("GET", serviceUrl + "/" + id, null);
        if (response == null) {
            return null;
        }
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), LoadSheet.class);
        }
        showProblem(response);
        return null;
    }

    /**
     * Ask for each entry. The current value, if there is one, is kept when the user presses Enter.
     *
     * @param loadSheet the load sheet to fill in
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void enterDetails(LoadSheet loadSheet) {
        loadSheet.setFlightDate(askText("Flight date (yyyy-MM-dd)", loadSheet.getFlightDate()));
        loadSheet.setTailNumber(askText("Tail number", loadSheet.getTailNumber()));
        loadSheet.setPilotName(askText("Pilot name", loadSheet.getPilotName()));
        loadSheet.setEmptyWeight(askNumber("Empty weight (lb)", loadSheet.getEmptyWeight()));
        loadSheet.setEmptyArm(askNumber("Empty arm (in)", loadSheet.getEmptyArm()));
        loadSheet.setFrontSeatWeight(askNumber("Front seat weight (lb)", loadSheet.getFrontSeatWeight()));
        loadSheet.setRearSeatWeight(askNumber("Rear seat weight (lb)", loadSheet.getRearSeatWeight()));
        loadSheet.setBaggageWeight(askNumber("Baggage weight (lb)", loadSheet.getBaggageWeight()));
        loadSheet.setFuelLoaded(askNumber("Fuel loaded (US gal)", loadSheet.getFuelLoaded()));
    }

    /**
     * Send a request to the service and print the method, url and response code.
     *
     * @param method GET, POST, PUT or DELETE
     * @param url    the url to call
     * @param json   the body to send, or null for none
     * @return the response, or null if the service couldn't be reached
     * @author Kody Verhulp
     * @since 20261204
     */
    private static HttpResponse<String> send(String method, String url, String json) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).header("Accept", "application/json");
        if (json == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(json));
        }
        try {
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            System.out.println(method + " " + url + " -> " + response.statusCode() + " " + reason(response.statusCode()));
            return response;
        } catch (IOException e) {
            System.out.println("Could not reach " + url + ". Is the Aircraft Weight and Balance app running?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    /**
     * Show the message the service sent with a 400 or 404: the detail, then one line per field.
     *
     * @param response the response that wasn't a success
     * @author Kody Verhulp
     * @since 20261204
     */
    private static void showProblem(HttpResponse<String> response) {
        if (response.body() == null || response.body().isBlank()) {
            return;
        }
        try {
            JsonObject problem = JsonParser.parseString(response.body()).getAsJsonObject();
            if (problem.has("detail")) {
                System.out.println(problem.get("detail").getAsString());
            }
            if (problem.has("errors")) {
                for (Map.Entry<String, JsonElement> error : problem.getAsJsonObject("errors").entrySet()) {
                    System.out.println("  " + error.getKey() + ": " + error.getValue().getAsString());
                }
            }
        } catch (RuntimeException e) {
            System.out.println(response.body());
        }
    }

    /**
     * The words that go with the response codes this service uses.
     *
     * @param statusCode the http response code
     * @return e.g. "Created" for 201
     * @author Kody Verhulp
     * @since 20261204
     */
    private static String reason(int statusCode) {
        return switch (statusCode) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            default -> "";
        };
    }

    /**
     * Ask a question and return the trimmed answer. Ends the program if the input is closed.
     *
     * @param prompt the question
     * @return the answer
     * @author Kody Verhulp
     * @since 20261204
     */
    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        if (!input.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    /**
     * Ask for a load sheet id until a whole number is typed.
     *
     * @return the id
     * @author Kody Verhulp
     * @since 20261204
     */
    private static int askId() {
        while (true) {
            try {
                return Integer.parseInt(ask("Load sheet id"));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * Ask for text; Enter keeps the current value.
     *
     * @param prompt  the question
     * @param current the current value, or null
     * @return the answer, or the current value if nothing was typed
     * @author Kody Verhulp
     * @since 20261204
     */
    private static String askText(String prompt, String current) {
        String answer = ask(current == null ? prompt : prompt + " [" + current + "]");
        return answer.isEmpty() ? current : answer;
    }

    /**
     * Ask for a number until one is typed; Enter keeps the current value. Negative numbers are sent,
     * so the service's own check ("can not be negative") can be seen.
     *
     * @param prompt  the question
     * @param current the current value, or null
     * @return the number, or the current value if nothing was typed
     * @author Kody Verhulp
     * @since 20261204
     */
    private static Double askNumber(String prompt, Double current) {
        while (true) {
            String answer = ask(current == null ? prompt : prompt + " [" + current + "]");
            if (answer.isEmpty()) {
                return current;
            }
            try {
                return Double.parseDouble(answer);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
