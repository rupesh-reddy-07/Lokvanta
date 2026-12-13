
package com.lokvanta.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "issue_reports")
public class IssueReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Citizen who submitted the report.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    private User citizen;

    // Official selected by the Citizen.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "official_id", nullable = false)
    private User official;

    // Contractor assigned by the Official.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contractor_id")
    private User contractor;

    // Issue details.
    @Column(nullable = false)
    private String issueCategory;

    // Used only when issueCategory is Other.
    private String otherCategory;

    @Column(nullable = false)
    private String priority;

    @Column(nullable = false, length = 2000)
    private String description;

    // Issue address.
    private String houseBuilding;

    @Column(nullable = false)
    private String streetRoad;

    @Column(nullable = false)
    private String areaLocality;

    private String landmark;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false, length = 6)
    private String pinCode;

    // Initial complaint status.
    @Column(nullable = false)
    private String status = "SUBMITTED";
    

    // Contractor work progress status.
    @Column(nullable = false)
    private String workStatus = "NOT_STARTED";

    // Contractor's progress description.
    @Column(length = 2000)
    private String workDescription;

    // Date when contractor submits work for verification.
    private LocalDateTime workCompletedAt;
    
 // Official verification decision.
    @Column(nullable = false)
    private String verificationStatus = "PENDING";

    // Official feedback or rejection reason.
    @Column(length = 2000)
    private String verificationRemarks;

    // Date when Official verifies the work.
    private LocalDateTime verifiedAt;


    // Complaint submission date.
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public IssueReport() {
    }

    public Long getId() {
        return id;
    }

    public User getCitizen() {
        return citizen;
    }

    public void setCitizen(User citizen) {
        this.citizen = citizen;
    }

    public User getOfficial() {
        return official;
    }

    public void setOfficial(User official) {
        this.official = official;
    }

    // Contractor relationship
    public User getContractor() {
        return contractor;
    }

    public void setContractor(User contractor) {
        this.contractor = contractor;
    }

    public String getIssueCategory() {
        return issueCategory;
    }

    public void setIssueCategory(String issueCategory) {
        this.issueCategory = issueCategory;
    }

    public String getOtherCategory() {
        return otherCategory;
    }

    public void setOtherCategory(String otherCategory) {
        this.otherCategory = otherCategory;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHouseBuilding() {
        return houseBuilding;
    }

    public void setHouseBuilding(String houseBuilding) {
        this.houseBuilding = houseBuilding;
    }

    public String getStreetRoad() {
        return streetRoad;
    }

    public void setStreetRoad(String streetRoad) {
        this.streetRoad = streetRoad;
    }

    public String getAreaLocality() {
        return areaLocality;
    }

    public void setAreaLocality(String areaLocality) {
        this.areaLocality = areaLocality;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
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

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    

    public String getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }

    public String getWorkDescription() {
        return workDescription;
    }

    public void setWorkDescription(String workDescription) {
        this.workDescription = workDescription;
    }

    public LocalDateTime getWorkCompletedAt() {
        return workCompletedAt;
    }

    public void setWorkCompletedAt(LocalDateTime workCompletedAt) {
        this.workCompletedAt = workCompletedAt;
    }
    
    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getVerificationRemarks() {
        return verificationRemarks;
    }

    public void setVerificationRemarks(String verificationRemarks) {
        this.verificationRemarks = verificationRemarks;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

}
