
package com.lokvanta.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lokvanta.model.UserType;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileResponseDTO {

    private Long id;
    private String name;
    private String email;
    private UserType userType;
    private String phoneNumber;

    private String city;
    private String state;
    private String address;

    // Contractor details
    private String contractorName;
    private String contractorId;
    private String contractorSpecialization;

    // Official details
    private String department;
    private String employeeId;

    private String message;

    public UserProfileResponseDTO() {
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Contractor name
    public String getContractorName() {
        return contractorName;
    }

    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }

    // Contractor ID
    public String getContractorId() {
        return contractorId;
    }

    public void setContractorId(String contractorId) {
        this.contractorId = contractorId;
    }

    // Contractor specialization
    public String getContractorSpecialization() {
        return contractorSpecialization;
    }

    public void setContractorSpecialization(String contractorSpecialization) {
        this.contractorSpecialization = contractorSpecialization;
    }

    // Official department
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // Official employee ID
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
