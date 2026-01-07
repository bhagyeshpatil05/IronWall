package com.example.IronWall.Repository;

import com.example.IronWall.Entities.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {
    List<Message> findBySenderIdAndReceiverIdOrderByTimestamp(String senderId, String receiverId);
    @Query("{$or: [" +
            "  { $and: [ { 'senderId': ?0 }, { 'receiverId': ?1 } ] }, " +
            "  { $and: [ { 'senderId': ?1 }, { 'receiverId': ?0 } ] } " +
            "]}")
    List<Message> findChatBetweenUsers(String user1, String user2);
}

