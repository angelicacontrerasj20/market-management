package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.codecraft.model.GeneralResponse;
import org.codecraft.service.UserVehicleService;
import org.codecraft.model.UserVehicleRequest;
import org.codecraft.model.UpdateActiveRequest;
import org.codecraft.web.PATCH;
import jakarta.validation.Valid;

@Path("/user-vehicle")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserVehicleController {

    @Inject
    UserVehicleService service;

    @POST
    @Path("/create")
    public GeneralResponse create(@Valid UserVehicleRequest request) {
        return service.create(request);
    }

    @PATCH
    @Path("/{id}")
    public GeneralResponse patchActive(@PathParam("id") Long id, @Valid UpdateActiveRequest request) {
        return service.patchActive(id, request.getActive());
    }

    @GET
    @Path("/user/{userId}")
    public Response listByUser(@PathParam("userId") Long userId) {
        return Response.ok(service.getUserVehicles(userId)).build();
    }
}
