package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.codecraft.model.UserDocumentRequest;
import org.codecraft.model.GeneralResponse;
import org.codecraft.service.UserDocumentService;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.GET;
import jakarta.validation.Valid;

@Path("/user-file")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserDocumentController {

    @Inject
    UserDocumentService service;

    @POST
    @Path("/create")
    public GeneralResponse create(@Valid UserDocumentRequest request) {
        return service.create(request);
    }

    @PUT
    @Path("/{id}")
    public GeneralResponse update(@PathParam("id") Long id, @Valid UserDocumentRequest request) {
        // service se encargará de poner validated = false internamente
        return service.updateUrlAndExpiration(id, request);
    }

    @GET
    @Path("/user/{userId}")
    public GeneralResponse listByUser(@PathParam("userId") Long userId) {
        return service.findByUserId(userId);
    }

    @GET
    @Path("/{id}")
    public GeneralResponse getById(@PathParam("id") Long id) {
        return service.findById(id);
    }
}
