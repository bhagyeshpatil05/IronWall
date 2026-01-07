package com.example.IronWall.DTOClasses;
import lombok.AllArgsConstructor;
import lombok.Data;

@lombok.Getter
@lombok.Setter
@Data
@AllArgsConstructor
public class RegisterResponse {
    private String message;
    private String secret;
    private String qrUrl;

    public RegisterResponse() {
        this.message = "";
        this.secret = "";
        this.qrUrl = "";
    }
}
