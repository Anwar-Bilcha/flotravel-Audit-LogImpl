package com.flotravel.auditlog.util;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtils {

    public static String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                // Usually the username or userId is set as the principal
                return authentication.getName();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "anonymous";
    }

    public static String getCurrentUserDisplayName() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                // If principal is a UserDetails or a Map from JWT claims
                return principal.toString(); // fallback
            }
        } catch (Exception ex) { }
        return "anonymous";
    }
}
