
package com.lokvanta.service;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.lokvanta.dto.AuthResponseDTO;
import com.lokvanta.dto.CitizenRegisterRequestDTO;
import com.lokvanta.dto.ContractorRegisterRequestDTO;
import com.lokvanta.dto.LoginRequestDTO;
import com.lokvanta.dto.OfficialRegisterRequestDTO;
import com.lokvanta.dto.UserProfileResponseDTO;
import com.lokvanta.exception.ResourceNotFoundException;
import com.lokvanta.model.User;
import com.lokvanta.model.UserType;
import com.lokvanta.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

   
    // 1. CITIZEN REGISTRATION

    public User registerCitizen(CitizenRegisterRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration request cannot be empty");
        }

        validateRequired(request.getName(), "Name is required");
        validateEmail(request.getEmail());
        validateRequired(
                request.getPhoneNumber(), "Phone number is required");
        validatePassword(request.getPassword());
        validateReEnterPassword(
                request.getPassword(), request.getReEnterPassword());
        validateRequired(request.getCity(), "City is required");
        validateRequired(request.getState(), "State is required");
        validateRequired(request.getAddress(), "Address is required");
        validateTerms(request.getTermsAccepted());

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPhoneNumber(request.getPhoneNumber().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUserType(UserType.CITIZEN);

        user.setCity(request.getCity().trim());
        user.setState(request.getState().trim());
        user.setAddress(request.getAddress().trim());

        user.setTermsAccepted(true);

        return userRepository.save(user);
    }

   
    // 2. CONTRACTOR REGISTRATION



	public User registerContractor(
	        ContractorRegisterRequestDTO request) {
	
	    if (request == null) {
	        throw new IllegalArgumentException(
	                "Registration request cannot be empty");
	    }
	
	    validateRequired(
	            request.getContractorName(),
	            "Contractor name is required");
	
	    validateEmail(request.getBusinessEmail());
	
	    validateRequired(
	            request.getBusinessPhoneNumber(),
	            "Business phone number is required");
	
	    validateRequired(
	            request.getContractorSpecialization(),
	            "Contractor specialization is required");
	
	    validatePassword(request.getPassword());
	
	    validateReEnterPassword(
	            request.getPassword(),
	            request.getReEnterPassword());
	
	    validateTerms(request.getTermsAccepted());
	
	    String email = normalizeEmail(request.getBusinessEmail());
	
	    if (userRepository.existsByEmail(email)) {
	        throw new IllegalArgumentException(
	                "An account with this business email already exists");
	    }
	
	    User user = new User();
	
	    user.setName(request.getContractorName().trim());
	    user.setContractorName(request.getContractorName().trim());
	    user.setEmail(email);
	    user.setPhoneNumber(request.getBusinessPhoneNumber().trim());
	    user.setPassword(passwordEncoder.encode(request.getPassword()));
	    user.setUserType(UserType.CONTRACTOR);
	
	    user.setContractorId(generateContractorId());
	
	    // Save contractor specialization
	    user.setContractorSpecialization(
	            request.getContractorSpecialization().trim());
	
	    user.setTermsAccepted(true);
	
	    return userRepository.save(user);
	}



    // 3. OFFICIAL REGISTRATION

    public User registerOfficial(OfficialRegisterRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration request cannot be empty");
        }

        validateRequired(request.getName(), "Official name is required");
        validateEmail(request.getGovernmentEmail());
        validateRequired(request.getDepartment(), "Department is required");
        validateRequired(request.getEmployeeId(), "Employee ID is required");
        validatePassword(request.getPassword());
        validateReEnterPassword(
                request.getPassword(), request.getReEnterPassword());
        validateTerms(request.getTermsAccepted());

        String email = normalizeEmail(request.getGovernmentEmail());
        String employeeId = request.getEmployeeId().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this government email already exists");
        }

        if (userRepository.existsByEmployeeId(employeeId)) {
            throw new IllegalArgumentException(
                    "This employee ID is already registered");
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUserType(UserType.OFFICIAL);

        user.setDepartment(request.getDepartment().trim());
        user.setEmployeeId(employeeId);

        user.setTermsAccepted(true);

        return userRepository.save(user);
    }

   
    // 4. LOGIN

    public AuthResponseDTO login(LoginRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Login request cannot be empty");
        }

        validateRequired(request.getEmail(), "Email is required");
        validateRequired(request.getPassword(), "Password is required");

        String email = normalizeEmail(request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        AuthResponseDTO response = new AuthResponseDTO();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setUserType(user.getUserType());
        response.setMessage("Login successful");

        if (user.getUserType() == UserType.CONTRACTOR) {
            response.setContractorId(user.getContractorId());
        }

        return response;
    }


    // 5. GET USER PROFILE

    public UserProfileResponseDTO getUserProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId));

        UserProfileResponseDTO response = new UserProfileResponseDTO();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setUserType(user.getUserType());
        response.setPhoneNumber(user.getPhoneNumber());

        // Citizen details
        response.setCity(user.getCity());
        response.setState(user.getState());
        response.setAddress(user.getAddress());

        // Contractor details
        response.setContractorName(user.getContractorName());
        response.setContractorId(user.getContractorId());

        // Official details
        response.setDepartment(user.getDepartment());
        response.setEmployeeId(user.getEmployeeId());

        response.setMessage("User profile retrieved successfully");

        return response;
    }
    

 // 6.Get all registered Officials
    public List<UserProfileResponseDTO> getAllOfficials() {

        // Fetch only OFFICIAL users from the database.
        List<User> officials =
                userRepository.findAllByUserType(UserType.OFFICIAL);

        // Convert User entities into response DTOs.
        return officials.stream()
                .map(user -> {

                    UserProfileResponseDTO response =
                            new UserProfileResponseDTO();

                    response.setId(user.getId());
                    response.setName(user.getName());
                    response.setEmail(user.getEmail());
                    response.setUserType(user.getUserType());
                    response.setDepartment(user.getDepartment());
                    response.setEmployeeId(user.getEmployeeId());

                    return response;
                })
                .toList();
    }

    
    // 7. VALIDATION HELPER METHODS

    private void validateRequired(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateEmail(String email) {

        validateRequired(email, "Email is required");

        String normalizedEmail = normalizeEmail(email);

        Pattern emailPattern = Pattern.compile(
                "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
                Pattern.CASE_INSENSITIVE);

        if (!emailPattern.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address");
        }
    }

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }
    }

    private void validateReEnterPassword(
            String password, String reEnterPassword) {

        if (reEnterPassword == null || reEnterPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please re-enter your password");
        }

        if (!password.equals(reEnterPassword)) {
            throw new IllegalArgumentException(
                    "Password and re-entered password do not match");
        }
    }

    private void validateTerms(Boolean termsAccepted) {

        if (!Boolean.TRUE.equals(termsAccepted)) {
            throw new IllegalArgumentException(
                    "You must accept the terms and conditions");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateContractorId() {

        String contractorId;

        do {
            contractorId = "CON-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);

        } while (userRepository.existsByContractorId(contractorId));

        return contractorId;
    }
}
