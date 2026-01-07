package com.example.IronWall.Controller;

import com.example.IronWall.Entities.Message;
import com.example.IronWall.Repository.MessageRepository;
import com.example.IronWall.Service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageRepository messageRepo;

    // ✅ Real-time WebSocket endpoint
    @MessageMapping("/send")
    public void sendMessage(@Payload Message message) {
        try {
            // Save encrypted message in DB
            Message saved = chatService.saveMessage(message);

            // Decrypt for receiver before sending (so UI gets plaintext)
            try {
                String decryptedForReceiver = chatService.decryptMessage(saved, saved.getReceiverId());
                saved.setContent(decryptedForReceiver);
            } catch (Exception e) {
                saved.setContent("[Decryption failed]");
            }

            // ✅ Send decrypted message to receiver
            messagingTemplate.convertAndSend(
                    "/topic/messages/" + saved.getReceiverId(),
                    saved
            );

            // ✅ Also send decrypted copy to sender (so sender sees it immediately)
            messagingTemplate.convertAndSend(
                    "/topic/messages/" + saved.getSenderId(),
                    saved
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ REST endpoint for decrypting specific message
    @PostMapping("/chat/decrypt")
    @ResponseBody
    public Map<String, String> decryptMessage(@RequestBody DecryptRequest request) {
        try {
            Message message = messageRepo.findById(request.getMessageId())
                    .orElseThrow(() -> new RuntimeException("Message not found"));

            String decrypted = chatService.decryptMessage(message, request.getReceiverId());
            return Map.of("content", decrypted);
        } catch (Exception e) {
            return Map.of("content", "Decryption failed: " + e.getMessage());
        }
    }

    // ✅ REST endpoint for chat history between two users
    @GetMapping("/chat/history/{user1}/{user2}")
    @ResponseBody
    public List<Message> getChatHistory(
            @PathVariable String user1,
            @PathVariable String user2) {

        // Fetch both directions
        List<Message> messages = messageRepo.findChatBetweenUsers(user1, user2);

        // Decrypt each message for the requesting user
        for (Message msg : messages) {
            try {
                String decryptWithUserId = msg.getReceiverId().equals(user1)
                        ? user1
                        : msg.getReceiverId();
                String decrypted = chatService.decryptMessage(msg, decryptWithUserId);
                msg.setContent(decrypted);
            } catch (Exception e) {
                msg.setContent("[Decryption failed]");
            }
        }

        // Sort messages by time
        messages.sort(Comparator.comparing(Message::getTimestamp));
        return messages;
    }
}

// DTO class for decryption request
class DecryptRequest {
    private String messageId;
    private String receiverId;

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
}
