package com.example.IronWall.DTOClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterResult {
    private String secret;
    private String qrUrl;
}