package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Path("/sensors")
public class SensorResource {

    // Static ConcurrentHashMap for thread-safe in-memory storage - same pattern as tutorials
    static final ConcurrentHashMap<String, Sensor> sensorStore = new ConcurrentHashMap<>();

    // Static initializer block to seed initial data dummy data for testing purposes
    static {
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 21.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 400.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LEC-201");

        sensorStore.put(s1.getId(), s1);
        sensorStore.put(s2.getId(), s2);
        sensorStore.put(s3.getId(), s3);

        // Register sensor IDs in their respective rooms
        Room lib301 = Room_resource.roomStore.get("LIB-301");
        if (lib301 != null) lib301.getSensorIds().add("TEMP-001");

        Room lab101 = Room_resource.roomStore.get("LAB-101");
        if (lab101 != null) lab101.getSensorIds().add("CO2-001");

        Room lec201 = Room_resource.roomStore.get("LEC-201");
        if (lec201 != null) lec201.getSensorIds().add("OCC-001");
    }

    //return all sensors, with optional ?type= filter
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Sensor> getAllSensors(@QueryParam("type") String type) {
        List<Sensor> result = new ArrayList<>(sensorStore.values());

        // If the 'type' query parameter is provided, filter the list
        if (type != null && !type.isEmpty()) {
            List<Sensor> filtered = new ArrayList<>();
            for (Sensor sensor : result) {
                if (sensor.getType().equalsIgnoreCase(type)) {
                    filtered.add(sensor);
                }
            }
            return filtered;
        }
        return result;
    }

    // return a specific sensor based on sensorID
    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorStore.get(sensorId);
        if (sensor != null) {
            return Response.ok(sensor).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"Sensor with ID " + sensorId + " not found\"}").build();
        }
    }

    // create a new sensor with room existence validation
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getType() == null || sensor.getRoomId() == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error: Sensor id, type, and roomId are required\"}").build();
        }
        // Validate that the referenced room actually exists
        if (!Room_resource.roomStore.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Room with ID '" + sensor.getRoomId() + "' does not exist. Cannot register sensor.");
        }
        if (sensor.getStatus() == null) {
            sensor.setStatus("ACTIVE");
        }

        sensorStore.put(sensor.getId(), sensor);

        // Add sensorId to the room's sensorIds list
        Room room = Room_resource.roomStore.get(sensor.getRoomId());
        room.getSensorIds().add(sensor.getId());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    // delete a sensor
    @DELETE
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensorStore.get(sensorId);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \" Sensor with ID " + sensorId + " not found \"}")
                    .build();
        }

        // Remove from room's sensorIds list
        Room room = Room_resource.roomStore.get(sensor.getRoomId());
        if (room != null) {
            room.getSensorIds().remove(sensorId);
        }

        sensorStore.remove(sensorId);
        return Response.noContent().build();
    }

    // Sub-resource locator for sensor readings - delegates to SensorReadingResource
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
