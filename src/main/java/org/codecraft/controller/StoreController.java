package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.validation.Valid;
import org.codecraft.model.StoreRequest;
import org.codecraft.model.GeneralResponse;
import org.codecraft.service.StoreService;

@Path("/store")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StoreController {

    @Inject
    StoreService storeService;

    @POST
    @Path("/create")
    public GeneralResponse create(@Valid StoreRequest request) {
        return storeService.create(request);
    }

    @PUT
    @Path("/{id}")
    public GeneralResponse update(@PathParam("id") Long id, @Valid StoreRequest request) {
        return storeService.update(id, request);
    }

    @GET
    @Path("/{id}")
    public GeneralResponse getById(@PathParam("id") Long id) {
        return storeService.getById(id);
    }
}
