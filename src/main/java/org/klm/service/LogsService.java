package org.klm.service;

import java.util.List;

import org.klm.dto.LogDTO;
import org.klm.entity.Log;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class LogsService {
    public Log findLogById(Long id){
        return Log.findById(id);
    }

    public List<Log> findLogs(String author, List<String> tags, String startDate, String endDate, String location, int page){
        if(author == null && (tags == null || tags.isEmpty()) && startDate == null && endDate == null && location == null){
            return Log.listAllPaginated(page);
        }

        return Log.findPaginatedWithFilters(author, tags, startDate, endDate, location, page);
    }

    public Log saveLog(LogDTO log){
        Log created = Log.from(log);
        created.persist();
        return created;
    }

    public Log updateLog(Long id, LogDTO log){
        Log existing = findLogById(id);
        if (existing == null) {
            throw new RuntimeException("Log not found with id: " + id);
        }
        existing.updateFromDto(log);
        existing.persist();
        return existing;
    }

    public int countLogs(String author, List<String> tags, String startDate, String endDate, String location){
        return Log.countFiltered(author, tags, startDate, endDate, location);
    }
    
}
