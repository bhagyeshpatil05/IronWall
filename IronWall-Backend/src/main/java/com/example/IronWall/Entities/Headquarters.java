package com.example.IronWall.Entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "headquarters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Headquarters {

    @Id
    private String id;

    private String username;  // HQ username
    private String password;  // hashed password
    private String email;     // contact email
    private String role = "HQ_ADMIN";  // fixed role
}
