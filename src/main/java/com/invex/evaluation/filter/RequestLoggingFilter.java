package com.invex.evaluation.filter;

import com.invex.evaluation.constant.AppConstants;
import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

/**
 * Filter that logs HTTP method, path, and all request headers (masking Authorization header).
 */
@Provider
@Priority(1)
public class RequestLoggingFilter implements ContainerRequestFilter {

    private static final Logger LOG = Logger.getLogger(RequestLoggingFilter.class);

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String method = requestContext.getMethod();
        String path = requestContext.getUriInfo().getPath();
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);

        MDC.put("requestId", requestId);

        StringBuilder logMessage = new StringBuilder();
        logMessage.append("HTTP Request: ")
            .append(method)
            .append(" ")
            .append(path)
            .append(" [requestId=")
            .append(requestId)
            .append("]");

        // Log headers
        logMessage.append(" Headers: {");
        Map<String, java.util.List<String>> headers = requestContext.getHeaders();
        boolean first = true;
        for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
            String headerName = entry.getKey();
            String headerValue = entry.getValue().isEmpty() ? "" : entry.getValue().get(0);

            if (!first) {
                logMessage.append(", ");
            }
            first = false;

            // Mask Authorization header
            if (AppConstants.AUTHORIZATION_HEADER.equalsIgnoreCase(headerName)) {
                logMessage.append(headerName).append("=[MASKED]");
            } else {
                logMessage.append(headerName).append("=").append(headerValue);
            }
        }
        logMessage.append("}");

        LOG.info(logMessage.toString());
    }
}