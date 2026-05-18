package org.klm.entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.klm.dto.NewsDTO;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.extern.slf4j.Slf4j;

@Entity
@Slf4j
public class News extends PanacheEntity {

    @Column(nullable = false, columnDefinition = "TEXT")
    public String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String date;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String category;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String location;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String author;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String summary;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String contents;
    
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(nullable = false, columnDefinition = "TEXT[]")
    public List<String> tags;    

    public static News from(NewsDTO dto){
        News news = new News();
        if (dto == null) return news;

        if (dto.title != null) news.title = dto.title;
        if (dto.date != null) news.date = dto.date;
        if (dto.category != null) news.category = dto.category;
        if (dto.location != null) news.location = dto.location;
        if (dto.author != null) news.author = dto.author;
        if (dto.summary != null) news.summary = dto.summary;
        if (dto.contents != null) news.contents = dto.contents;
        
        news.tags = new ArrayList<>();
        news.tags.addAll(Arrays.asList(dto.tags));

        return news;
    }

    public static List<News> listAllPaginated(int page, int pageSize){
        return findAll().page(page, pageSize).list();
    }

    public static Map<String, Object> buildFilteredQuery(String author, String category, List<String> tags, String startDate, String endDate, String location){
        String query = "SELECT * FROM news WHERE 1=1";
        List<Object> params = new ArrayList<>(0);
        int paramIndex = 1;

        if (author != null) {
            query += " AND author = ?" + paramIndex;
            params.add(author);
            paramIndex++;
        }
        if (category != null) {
            query += " AND category = ?" + paramIndex;
            params.add(category);
            paramIndex++;
        }
        if (location != null) {
            query += " AND location = ?" + paramIndex;
            params.add(location);
            paramIndex++;
        }
        if (startDate != null) {
            query += " AND date >= ?" + paramIndex;
            params.add(startDate);
            paramIndex++;
        }
        if (endDate != null) {
            query += " AND date <= ?" + paramIndex;
            params.add(endDate);
            paramIndex++;
        }
        if (tags != null && !tags.isEmpty()) {
            query += " AND tags && CAST(?" + paramIndex + " AS text[])";
            params.add(tags.toArray(String[]::new));
        }

        return Map.of("query", query, "params", params);
    }

    @SuppressWarnings("unchecked")
    public static List<News> findWithFilters(String author, String category, List<String> tags, String startDate, String endDate, String location){
        Map<String, Object> queryData = buildFilteredQuery(author, category, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        // Use native query for PostgreSQL array operator support
        var nativeQuery = News.getEntityManager().createNativeQuery(query, News.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static List<News> findPaginatedWithFilters(String author, String category, List<String> tags, String startDate, String endDate, String location, int page, int pageSize){
        Map<String, Object> queryData = buildFilteredQuery(author, category, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        if (page < 1) {
            page = 1;
        }
        query += "LIMIT " + pageSize + " OFFSET ?" + (params.size()+1);
        params.add((page-1)*pageSize);

        // Use native query for PostgreSQL array operator support
        var nativeQuery = News.getEntityManager().createNativeQuery(query, News.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static int countFiltered(String author, String category, List<String> tags, String startDate, String endDate, String location){
        Map<String, Object> queryData = buildFilteredQuery(author, category, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        String countQuery = "SELECT COUNT(*) FROM (" + query + ") AS filtered_news";

        var nativeQuery = News.getEntityManager().createNativeQuery(countQuery);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        Number countResult = (Number) nativeQuery.getSingleResult();
        return countResult.intValue();
    }

}
