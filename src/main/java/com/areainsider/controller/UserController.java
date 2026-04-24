package com.areainsider.controller;

import com.areainsider.dto.request.UpdateProfileRequest;
import com.areainsider.dto.response.ApiResponse;
import com.areainsider.dto.response.UserResponse;
import com.areainsider.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ==================== EXISTING ENDPOINTS ====================

    @GetMapping("/profile")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        UserResponse userResponse = userService.getCurrentUserProfile();
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "Profile retrieved successfully")
        );
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable String userId) {
        UserResponse userResponse = userService.getUserById(userId);
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "User retrieved successfully")
        );
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        UserResponse userResponse = userService.updateProfile(request);
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "Profile updated successfully")
        );
    }

    @PatchMapping("/profile/image")
    @Operation(summary = "Update profile image")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfileImage(
            @RequestBody Map<String, String> request) {
        String imageUrl = request.get("imageUrl");
        UserResponse userResponse = userService.updateProfileImage(imageUrl);
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "Profile image updated successfully")
        );
    }

    @PatchMapping("/change-password")
    @Operation(summary = "Change password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody Map<String, String> request) {
        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");
        userService.changePassword(currentPassword, newPassword);
        return ResponseEntity.ok(
                ApiResponse.success("Password changed successfully")
        );
    }

    @DeleteMapping("/deactivate")
    @Operation(summary = "Deactivate account")
    public ResponseEntity<ApiResponse<String>> deactivateAccount() {
        userService.deactivateAccount();
        return ResponseEntity.ok(
                ApiResponse.success("Account deactivated successfully")
        );
    }

    @GetMapping("/check-email")
    @Operation(summary = "Check email availability")
    public ResponseEntity<ApiResponse<Boolean>> checkEmail(
            @RequestParam String email) {
        boolean exists = userService.emailExists(email);
        return ResponseEntity.ok(
                ApiResponse.success(!exists, exists ? "Email already registered" : "Email available")
        );
    }

    // ==================== NEW ADMIN ENDPOINTS ====================

    /**
     * Search user by email (Admin only)
     */
    @GetMapping("/admin/search")
    @Operation(summary = "Search user by email", description = "Admin searches user by email to manage roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> searchUserByEmail(
            @RequestParam String email) {
        UserResponse userResponse = userService.searchByEmail(email);
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "User found")
        );
    }

    /**
     * Update user role (Admin only) — Promote/Demote
     */
    @PatchMapping("/admin/{userId}/role")
    @Operation(summary = "Update user role", description = "Admin can promote user to STAFF or demote back to USER")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable String userId,
            @RequestBody Map<String, String> request) {
        String newRole = request.get("role");
        UserResponse userResponse = userService.updateUserRole(userId, newRole);
        return ResponseEntity.ok(
                ApiResponse.success(userResponse, "User role updated successfully")
        );
    }

    /**
     * Get all staff members (Admin only)
     */
    @GetMapping("/admin/staff")
    @Operation(summary = "Get all staff members", description = "List all users with STAFF role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllStaff() {
        List<UserResponse> staffList = userService.getAllStaff();
        return ResponseEntity.ok(
                ApiResponse.success(staffList, "Staff list retrieved successfully")
        );
    }
}