package com.example.IronWall.Entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "logs")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LogEntry {
    @Id
    private String id;

    private String email;         // who performed action
    private String role;          // role of that user
    private LocalDateTime timestamp;
    private String activityType;  // e.g. LOGIN, APPROVAL, REJECTION
    private String status;        // SUCCESS, FAILURE
}
