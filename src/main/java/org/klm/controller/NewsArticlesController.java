package org.klm.controller;

import java.util.List;

import org.klm.dto.NewsDTO;
import org.klm.entity.News;
import org.klm.service.NewsService;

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

@Path("/news")
@Slf4j
public class NewsArticlesController {
    @Inject
    NewsService newsService;

    @POST
    @Path("/create")
    @Transactional
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public News createArticle(NewsDTO news) {
        return newsService.saveArticle(news);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<News> getArticles(
        @QueryParam("author") String author,
        @QueryParam("category") String category,
        @QueryParam("tags") List<String> tags,
        @QueryParam("startDate") String startDate,
        @QueryParam("endDate") String endDate,
        @QueryParam("location") String location,
        @QueryParam("page") int page,
        @QueryParam("pageSize") int pageSize
    ) {
        return newsService.findArticles(author, category, tags, startDate, endDate, location, page, pageSize);
    }

    @GET
    @Path("/count")
    @Produces(MediaType.APPLICATION_JSON)
    public int countArticles(
        @QueryParam("author") String author,
        @QueryParam("category") String category,
        @QueryParam("tags") List<String> tags,
        @QueryParam("startDate") String startDate,
        @QueryParam("endDate") String endDate,
        @QueryParam("location") String location
    ) {
        return newsService.countArticles(author, category, tags, startDate, endDate, location);
    }
}
