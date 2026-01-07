package com.example.IronWall.DTOClasses;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HQRegisterRequest {
    private String username;
    private String password;
    private String email;
}
