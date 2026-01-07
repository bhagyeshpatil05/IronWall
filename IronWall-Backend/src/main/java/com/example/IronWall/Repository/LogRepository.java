package com.example.IronWall.Repository;

import com.example.IronWall.Entities.LogEntry;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LogRepository extends MongoRepository<LogEntry, String> {

}
