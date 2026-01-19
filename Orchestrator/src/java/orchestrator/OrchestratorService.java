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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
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

    private static final CosmosClient client = new CosmosClientBuilder()
            .endpoint(ENDPOINT)
            .key(KEY)
            .consistencyLevel(ConsistencyLevel.EVENTUAL)
            .buildClient();

    private static final CosmosContainer container = client.getDatabase(DATABASE_NAME).getContainer(ITEM_CONTAINER);
    private static final CosmosContainer container2 = client.getDatabase(DATABASE_NAME).getContainer(REQUEST_CONTAINER);

    @GET
    @Path("/items")
    @Produces(MediaType.APPLICATION_JSON)
    public Response searchItems(@QueryParam("location") String location) {
        try {
            List<Item> results = new ArrayList<>();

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
            return Response.ok(results).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error searching items: " + e.getMessage()).build();
        }

    }

    @GET
    @Path("/items/{itemId}/distance")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getItemWithDistance(@PathParam("itemId") String itemId, @QueryParam("lon") Double userLon, @QueryParam("lat") Double userLat) throws Exception {
        try {
            CosmosItemResponse<Item> response = container.readItem(itemId, new PartitionKey(itemId), Item.class);
            Item item = response.getItem();

            if (userLon != null && userLat != null) {
                double dist = DistanceOperations.distanceToItem(userLon, userLat, item.getLongitude(), item.getLatitude());
                item.setDistance(dist);
            }

            return Response.ok(item).build();
        } catch (CosmosException e) {
            if (e.getStatusCode() == 404) {
                return Response.status(404).entity("Item not found").build();
            }
            return Response.status(500).entity("Azure Error: " + e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(500).entity("Internal Error: " + e.getMessage()).build();
        }

    }

    @POST
    @Path("/requests")
    public Response createRequest(@QueryParam("itemId") String itemId) {
        try {

            Request newRequest = new Request(itemId);

            // Save to 'Requests' container
            container2.upsertItem(newRequest);

            return Response.ok("Success: Request created for " + itemId).build();
        } catch (Exception e) {
            return Response.status(500).entity("Error creating request: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("/requests/{id}/cancel")
    @Produces(MediaType.APPLICATION_JSON)
    public Response cancelRequest(@PathParam("id") String itemId) {
        try {
            Request request = container2.readItem(itemId, new PartitionKey(itemId), Request.class).getItem();

            request.setStatus("cancelled");

            container2.replaceItem(request, itemId, new PartitionKey(itemId), new CosmosItemRequestOptions());

            return Response.ok("Success: Request cancelled for  " + itemId).build();
        } catch (CosmosException e) {
            if (e.getStatusCode() == 404) {
                return Response.status(404).entity("Error: No request found for item " + itemId).build();
            }
            return Response.status(500).entity("Azure Error: " + e.getMessage()).build();
        } catch (Exception e) {
            return Response.status(500).entity("Internal Error: " + e.getMessage()).build();
        }
    }
}

//curl -X GET "http://localhost:8080/Orchestrator/webresources/orchestrator/items"
//curl -X GET "http://localhost:8080/Orchestrator/webresources/orchestrator/items?location=London"
//curl -X GET "http://localhost:8080/Orchestrator/webresources/orchestrator/items/i00001/distance?lon=-0.12&lat=51.50"
//curl -X POST "http://localhost:8080/Orchestrator/webresources/orchestrator/requests?itemId=i00001"
//curl -X PUT "http://localhost:8080/Orchestrator/webresources/orchestrator/requests/i00001/cancel"
