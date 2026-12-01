package com.invex.evaluation.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.evaluation.dto.EmployeeRequest;
import com.invex.evaluation.dto.EmployeeResponse;
import com.invex.evaluation.dto.EmployeeUpdateRequest;
import com.invex.evaluation.service.EmployeeService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * REST controller for employee operations.
 */
@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmployeeController {

    @Inject
    EmployeeService employeeService;

    @Inject
    ObjectMapper objectMapper;

    /**
     * Gets all employees with pagination.
     */
    @GET
    public Response getAllEmployees(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        List<EmployeeResponse> employees = employeeService.getAllEmployees(page, size);
        long total = employeeService.getTotalCount();
        return Response.ok(employees)
            .header("X-Total-Count", total)
            .header("X-Page", page)
            .header("X-Size", size)
            .build();
    }

    /**
     * Gets an employee by ID.
     */
    @GET
    @Path("/{id}")
    public EmployeeResponse getEmployeeById(@PathParam("id") Long id) {
        return employeeService.getEmployeeById(id);
    }

    /**
     * Creates one or multiple employees.
     * Accepts either a single JSON object or a JSON array.
     * Uses ObjectMapper for reliable deserialization.
     */
    @POST
    public Response createEmployees(JsonNode requestBody) {
        if (requestBody.isArray()) {
            List<EmployeeRequest> requests = objectMapper.convertValue(requestBody,
                objectMapper.getTypeFactory().constructCollectionType(List.class, EmployeeRequest.class));
            List<EmployeeResponse> responses = employeeService.createEmployees(requests);
            return Response.status(Response.Status.CREATED).entity(responses).build();
        } else if (requestBody.isObject()) {
            EmployeeRequest request = objectMapper.convertValue(requestBody, EmployeeRequest.class);
            EmployeeResponse response = employeeService.createEmployee(request);
            return Response.status(Response.Status.CREATED).entity(response).build();
        } else {
            throw new IllegalArgumentException("Request body must be a single employee object or an array of employees");
        }
    }

    /**
     * Updates an employee (partial update - null fields are ignored).
     */
    @PUT
    @Path("/{id}")
    public EmployeeResponse updateEmployee(@PathParam("id") Long id, @Valid EmployeeUpdateRequest request) {
        return employeeService.updateEmployee(id, request);
    }

    /**
     * Deletes an employee by ID.
     */
    @DELETE
    @Path("/{id}")
    public Response deleteEmployee(@PathParam("id") Long id) {
        employeeService.deleteEmployee(id);
        return Response.noContent().build();
    }

    /**
     * Searches employees by name (case-insensitive partial match on firstName or middleName).
     */
    @GET
    @Path("/search")
    public Response searchByName(
            @QueryParam("name") String name,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search name parameter is required");
        }
        List<EmployeeResponse> employees = employeeService.searchByName(name, page, size);
        long total = employeeService.countByName(name);
        return Response.ok(employees)
            .header("X-Total-Count", total)
            .header("X-Page", page)
            .header("X-Size", size)
            .build();
    }
}