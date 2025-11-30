package org.codecraft.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.PathParam;
import org.codecraft.model.GeneralResponse;
import org.codecraft.model.UserAddressRequest;
import org.codecraft.service.UserAddressService;

import java.util.Optional;
import jakarta.validation.Valid;

@Path("/user-address")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserAddressController {

    @Inject
    UserAddressService service;

    @POST
    @Path("/create")
    public GeneralResponse create(@Valid UserAddressRequest request) {
        return  service.create(request);
    }

    @PUT
    @Path("/{id}")
    public GeneralResponse update(@PathParam("id") Long id, @Valid UserAddressRequest request) {
        return service.update(id, request);
    }

    @GET
    @Path("/user/{userId}")
    public Response listByUserId(@PathParam("userId") Long userId) {
        return Response.ok(service.findByUserId(userId)).build();
    }

    @GET
    @Path("/user/{userId}/address/{addressId}")
    public Response getById(@PathParam("userId") Long userId, @PathParam("addressId") Long addressId) {
        Optional<UserAddressRequest> found = service.findIdByUserIdAndAddressId(userId, addressId);
        // Si se encuentra, retorna 200 OK con el recurso; si no, retorna 204 No Content (sin cuerpo).
        return found.map(f -> Response.ok(f).build())
                    .orElseGet(() -> Response.noContent().build());
    }
}
