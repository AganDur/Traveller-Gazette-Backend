package org.klm.controller;

import java.util.List;

import org.klm.dto.ResourceDTO;
import org.klm.entity.Resource;
import org.klm.service.ResourceService;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

@Path("/resources")
@Slf4j
public class ResourcesController {
    @Inject
    ResourceService resourceService;

    @POST
    @Path("/create")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Resource createResource(ResourceDTO resource) {
        return resourceService.saveResource(resource);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Resource> getResources(
        @QueryParam("title") String title,
        @QueryParam("onlyCritical") boolean onlyCritical,
        @QueryParam("page") int page,
        @QueryParam("pageSize") int pageSize
    ) {
        return resourceService.findResources(title, onlyCritical, page, pageSize);
    }

    @GET
    @Path("/count")
    @Produces(MediaType.APPLICATION_JSON)
    public int countResources(
        @QueryParam("title") String title,
        @QueryParam("onlyCritical") boolean onlyCritical
    ) {
        return resourceService.countResources(title, onlyCritical);
    }
}
