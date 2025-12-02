/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/WebServices/GenericResource.java to edit this template
 */
package osrmAPI;

import com.fasterxml.jackson.core.JsonProcessingException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PUT;
import java.net.URI;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

/**
 * REST Web Service
 *
 * @author young
 */
@Path("distance")
public class DistanceOperations {

            @Context
            private UriInfo context;

            private static final String url = "http://router.project-osrm.org/table/v1/driving/";
            private static final String exampleLocations = "-1.1495849512613476,52.95643779906744;-1.182803968579901,52.91243769174898";
            // Declare object mapper
            private static final ObjectMapper mapper = new ObjectMapper();

            private static final HttpClient client = HttpClient.newHttpClient();

            // You must have a No-Arguments consructor. Otherwise, your web service will throw an error. 
            public DistanceOperations() {
            }

    /**
     * Retrieves representation of an instance of osrmAPI.DistanceOperations
     *
     * @param x
     * @param y
     * @return an instance of java.lang.String
     * @throws com.fasterxml.jackson.core.JsonProcessingException
     *
     */
    @GET
    @Produces(javax.ws.rs.core.MediaType.APPLICATION_JSON)
    // the user request shoud be in this format
    // MUST FOLLOW OSRM API's lon,lat format
    // http://localhost:8080/Orchestrator/webresources/distance?loc1=inputlocation&loc2=inputlocation

    public String getJson(@QueryParam("loc1") String x, @QueryParam("loc2") String y) throws JsonProcessingException {
        String message = "";

        try {

            // Build URI using URIBuilder class.
            URI uri = new URI(url + x + ";" + y + "?sources=0&destinations=1&annotations=distance");

            HttpRequest request = HttpRequest.newBuilder() // Build the request
                    .uri(uri)
                    .timeout(Duration.ofSeconds(5))// set URI
                    .GET() // set HTTP method
                    .build(); // then build
            // Send request and get response
            // Handle the exception using loggers with level SEVERE if the API could ne reached or the response could not be read.

            HttpResponse<String> response;
            response = client.send(request, HttpResponse.BodyHandlers.ofString()); // look closely at how the request is sent
            // Display the response body
            if (response.statusCode() == 200) {
                OSRMInfo distance = mapper.readValue(response.body(), OSRMInfo.class);
                message = String.valueOf(distance.getDistances()[0][0]);

            }
            //TODO: add more exceptions and messages to them
        } catch (URISyntaxException | IOException | InterruptedException ex) {
            Logger.getLogger(DistanceOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return mapper.writeValueAsString(message);
        //return "The distance to a requested item is: " + message + " meters";

    }
}
