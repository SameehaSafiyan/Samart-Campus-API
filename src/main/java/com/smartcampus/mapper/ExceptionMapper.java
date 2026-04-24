package com.smartcampus.mapper;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ExceptionMapper implements javax.ws.rs.ext.ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(ExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        // Logger for developer cannot seen by the client
        LOGGER.log(Level.SEVERE, "Unexpected internal server error: " + exception.getMessage(), exception);

        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("status", "500 Internal Server Error");
        errorBody.put("error", "Internal Server Error");
        errorBody.put("message", "An unexpected error occurred. Please contact the system administrator.");

        // Return a safe, generic message
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).type(MediaType.APPLICATION_JSON).entity(errorBody).build();
    }
}
