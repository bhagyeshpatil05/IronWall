package com.example.IronWall.Controller;

import com.example.IronWall.Entities.UserAccount;
import com.example.IronWall.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/rejected")
    public ResponseEntity<List<UserAccount>> getRejectedUsers() {
        return ResponseEntity.ok(userService.getRejectedUsers());
    }

    @GetMapping("/active")
    public ResponseEntity<List<UserAccount>> getActiveUsers() {
        return ResponseEntity.ok(userService.getActiveUsers());
    }

    @GetMapping("/pending")
    public ResponseEntity<List<UserAccount>> getPendingUsers() {
        return ResponseEntity.ok(userService.getPendingUsers());
    }

    @GetMapping("/blocked")
    public ResponseEntity<List<UserAccount>> getBlockedUsers() {
        return ResponseEntity.ok(userService.getBlockedUsers());
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserAccount>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    @GetMapping("/hii")
    public String hii() {
        return "Hii";
    }

    @PostMapping
    public ResponseEntity<UserAccount> createUser(@RequestBody UserAccount user) {
        UserAccount savedUser = userService.save(user);
        return ResponseEntity.ok(savedUser);
    }

    @PutMapping("/block/{email}")
    public ResponseEntity<UserAccount> blockUser(@PathVariable String email) {
        UserAccount blockedUser = userService.blockUser(email);
        userService.updateUserStatus(email, "BLOCKED");
        return ResponseEntity.ok(blockedUser);
    }

    @PutMapping("/restore/{email}")
    public ResponseEntity<UserAccount> restoreUser(@PathVariable String email) {
        UserAccount restoredUser = userService.restoreUser(email);
        return ResponseEntity.ok(restoredUser);
    }

    @PutMapping("/reject/{email}")
    public ResponseEntity<Void> removeUser(@PathVariable String email) {
        userService.removeUser(email);
        return ResponseEntity.ok().build();
    }


    @PutMapping("/approve_user/{email}")
    public ResponseEntity<UserAccount> approveUser(@PathVariable String email) {
        UserAccount approvedUser = userService.approveUser(email);
        return ResponseEntity.ok(approvedUser);
    }

    @PostMapping("/add-contact")
    public ResponseEntity<UserAccount> addContact(
            @RequestParam("name") String name,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("role") String role,
            @RequestParam(value = "photo", required = false) MultipartFile photo
    ) {
        UserAccount savedContact = userService.addContact(name, phoneNumber, role, photo);
        return ResponseEntity.ok(savedContact);
    }
    @GetMapping("/contacts/{email}")
    public ResponseEntity<List<UserAccount>> getUserContacts(@PathVariable String email) {
        List<UserAccount> contacts = userService.getContactsOfUser(email);
        return ResponseEntity.ok(contacts);
    }

    @PutMapping("/update-status/{email}")
    public ResponseEntity<Map<String, String>> updateStatus(
            @PathVariable String email,
            @RequestParam("status") String status
    ) {
        userService.updateUserStatus(email, status);
        return ResponseEntity.ok(Map.of("message", "User status updated successfully"));
    }
/// ///

}
