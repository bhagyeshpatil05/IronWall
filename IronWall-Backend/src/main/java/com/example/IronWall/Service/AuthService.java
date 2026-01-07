package com.example.IronWall.Service;

import com.example.IronWall.Config.JwtUtil;
import com.example.IronWall.DTOClasses.*;
import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Repository.UserRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final TOTPService totpService;
    private final JwtUtil jwtUtil;
    private final GridFsTemplate gridFsTemplate;
    private final RequestService requestService;

    /**
     * ✅ This method retrieves a stored photo from MongoDB GridFS,
     * sends it to your ML model API for verification,
     * and updates the user's status accordingly.
     */
    public boolean verifyUserFace(String username, MultipartFile registrationPhoto) throws IOException {
        UserAccount user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Read registration photo as byte array
        byte[] regImageBytes = IOUtils.toByteArray(registrationPhoto.getInputStream());

        // ✅ Send to Flask ML model
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("username", username);
        body.add("file", new ByteArrayResource(regImageBytes) {
            @Override
            public String getFilename() {
                return registrationPhoto.getOriginalFilename() != null
                        ? registrationPhoto.getOriginalFilename()
                        : "registration_photo.jpg";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        RestTemplate restTemplate = new RestTemplate();

        String flaskUrl = "http://localhost:5000/verify_user"; // Flask endpoint

        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(flaskUrl, requestEntity, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Error contacting Flask ML model: " + e.getMessage());
        }

        boolean verified = false;
        if (response.getBody() != null && response.getBody().containsKey("verified")) {
            verified = (boolean) response.getBody().get("verified");
        }

        // ✅ Update user status accordingly
        if (verified) {
            System.out.println(username + "is verified ");
            user.setEnabled(true);
            user.setStatus("ACTIVE");
        } else {
            System.out.println(username + "is not verified ");
            user.setEnabled(false);
            user.setStatus("REJECTED");
        }

        userRepo.save(user);
        return verified;
    }

    /**
     * ✅ New flow:
     * - Check if user already exists in DB (added by soldier)
     * - If found → verify via ML model with the uploaded image
     * - If verified → complete registration (set password, secret, enable)
     * - Else → reject
     */
    public RegisterResult register(RegisterRequest req, MultipartFile photo) {
        // Check if user already exists in DB
        UserAccount user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found. Please ask soldier to add you first."));

        if (!"PENDING".equalsIgnoreCase(user.getStatus())) {
            throw new RuntimeException("User already verified or rejected. Current status: " + user.getStatus());
        }

        // Generate TOTP secret and set password temporarily
        String secret = totpService.generateSecret();
        user.setPassword(encoder.encode(req.getPin()));
        user.setTotpSecret(secret);

        // Send image to Flask model for face verification
        boolean verified;
        try {
            verified = verifyUserFace(req.getUsername(), photo);
        } catch (IOException e) {
            throw new RuntimeException("Face verification failed: " + e.getMessage());
        }

        if (verified) {
            user.setStatus("ACTIVE");
            user.setEnabled(true);

            // 1️⃣ Add new user to the soldier/admin's contacts
//            UserAccount addedByUser = userRepo.findByUsername(user.getAddedBy())
//                    .orElseThrow(() -> new RuntimeException("AddedBy user not found"));
//            if (addedByUser.getContacts() == null) addedByUser.setContacts(new ArrayList<>());
//            if (!addedByUser.getContacts().contains(user.getUsername())) {
//                addedByUser.getContacts().add(user.getUsername());
//                userRepo.save(addedByUser);
//            }

            // 2️⃣ Add soldier/admin to new user's contacts (vice versa)
//            if (user.getContacts() == null) user.setContacts(new ArrayList<>());
//            if (!user.getContacts().contains(addedByUser.getUsername())) {
//                user.getContacts().add(addedByUser.getUsername());
//            }
        } else {
            user.setStatus("REJECTED");
            user.setEnabled(false);
        }


        userRepo.save(user);

        // Generate QR URL for OTP setup
        String qrUrl = totpService.generateQrUrl(user.getUsername(), secret);
        return new RegisterResult(secret, qrUrl);
    }

    /**
     * ✅ Verify OTP using TOTP-based secret.
     */
    public UserAccount verifyOtp(OtpVerifyRequest req) {
        UserAccount user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean ok = totpService.verifyCode(user.getTotpSecret(), req.getOtp());
        if (ok) {
            user.setEnabled(true);
            userRepo.save(user);
            return user;
        }
        return null; // OTP invalid
    }

    /**
     * ✅ Standard login with password + token generation.
     */
    public TokenResponse login(LoginRequest req) {
        UserAccount user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getStatus().equals("BLOCKED")) {
            return new TokenResponse(null,null,"BLOCKED");
        }
        if(user.getStatus().equals("PENDING")) {
            return new TokenResponse(null,null,"PENDING");
        }
        System.out.println(user.getStatus());
        if (!encoder.matches(req.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        if (!user.isEnabled())
            throw new RuntimeException("User not activated via OTP or face verification");

        String access = jwtUtil.generateToken(user.getUsername(), user.getRole());
        String refresh = jwtUtil.generateRefreshToken(user.getUsername());

        return new TokenResponse(access, refresh,user.getUsername());
    }

    /**
     * ✅ Fetch user details by username.
     */
    public UserAccount getUser(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
