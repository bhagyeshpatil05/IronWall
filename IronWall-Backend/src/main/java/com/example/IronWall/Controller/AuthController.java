package com.example.IronWall.Controller;

import com.example.IronWall.DTOClasses.*;
import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestParam("username") String username,
            @RequestParam("pin") String pin,
            @RequestParam("userId") String userId,
            @RequestParam(value = "photo", required = false) MultipartFile photo
    ) {
        RegisterRequest req = new RegisterRequest();
        req.setUsername(username);
        req.setPin(pin);
        req.setUID(userId);

        try {
            RegisterResult result = authService.register(req, photo);

            RegisterResponse response = new RegisterResponse();
            response.setMessage("User registered successfully");
            response.setSecret(result.getSecret());
            response.setQrUrl(result.getQrUrl());
            System.out.println(result.getSecret());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace(); // backend logs

            RegisterResponse errorResponse = new RegisterResponse();
            errorResponse.setMessage("Registration failed: " + e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }



    @PostMapping("/verify-otp")
    public ResponseEntity<UserAccount> verifyOtp(@RequestBody OtpVerifyRequest req) {
        UserAccount verifiedUser = authService.verifyOtp(req);
        if (verifiedUser != null) {
            System.out.println("OTP verified for user: " + verifiedUser.getUsername());
            return ResponseEntity.ok(verifiedUser);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}
