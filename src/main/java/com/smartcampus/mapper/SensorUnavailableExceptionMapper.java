package com.smartcampus.mapper;

import com.smartcampus.exception.SensorUnavailableException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;

@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {

    //Part 5 - 2) State Constraint

    @Override
    public Response toResponse(SensorUnavailableException exception) {
        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("status", "403 Forbidden");
        errorBody.put("error", "Sensor Unavailable");
        errorBody.put("message", exception.getMessage());

        // HTTP 403 Forbidden - the sensor is in MAINTENANCE status and physically
        // disconnected, so posting a new reading is not permitted
        return Response.status(Response.Status.FORBIDDEN).type(MediaType.APPLICATION_JSON).entity(errorBody).build();
    }
}
