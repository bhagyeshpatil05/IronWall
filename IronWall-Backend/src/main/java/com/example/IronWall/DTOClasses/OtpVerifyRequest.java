    package com.example.IronWall.DTOClasses;

    import lombok.Data;

    @Data
    public class OtpVerifyRequest {
        private String username;
        private int otp;
    }