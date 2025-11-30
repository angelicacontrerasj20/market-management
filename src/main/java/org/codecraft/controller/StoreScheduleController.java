package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.PathParam;
import org.codecraft.model.StoreScheduleRequest;
import org.codecraft.model.GeneralResponse;
import org.codecraft.service.StoreScheduleService;
import jakarta.validation.Valid;

@Path("/store_schedule")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StoreScheduleController {

    @Inject
    StoreScheduleService service;

    @POST
    @Path("/store/{id}")
    public GeneralResponse createForStore(@PathParam("id") Long storeId, @Valid StoreScheduleRequest request) {
        return service.createForStore(storeId, request);
    }
}
