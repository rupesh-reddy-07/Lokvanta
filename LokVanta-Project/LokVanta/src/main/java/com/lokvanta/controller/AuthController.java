
package com.lokvanta.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lokvanta.dto.AuthResponseDTO;
import com.lokvanta.dto.CitizenRegisterRequestDTO;
import com.lokvanta.dto.ContractorRegisterRequestDTO;
import com.lokvanta.dto.LoginRequestDTO;
import com.lokvanta.dto.OfficialRegisterRequestDTO;
import com.lokvanta.dto.UserProfileResponseDTO;
import com.lokvanta.model.User;
import com.lokvanta.model.UserType;
import com.lokvanta.service.UserService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // 1. Citizen registration
    // POST /api/auth/register/citizen
    @PostMapping("/register/citizen")
    public ResponseEntity<AuthResponseDTO> registerCitizen(
            @RequestBody CitizenRegisterRequestDTO request) {

        User user = userService.registerCitizen(request);

        AuthResponseDTO response = buildAuthResponse(
                user, "Citizen registered successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Contractor registration
    // POST /api/auth/register/contractor
    @PostMapping("/register/contractor")
    public ResponseEntity<AuthResponseDTO> registerContractor(
            @RequestBody ContractorRegisterRequestDTO request) {

        User user = userService.registerContractor(request);

        AuthResponseDTO response = buildAuthResponse(
                user, "Contractor registered successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 3. Official registration
    // POST /api/auth/register/official
    @PostMapping("/register/official")
    public ResponseEntity<AuthResponseDTO> registerOfficial(
            @RequestBody OfficialRegisterRequestDTO request) {

        User user = userService.registerOfficial(request);

        AuthResponseDTO response = buildAuthResponse(
                user, "Official registered successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 4. Login
    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @RequestBody LoginRequestDTO request,
            HttpSession session) {

        // Verify email and password
        AuthResponseDTO response = userService.login(request);

        // Store logged-in user's information in the session
        session.setAttribute("userId", response.getId());
        session.setAttribute("userType", response.getUserType());

        return ResponseEntity.ok(response);
    }
    
    //LogOut
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {

        // Destroy the current user's session
        session.invalidate();

        return ResponseEntity.ok("Logged out successfully");
    }

    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpSession session) {

        // Check whether the user is logged in
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(401)
                    .body("Please login first");
        }

        // Retrieve the user's profile from the database
        UserProfileResponseDTO profile =
                userService.getUserProfile(userId);

        return ResponseEntity.ok(profile);
    }
    
    
    // Build response without exposing the password
    private AuthResponseDTO buildAuthResponse(
            User user, String message) {

        AuthResponseDTO response = new AuthResponseDTO();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setUserType(user.getUserType());
        response.setMessage(message);

        // Contractor ID should appear only for contractors.
        if (user.getUserType() == UserType.CONTRACTOR) {
            response.setContractorId(user.getContractorId());
        }

        return response;
    }
}
