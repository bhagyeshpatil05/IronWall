package com.example.IronWall.DTOClasses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class HQResponse {
    private String message;
    private boolean success;
}
