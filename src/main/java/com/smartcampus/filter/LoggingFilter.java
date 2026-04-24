package com.smartcampus.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

//API Request & Response Logging Filters

@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    // Intercepts every incoming request - logs the HTTP method and full request URI
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        try {
            String method = requestContext.getMethod();
            String uri = requestContext.getUriInfo().getRequestUri().toString();
            LOGGER.info("Incoming Request " + method + " | URI: " + uri);
        } catch (Exception e) {
            LOGGER.severe("Error logging request: " + e.getMessage());
            throw new IOException("Failed to log request", e);
        }
    }

    // Intercepts every outgoing response - logs the final HTTP status code
    @Override
    public void filter(ContainerRequestContext requestContext,ContainerResponseContext responseContext) throws IOException {
        try {
            int status = responseContext.getStatus();
            LOGGER.info("Outgoing Response Status: " + status);
        }catch (Exception e){
            LOGGER.severe("Error logging request: " + e.getMessage());
            throw new IOException("Failed to log request", e);
        }
    }
}
