package com.example.IronWall.Service;

import com.example.IronWall.Entities.Message;
import com.example.IronWall.Repository.MessageRepository;
import com.example.IronWall.Repository.UserRepository;
import com.example.IronWall.Utils.CryptoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepo;
    private final UserRepository userRepo;

    public Message saveMessage(Message message) throws Exception {
        System.out.println("Receiver ID: " + message.getReceiverId());

        String receiverTotp = userRepo.findByEmail(message.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"))
                .getTotpSecret();

        message.setContent(CryptoUtils.encrypt(message.getContent(), receiverTotp));
        message.setStatus("SENT");
        return messageRepo.save(message);
    }

    public String decryptMessage(Message message, String receiverId) throws Exception {
        String totp = userRepo.findByUsername(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"))
                .getTotpSecret();
        return CryptoUtils.decrypt(message.getContent(), totp);
    }
}
