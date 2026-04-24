package com.areainsider.service;

import com.areainsider.dto.request.UpdateProfileRequest;
import com.areainsider.dto.response.UserResponse;
import com.areainsider.enums.UserRole;
import com.areainsider.exception.BadRequestException;
import com.areainsider.exception.ResourceNotFoundException;
import com.areainsider.exception.UnauthorizedException;
import com.areainsider.model.User;
import com.areainsider.repository.UserRepository;
import com.areainsider.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==================== EXISTING METHODS ====================

    public UserResponse getCurrentUserProfile() {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserResponse.fromUser(user);
    }

    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserResponse.fromUser(user);
    }

    public User getUserEntity(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    public UserResponse updateProfile(UpdateProfileRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        User savedUser = userRepository.save(user);
        return UserResponse.fromUser(savedUser);
    }

    public UserResponse updateProfileImage(String imageUrl) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setProfileImage(imageUrl);
        User savedUser = userRepository.save(user);
        return UserResponse.fromUser(savedUser);
    }

    public void changePassword(String currentPassword, String newPassword) {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (newPassword == null || newPassword.length() < 6) {
            throw new BadRequestException("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void deactivateAccount() {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new UnauthorizedException("Please login");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setActive(false);
        userRepository.save(user);
    }

    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    // ==================== NEW ADMIN METHODS ====================

    /**
     * Search user by email (Admin only)
     */
    public UserResponse searchByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email is required");
        }

        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        return UserResponse.fromUser(user);
    }

    /**
     * Update user role (Admin only)
     */
    public UserResponse updateUserRole(String userId, String newRole) {
        if (newRole == null || newRole.isBlank()) {
            throw new BadRequestException("Role is required");
        }

        // Validate role
        UserRole role;
        try {
            role = UserRole.valueOf(newRole.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    "Invalid role: " + newRole + ". Must be USER, STAFF, or ADMIN");
        }

        // Prevent creating another ADMIN
        if (role == UserRole.ADMIN) {
            throw new BadRequestException("Cannot assign ADMIN role through this endpoint");
        }

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Prevent modifying another ADMIN
        if (user.getRole() == UserRole.ADMIN) {
            throw new BadRequestException("Cannot modify another ADMIN's role");
        }

        // Prevent modifying yourself
        String currentUserId = SecurityUtils.getCurrentUserId();
        if (user.getId().equals(currentUserId)) {
            throw new BadRequestException("Cannot change your own role");
        }

        // Update role
        user.setRole(role);
        User savedUser = userRepository.save(user);

        return UserResponse.fromUser(savedUser);
    }

    /**
     * Get all staff members (Admin only)
     */
    public List<UserResponse> getAllStaff() {
        List<User> staffMembers = userRepository.findByRole(UserRole.STAFF);
        return staffMembers.stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }
}