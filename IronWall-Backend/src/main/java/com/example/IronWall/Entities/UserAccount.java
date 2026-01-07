package com.example.IronWall.Entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserAccount {
    @Id
    private String id;
    private String username;
    private String password;
    private String totpSecret;
    private boolean enabled;
    private String status;
    private String email;
    private String phoneNumber;
    private String role;       // USER, ADMIN
    private String photoId;    // 🔑 stores GridFS file ID
    private String addedBy;
    // ✅ Newly added field to store list of approved contact IDs or usernames
    @Builder.Default
    private List<String> contacts = new ArrayList<>();
}
