package com.areainsider.repository;

import com.areainsider.enums.UserRole;
import com.areainsider.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // Find by email
    Optional<User> findByEmail(String email);

    // Check if email exists
    boolean existsByEmail(String email);

    // ✅ ADD THIS — Check if phone exists
    boolean existsByPhone(String phone);

    // Find by role
    List<User> findByRole(UserRole role);

    // Optional: Find by phone
    Optional<User> findByPhone(String phone);
}