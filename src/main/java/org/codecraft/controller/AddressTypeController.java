package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.codecraft.service.AddressTypeService;

@Path("/type-address")
@Produces(MediaType.APPLICATION_JSON)
public class AddressTypeController {

    @Inject
    AddressTypeService service;

    @GET
    public Response listAll() {
        return Response.ok(service.listAll()).build();
    }
}

