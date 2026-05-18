package org.klm.service;

import java.util.List;

import org.klm.dto.NewsDTO;
import org.klm.entity.News;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class NewsService {
    public List<News> findArticles(String author, String category, List<String> tags, String startDate, String endDate, String location, int page, int pageSize){
        if (pageSize <= 0) pageSize = 10;

        if(author == null && category == null && (tags == null || tags.isEmpty()) && startDate == null && endDate == null && location == null){
            return News.listAllPaginated(page, pageSize);
        }

        return News.findPaginatedWithFilters(author, category, tags, startDate, endDate, location, page, pageSize);
    }

    public News saveArticle(NewsDTO news){
        News article = News.from(news);
        article.persist();
        return article;
    }

    public int countArticles(String author, String category, List<String> tags, String startDate, String endDate, String location){
        return News.countFiltered(author, category, tags, startDate, endDate, location);
    }
    
}
