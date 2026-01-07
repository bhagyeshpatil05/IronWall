package com.example.IronWall.Repository;

import com.example.IronWall.Entities.UserAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<UserAccount, String> {
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByEmail(String email);
    List<UserAccount> findAllByStatus(String status);
    void deleteByEmail(String email);
    List<UserAccount> findAllByEmailIn(List<String> emails);

}
