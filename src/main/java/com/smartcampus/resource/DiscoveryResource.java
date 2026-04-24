package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    //returning a JSON object contain metadata
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getApiInfo() {
        Map<String, Object> info = new HashMap<>();
        // This should return a JSON object
        //providing essential API metadata: versioning info, administrative contact details
        info.put("name", "Smart Campus Sensor & Room Management API");
        info.put("version", "v1");
        info.put("description", "A RESTful API to manage campus Rooms and Sensors.");
        info.put("contact", "admin@smartcampus.university.ac.uk");

        //map of primary resource collections (e.g., ”rooms”-> ”/api/v1/rooms”)
        Map<String, String> links = new HashMap<>();
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        info.put("resources", links);

        return Response.ok(info).build();
    }
}
