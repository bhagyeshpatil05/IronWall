package com.example.IronWall.Service;

import com.example.IronWall.Entities.Request;
import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Repository.RequestRepository;
import com.example.IronWall.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final GridFsTemplate gridFsTemplate;
    private final WebClient.Builder webClientBuilder;

    @Value("${face.verify.url:http://localhost:8000/verify-face}")
    private String faceVerifyUrl;

    public List<Request> getPendingRequests() {
        return requestRepository.findByStatus("PENDING");
    }

    public List<Request> getApprovedRequests() {
        return requestRepository.findByStatus("APPROVED");
    }

    public List<Request> getRejectedRequests() {
        return requestRepository.findByStatus("REJECTED");
    }

    public Request save(Request request) {
        return requestRepository.save(request);
    }

    /**
     * ✅ Automatically verifies user's face via FastAPI.
     * If match succeeds -> user ACTIVE
     * Else -> keep PENDING
     */
    public void verifyUserFace(String username) {
        try {
            UserAccount user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found for face verification"));

            GridFsResource photoResource = gridFsTemplate.getResource(user.getPhotoId());
            InputStream photoStream = photoResource.getInputStream();

            Boolean isMatch = webClientBuilder.build()
                    .post()
                    .uri(faceVerifyUrl)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .bodyValue(photoStream.readAllBytes())
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            if (Boolean.TRUE.equals(isMatch)) {
                user.setStatus("ACTIVE");
                user.setEnabled(true);
                userRepository.save(user);
                System.out.println("✅ Face verified: " + username + " activated.");
            } else {
                System.out.println("❌ Face mismatch for user: " + username);
            }

        } catch (Exception e) {
            System.err.println("⚠️ Face verification failed for user: " + username);
            e.printStackTrace();
        }
    }
}
