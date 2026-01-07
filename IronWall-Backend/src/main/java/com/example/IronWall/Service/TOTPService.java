package com.example.IronWall.Service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.stereotype.Service;

@Service
public class TOTPService {
    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    // Generate a new shared secret for the user
    public String generateSecret() {
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        return key.getKey();  // ✅ no Builder needed
    }

    // Verify the user-provided TOTP code
    public boolean verifyCode(String secret, int code) {
        return gAuth.authorize(secret, code);
    }

    // Generate a QR URL (for Google Authenticator / Authy apps)
    public String generateQrUrl(String username, String secret) {
        return String.format(
                "otpauth://totp/%s?secret=%s&issuer=IronWall",
                username, secret
        );
    }
}

