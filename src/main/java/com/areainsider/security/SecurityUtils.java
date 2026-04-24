package com.areainsider.security;

import com.areainsider.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    // Private constructor to prevent instantiation
    private SecurityUtils() {}

    // Get current authenticated user
    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetailsService.CustomUserDetails) {
            return ((CustomUserDetailsService.CustomUserDetails) principal).getUser();
        }

        return null;
    }

    // Get current user ID
    public static String getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    // Get current user email
    public static String getCurrentUserEmail() {
        User user = getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    // Check if user is authenticated
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && !(authentication.getPrincipal() instanceof String);
    }

    // Check if current user is admin
    public static boolean isAdmin() {
        User user = getCurrentUser();
        return user != null && user.getRole().name().equals("ADMIN");
    }

    // Check if current user is the owner of a resource
    public static boolean isOwner(String userId) {
        String currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }

    // Check if user is owner or admin
    public static boolean isOwnerOrAdmin(String userId) {
        return isOwner(userId) || isAdmin();
    }
}