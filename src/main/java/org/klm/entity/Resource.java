package org.klm.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.klm.dto.ResourceDTO;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.extern.slf4j.Slf4j;

@Entity
@Slf4j
public class Resource extends PanacheEntity {

    @Column(nullable = false, columnDefinition = "TEXT")
    public String name;
    
    @Column(nullable = false, columnDefinition = "INTEGER")
    public int current;
    
    @Column(nullable = false, columnDefinition = "INTEGER")
    public int critical;

    public static Resource from(ResourceDTO dto){
        Resource resource = new Resource();
        if (dto == null){
            return resource;
        }

        if (dto.name != null) resource.name = dto.name;
        if (dto.current >= 0) resource.current = dto.current;
        if (dto.critical >= 0) resource.critical = dto.critical;

        return resource;
    }

    public static List<Resource> listAllPaginated(int page, int pageSize){
        return findAll().page(page, pageSize).list();
    }

    public static Map<String, Object> buildFilteredQuery(String name, boolean onlyCritical){
        String query = "SELECT * FROM Resource WHERE 1=1";
        List<Object> params = new ArrayList<>(0);
        //int paramIndex = 1;

        /*if (name != null && !name.isEmpty()) {
            query += " AND name ILIKE ?" + paramIndex;
            params.add("%" + name + "%");
            paramIndex++;
        }*/
        /*if (onlyCritical) {
            query += " AND current < critical";
        }*/

        return Map.of("query", query, "params", params);
    }

    @SuppressWarnings("unchecked")
    public static List<Resource> findWithFilters(String name, boolean onlyCritical){
        Map<String, Object> queryData = buildFilteredQuery(name, onlyCritical);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        // Use native query for PostgreSQL array operator support
        var nativeQuery = Resource.getEntityManager().createNativeQuery(query, Resource.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static List<Resource> findPaginatedWithFilters(String name, boolean onlyCritical, int page, int pageSize){
        Map<String, Object> queryData = buildFilteredQuery(name, onlyCritical);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        query += " LIMIT " + pageSize + " OFFSET ?" + (params.size()+1);
        params.add(page*pageSize);

        // Use native query for PostgreSQL array operator support
        var nativeQuery = Resource.getEntityManager().createNativeQuery(query, Resource.class);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        return nativeQuery.getResultList();
    }

    @SuppressWarnings("unchecked")
    public static int countFiltered(String name, boolean onlyCritical){
        Map<String, Object> queryData = buildFilteredQuery(name, onlyCritical);
        String query = (String) queryData.get("query");
        List<Object> params = (List<Object>) queryData.get("params");

        String countQuery = "SELECT COUNT(*) FROM (" + query + ") AS filtered_logs";

        var nativeQuery = Resource.getEntityManager().createNativeQuery(countQuery);
        for (int i = 0; i < params.size(); i++) {
            nativeQuery.setParameter(i + 1, params.get(i));
        }
        Number countResult = (Number) nativeQuery.getSingleResult();
        return countResult.intValue();
    }

}
