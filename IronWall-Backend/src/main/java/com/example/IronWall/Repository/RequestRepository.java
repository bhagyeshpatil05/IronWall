package com.example.IronWall.Repository;

import com.example.IronWall.Entities.Request;
import com.example.IronWall.Entities.UserAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RequestRepository extends MongoRepository<Request, String> {
    Optional<Request> findByEmail(String email);
    List<Request> findByStatus(String pending);
}
