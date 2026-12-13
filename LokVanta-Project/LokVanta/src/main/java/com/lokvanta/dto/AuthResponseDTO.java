
package com.lokvanta.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lokvanta.model.UserType;

public class AuthResponseDTO {

    private Long id;
    private String name;
    private String email;
    private UserType userType;
    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String contractorId;

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(
            Long id,
            String name,
            String email,
            UserType userType,
            String message) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.userType = userType;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getContractorId() {
        return contractorId;
    }

    public void setContractorId(String contractorId) {
        this.contractorId = contractorId;
    }
}
