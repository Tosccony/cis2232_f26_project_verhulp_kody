package ca.hccis.loadsheet.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Network functionality: calls an api on the internet and gives back its json.
 *
 * @author Kody Verhulp
 * @since 20261207
 */
public class CisUtilityNetwork {

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Send a GET request to an api.
     *
     * @param url address of the api, including any parameters
     * @return the json, or null when the api has nothing on file (404 Not Found)
     * @throws IOException if the api can't be reached, or answers with any other error
     * @author Kody Verhulp
     * @since 20261207
     */
    public static String connectToApi(String url) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("GET " + url + " -> " + response.statusCode());
            return switch (response.statusCode()) {
                case 200 -> response.body();
                case 404 -> null;
                default -> throw new IOException("Response code " + response.statusCode() + " from " + url);
            };
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while calling " + url, e);
        }
    }
}
