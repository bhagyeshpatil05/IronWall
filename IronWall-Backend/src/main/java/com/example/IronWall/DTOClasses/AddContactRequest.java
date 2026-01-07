package com.example.IronWall.DTOClasses;

import lombok.Data;

@Data
public class AddContactRequest {
    private String name;
    private String phoneNumber;
    private String role;
}
