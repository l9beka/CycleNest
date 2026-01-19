/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package orchestrator;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.azure.cosmos.*;
import com.azure.cosmos.models.*;
import com.azure.cosmos.util.CosmosPagedIterable;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.ws.rs.PathParam;
import osrmAPI.DistanceOperations;

/**
 *
 * @author young
 */
@Path("/orchestrator")
public class OrchestratorService {

    private static final String ENDPOINT = "https://bekafreedb.documents.azure.com:443/";
    private static final String KEY = "3gBTlYFlOsssce6YMirve2EWhzraorNjm3PLfv9hePOHpoT5kCSEm0MuSLS9bHKYOJeYt1nCqxSuACDbHBaTpg==";
    private static final String DATABASE_NAME = "coursework";
    private static final String ITEM_CONTAINER = "Items";
    private static final String REQUEST_CONTAINER = "Requests";

    @GET
    @Path("/items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchItems(@QueryParam("location") String location) {
        List<Item> results = new ArrayList<>();
        try (CosmosClient client = new CosmosClientBuilder()
                .endpoint(ENDPOINT)
                .key(KEY)
                .consistencyLevel(ConsistencyLevel.EVENTUAL)
                .buildClient()) {

            CosmosContainer container = client.getDatabase(DATABASE_NAME).getContainer(ITEM_CONTAINER);

            String sql;
            SqlQuerySpec querySpec;

            if (location != null && !location.isEmpty()) {
                sql = "SELECT * FROM c WHERE c.location = @location";
                querySpec = new SqlQuerySpec(sql, Arrays.asList(new SqlParameter("@location", location)));
            } else {
                sql = "SELECT * FROM c";
                querySpec = new SqlQuerySpec(sql);
            }

            CosmosPagedIterable<Item> items = container.queryItems(querySpec, new CosmosQueryRequestOptions(), Item.class);
            items.forEach(results::add);

        } catch (Exception e) {
            return Response.status(500).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }

        return Response.ok(results).build();

    }

    @GET
    @Path("/items/{itemId}/distance")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItemWithDistance(@PathParam("itemId") String itemId, @QueryParam("lon") Double userLon, @QueryParam("lat") Double userLat) {
        try (CosmosClient client = new CosmosClientBuilder()
                .endpoint(ENDPOINT)
                .key(KEY)
                .consistencyLevel(ConsistencyLevel.EVENTUAL)
                .buildClient()) {

            CosmosContainer container = client.getDatabase(DATABASE_NAME).getContainer(ITEM_CONTAINER);
            CosmosItemResponse<Item> response = container.readItem(itemId, new PartitionKey(itemId), Item.class);
            Item item = response.getItem();

            if (userLon != null && userLat != null) {
                double dist = DistanceOperations.distanceToItem(userLon, userLat, item.getLongitude(), item.getLatitude());
                item.setDistance(dist);
            }

            return Response.ok(item).build();
        } catch (CosmosException e) {
            if (e.getStatusCode() == 404) {
                return Response.status(404).entity("{\"error\": \"Item not found\"}").build();
            }
            return Response.status(500).entity("{\"error\": \"Azure Error\"}").build();
        } catch (Exception e) {
            return Response.status(500).entity("{\"error\": \"Distance calculation failed: " + e.getMessage() + "\"}").build();
        }

    }

//    @GET
//    @Path("/ping")
//    @Produces("text/plain")
//    public String ping() {
//        return "Pong! Server is running.";
//    }

}
