package com.example.IronWall.Entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "requests")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Request {
    @Id
    private String id;

    private String username;
    private String email;
    private String role;          // e.g. USER / ADMIN
    private LocalDateTime dateRequested;
    private String status;        // PENDING, APPROVED, REJECTED
}