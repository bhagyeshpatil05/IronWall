package com.example.IronWall.DTOClasses;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@lombok.Getter
@lombok.Setter
@Document("devices")
public class Device {
    @Id
    String id;
    String userId;
    String deviceName;
    String enrollmentToken;          // if created for enrollment
    Instant enrollmentExpiry;
    boolean attested;
    String attestationInfo;          // attestation result metadata
    String publicKey;                // device public key (PEM / base64)
    boolean revoked;
    Instant createdAt;
}
