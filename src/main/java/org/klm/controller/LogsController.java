package org.klm.controller;

import java.util.List;

import org.klm.dto.LogDTO;
import org.klm.entity.Log;
import org.klm.service.LogsService;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

@Path("/logs")
@Slf4j
public class LogsController {
    @Inject
    LogsService logsService;

    @POST
    @Path("/create")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Log createLog(LogDTO log) {
        return logsService.saveLog(log);
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Log updateLog(@PathParam("id") Long id, LogDTO log) {
        return logsService.updateLog(id, log);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/{id}")
    public Log getLogById( @PathParam("id") Long id ) {
        return logsService.findLogById(id);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Log> getLogs(
        @QueryParam("author") String author,
        @QueryParam("tags") List<String> tags,
        @QueryParam("startDate") String startDate,
        @QueryParam("endDate") String endDate,
        @QueryParam("location") String location,
        @QueryParam("page") int page
    ) {
        return logsService.findLogs(author, tags, startDate, endDate, location, page);
    }

    @GET
    @Path("/count")
    @Produces(MediaType.APPLICATION_JSON)
    public int countLogs(
        @QueryParam("author") String author,
        @QueryParam("tags") List<String> tags,
        @QueryParam("startDate") String startDate,
        @QueryParam("endDate") String endDate,
        @QueryParam("location") String location
    ) {
        return logsService.countLogs(author, tags, startDate, endDate, location);
    }
}
