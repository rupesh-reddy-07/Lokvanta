
package com.lokvanta.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

import com.lokvanta.dto.UserProfileResponseDTO;
import com.lokvanta.model.UserType;
import com.lokvanta.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get a user's profile by ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponseDTO> getUserProfile(
            @PathVariable Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be a positive number");
        }

        UserProfileResponseDTO profile =
                userService.getUserProfile(userId);

        return ResponseEntity.ok(profile);
    }

    // Get all registered officials (Citizens only)
    @GetMapping("/officials")
    public ResponseEntity<?> getOfficials(HttpSession session) {

        // Check whether a user is logged in.
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        // Retrieve the logged-in user's profile.
        UserProfileResponseDTO profile =
                userService.getUserProfile(userId);

        // Only Citizens can access the Officials list.
        if (profile.getUserType() != UserType.CITIZEN) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Citizens can view registered officials.");
        }

        // Return the registered Officials list.
        List<UserProfileResponseDTO> officials =
                userService.getAllOfficials();

        return ResponseEntity.ok(officials);
    }
}
