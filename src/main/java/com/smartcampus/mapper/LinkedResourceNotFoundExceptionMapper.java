package com.smartcampus.mapper;

import com.smartcampus.exception.LinkedResourceNotFoundException;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;

//Part 5 - 2) Dependency Validation

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        Map<String, String> errorBody = new HashMap<>();
        errorBody.put("status", "422 Unprocessable Entity");
        errorBody.put("error", "Linked Resource Not Found");
        errorBody.put("message", exception.getMessage());

        // HTTP 422 Unprocessable Entity - the request body is syntactically valid JSON
        // but semantically invalid because the referenced roomId does not exist
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorBody)
                .build();
    }
}
