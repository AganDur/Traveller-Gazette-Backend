package org.klm.entity;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.klm.dto.LogDTO;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.extern.slf4j.Slf4j;

@Entity
@Slf4j
public class Log extends PanacheEntity {

    @Column(nullable = false, columnDefinition = "TEXT")
    public String title;
    
    @Column(nullable = false)
    public Date session_date;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String author;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String game_start_date;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String game_end_date;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String start_location;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String end_location;

    @Column(nullable = false, columnDefinition = "TEXT")
    public String summary;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    public String contents;
    
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(nullable = false, columnDefinition = "TEXT[]")
    public List<String> tags;   

    public static Log from(LogDTO dto){
        Log logs = new Log();
        if (dto == null) return logs;

        if (dto.title != null) logs.title = dto.title;
        if (dto.game_start_date != null) logs.game_start_date = dto.game_start_date;
        if (dto.game_end_date != null) logs.game_end_date = dto.game_end_date;
        if (dto.session_date != null) logs.session_date = dto.session_date;
        if (dto.start_location != null) logs.start_location = dto.start_location;
        if (dto.end_location != null) logs.end_location = dto.end_location;
        if (dto.author != null) logs.author = dto.author;
        if (dto.summary != null) logs.summary = dto.summary;
        if (dto.contents != null) logs.contents = dto.contents;
        
        logs.tags = new ArrayList<>();
        logs.tags.addAll(Arrays.asList(dto.tags));

        return logs;
    }

    public void updateFromDto(LogDTO dto){
        if (dto.title != null) this.title = dto.title;
        if (dto.game_start_date != null) this.game_start_date = dto.game_start_date;
        if (dto.game_end_date != null) this.game_end_date = dto.game_end_date;
        if (dto.session_date != null) this.session_date = dto.session_date;
        if (dto.start_location != null) this.start_location = dto.start_location;
        if (dto.end_location != null) this.end_location = dto.end_location;
        if (dto.author != null) this.author = dto.author;
        if (dto.summary != null) this.summary = dto.summary;
        if (dto.contents != null) this.contents = dto.contents;
        
        if (dto.tags != null){
            this.tags.clear();
            this.tags.addAll(Arrays.asList(dto.tags));
        }
    }

    public static List<Log> listAllPaginated(int page){
        return findAll().page(page, 10).list();
    }

    public static Map<String, Object> buildFilteredQuery(String author, List<String> tags, String startDate, String endDate, String location){
        String query = "SELECT * FROM log WHERE 1=1";
        List<Object> params = new ArrayList<>(0);
        int paramIndex = 1;

        if (author != null) {
            query += " AND author = ?" + paramIndex;
            params.add(author);
            paramIndex++;
        }
        if (location != null) {
            query += " AND (start_location = ?" + paramIndex + " OR end_location = ?" + paramIndex + ")";
            params.add(location);
            paramIndex++;
        }
        if (startDate != null) {
            query += " AND session_date >= ?" + paramIndex;
            params.add(startDate);
            paramIndex++;
        }
        if (endDate != null) {
            query += " AND session_date <= ?" + paramIndex;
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
    public static List<Log> findWithFilters(String author, List<String> tags, String startDate, String endDate, String location){
        Map<String, Object> queryData = buildFilteredQuery(author, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        // Use native query for PostgreSQL array operator support
        var nativeQuery = Log.getEntityManager().createNativeQuery(query, Log.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static List<Log> findPaginatedWithFilters(String author, List<String> tags, String startDate, String endDate, String location, int page){
        Map<String, Object> queryData = buildFilteredQuery(author, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        if (page < 1) {
            page = 1;
        }
        query += " ORDER BY session_date DESC LIMIT 10 OFFSET ?" + (params.size()+1);
        params.add((page-1)*10);

        // Use native query for PostgreSQL array operator support
        var nativeQuery = Log.getEntityManager().createNativeQuery(query, Log.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static int countFiltered(String author, List<String> tags, String startDate, String endDate, String location){
        Map<String, Object> queryData = buildFilteredQuery(author, tags, startDate, endDate, location);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        String countQuery = "SELECT COUNT(*) FROM (" + query + ") AS filtered_logs";

        var nativeQuery = Log.getEntityManager().createNativeQuery(countQuery);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        Number countResult = (Number) nativeQuery.getSingleResult();
        return countResult.intValue();
    }

}
