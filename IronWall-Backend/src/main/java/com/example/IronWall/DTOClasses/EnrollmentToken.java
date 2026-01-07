package com.example.IronWall.DTOClasses;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@lombok.Getter
@lombok.Setter
@Document("enrollmentTokens")
public class EnrollmentToken {
    @Id
    String id;
    String token;       // random opaque token
    String userId;
    Instant expiresAt;
    boolean used;
}
