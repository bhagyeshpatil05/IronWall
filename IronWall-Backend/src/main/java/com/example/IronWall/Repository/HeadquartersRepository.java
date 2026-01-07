package com.example.IronWall.Repository;

import com.example.IronWall.Entities.Headquarters;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HeadquartersRepository extends MongoRepository<Headquarters, String> {
    Optional<Headquarters> findByUsername(String username);
    boolean existsByUsername(String username);
}
