package com.smartcampus.resource;

import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Note: This is a sub-resource class - no @Path annotation at class level.
// It is instantiated by SensorResource's sub-resource locator method.
public class SensorReadingResource {

    // Static map: sensorId -> list of readings - thread-safe as per tutorial pattern
    static final ConcurrentHashMap<String, List<SensorReading>> readingsStore = new ConcurrentHashMap<>();

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    //retrieve all readings for a sensor
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        // Verify sensor exists
        if (!SensorResource.sensorStore.containsKey(sensorId)) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"Sensor with ID " + sensorId + " not found\"}").build();
        }
        List<SensorReading> readings = readingsStore.get(sensorId);
        if (readings == null) {
            readings = new ArrayList<>();
        }
        return Response.ok(readings).build();
    }

    // POST /api/v1/sensors/{sensorId}/readings - add a new reading for a sensor
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        // Verify sensor exists
        Sensor sensor = SensorResource.sensorStore.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"Sensor with ID " + sensorId + " not found\"}").build();
        }

        // Business rule: sensors in MAINTENANCE status cannot accept new readings
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor " + sensorId + " is currently under MAINTENANCE and cannot accept new readings.");
        }

        // Assign a unique ID and capture current timestamp if not provided
        reading.setId(UUID.randomUUID().toString());
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Store the reading
        readingsStore.putIfAbsent(sensorId, new ArrayList<>());
        readingsStore.get(sensorId).add(reading);

        // Side effect: update parent sensor's currentValue for data consistency
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
