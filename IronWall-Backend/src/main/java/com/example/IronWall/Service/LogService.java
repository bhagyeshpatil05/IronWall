package com.example.IronWall.Service;

import com.example.IronWall.Entities.LogEntry;
import com.example.IronWall.Repository.LogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {
    private final LogRepository logRepository;
    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }
    public List<LogEntry> getLogs() {
        return logRepository.findAll();
    }
    public void save(LogEntry logEntry) {
        logRepository.save(logEntry);
    }

}
