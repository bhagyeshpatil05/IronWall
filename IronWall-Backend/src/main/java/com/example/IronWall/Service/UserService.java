package com.example.IronWall.Service;

import com.example.IronWall.Entities.LogEntry;
import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Repository.RequestRepository;
import com.example.IronWall.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final GridFsTemplate gridFsTemplate;
    private final RequestRepository requestRepository;
    private final LogService logService;
    private final SimpMessagingTemplate simpMessagingTemplate;

    // ----------------- Existing user functions -----------------
    public UserAccount registerUser(UserAccount userAccount) {
        userAccount.setStatus("PENDING");
        userAccount.setEnabled(false);

        UserAccount savedUser = userRepository.save(userAccount);

        // Trigger verification async (example placeholder)
        Optional.ofNullable(userAccount.getUsername()).ifPresent(username -> {
            // You can call RequestService.verifyUserFace(username) if needed
        });

        return savedUser;
    }

    public List<UserAccount> getActiveUsers() { return userRepository.findAllByStatus("ACTIVE"); }
    public List<UserAccount> getRejectedUsers() { return userRepository.findAllByStatus("REJECTED"); }
    public List<UserAccount> getPendingUsers() { return userRepository.findAllByStatus("PENDING"); }
    public List<UserAccount> getBlockedUsers() { return userRepository.findAllByStatus("BLOCKED"); }
    public List<UserAccount> getAllUsers() { return userRepository.findAll(); }

    public UserAccount save(UserAccount userAccount) { return userRepository.save(userAccount); }

    public UserAccount blockUser(String email) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus("BLOCKED");
        logActivity(user, "BLOCKED_USER", "BLOCKED");
        return userRepository.save(user);
    }

    public UserAccount restoreUser(String email) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus("ACTIVE");
        logActivity(user, "ACTIVE_USER", "ACTIVE");
        return userRepository.save(user);
    }

    public void removeUser(String email) {
        userRepository.deleteByEmail(email);
    }

    public UserAccount approveUser(String email) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus("ACTIVE");
        user.setEnabled(true);
        logActivity(user, "ACTIVE_USER", "ACTIVE");
        return userRepository.save(user);
    }

    // ----------------- Fixed addContact function -----------------
    public UserAccount addContact(String name, String phoneNumber, String role, MultipartFile photo) {
        String photoId = null;
        if (photo != null && !photo.isEmpty()) {
            try {
                ObjectId stored = gridFsTemplate.store(photo.getInputStream(), photo.getOriginalFilename(), photo.getContentType());
                if (stored != null) photoId = stored.toString();
            } catch (IOException e) {
                throw new RuntimeException("Failed to store contact photo", e);
            }
        }

        // 🔹 Create new contact with provided username/email as is
        UserAccount newContact = new UserAccount();
        newContact.setUsername(name);      // keep as provided
        newContact.setEmail(name);  // assuming email is provided as parameter; replace with actual email field if needed
        newContact.setPhoneNumber(phoneNumber);
        newContact.setRole(role);
        newContact.setPhotoId(photoId);
        newContact.setStatus("PENDING");
        newContact.setEnabled(false);
        newContact.setPassword("");
        newContact.setTotpSecret("");
        newContact.setContacts(new ArrayList<>());

        // 🔹 Save contact to MongoDB
        UserAccount savedContact = null;
        try {
            savedContact = userRepository.save(newContact);
            System.out.println("✅ Contact saved with email: " + savedContact.getEmail());
        } catch (Exception e) {
            System.err.println("❌ Failed to save contact: " + e.getMessage());
            e.printStackTrace();
        }

        // 🔹 Log the activity
        if (savedContact != null) {
            logActivity(savedContact, "ADD_CONTACT", "PENDING");
            System.out.println(savedContact.getUsername());
        }

        return savedContact;
    }



    // ----------------- Optional approve contact -----------------
    public UserAccount approveContact(String userEmail, String contactEmail) {
        UserAccount user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserAccount contact = userRepository.findByEmail(contactEmail)
                .orElseThrow(() -> new RuntimeException("Contact not found"));

        contact.setStatus("ACTIVE");
        contact.setEnabled(true);
        userRepository.save(contact);

        if (!user.getContacts().contains(contact.getId())) {
            user.getContacts().add(contact.getId());
            userRepository.save(user);
        }

        return contact;
    }

    public UserAccount getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserAccount getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ----------------- Utility functions -----------------
    private void logActivity(UserAccount user, String activityType, String status) {
        LogEntry logEntry = new LogEntry();
        logEntry.setEmail(user.getEmail());
        logEntry.setRole(user.getRole());
        logEntry.setTimestamp(LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault()));
        logEntry.setActivityType(activityType);
        logEntry.setStatus(status);
        logService.save(logEntry);
    }

    private String generateContactUsername(String name, String phoneNumber) {
        String base = (name == null || name.trim().isEmpty()) ? "contact" : name.trim().toLowerCase().replaceAll("\\s+", ".");
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) return base + "." + phoneNumber.trim();
        return base + "@contact";
    }
    public List<UserAccount> getContactsOfUser(String email) {
        // Fetch the user
        UserAccount user = userRepository.findByUsername(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // If user has no contacts, return empty list
        if (user.getContacts() == null || user.getContacts().isEmpty()) {
            return new ArrayList<>();
        }

        // Fetch all users whose emails are in the contacts list
        return userRepository.findAllByEmailIn(user.getContacts());
    }

    public void updateUserStatus(String email, String status) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(status);
        userRepository.save(user);

        simpMessagingTemplate.convertAndSend("/topic/user-status", Map.of(
                "email" , email,
                "status" , status
        ));
    }
}
