/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package osrmAPI;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * @author young
 */
public class DistanceOperations {

    private static final String OSRM_URL = "http://router.project-osrm.org/table/v1/driving/";

    // Declare object mapper
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final HttpClient client = HttpClient.newHttpClient();

    public static double distanceToItem(double userLon, double userLat, double itemLon, double itemLat) throws Exception {

        String coordinates = userLon + "," + userLat + ";" + itemLon + "," + itemLat;
        String uriString = OSRM_URL + coordinates + "?sources=0&destinations=1&annotations=distance";

        HttpRequest request = HttpRequest.newBuilder() // Build the request
                .uri(new URI(uriString))
                .timeout(Duration.ofSeconds(5))// set URI
                .GET() // set HTTP method
                .build(); // then build

        HttpResponse<String> response;
        response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            OSRM distance = mapper.readValue(response.body(), OSRM.class);
            if (distance.getDistances() != null && distance.getDistances().length > 0) {
                return distance.getDistances()[0][0];

            }
        }
        throw new Exception("OSRM calculation failed. Status: " + response.statusCode());
    }
}
