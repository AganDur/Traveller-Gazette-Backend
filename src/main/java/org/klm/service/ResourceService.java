package org.klm.service;

import java.util.List;

import org.klm.dto.ResourceDTO;
import org.klm.entity.Resource;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class ResourceService {
    public List<Resource> findResources(String title, boolean onlyCritical, int page, int pageSize){
        if (page < 1) page = 1;
        if (pageSize <= 0) pageSize = 10;

        if(title == null && !onlyCritical){
            return Resource.listAllPaginated(page-1, pageSize);
        }
        return Resource.findPaginatedWithFilters(title, onlyCritical, page-1, pageSize);
    }

    public Resource saveResource(ResourceDTO resource){
        Resource article = Resource.from(resource);
        article.persist();
        return article;
    }

    public int countResources(String title, boolean onlyCritical){
        return Resource.countFiltered(title, onlyCritical);
    }
    
}
