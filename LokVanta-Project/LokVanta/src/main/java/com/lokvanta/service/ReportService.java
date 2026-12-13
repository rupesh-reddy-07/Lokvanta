
package com.lokvanta.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.dto.ReportResponseDTO;
import com.lokvanta.dto.UserProfileResponseDTO;
import com.lokvanta.model.IssueReport;
import com.lokvanta.model.User;
import com.lokvanta.model.UserType;
import com.lokvanta.repository.IssueReportRepository;
import com.lokvanta.repository.UserRepository;

@Service
public class ReportService {

    private final IssueReportRepository issueReportRepository;
    private final UserRepository userRepository;

    public ReportService(
            IssueReportRepository issueReportRepository,
            UserRepository userRepository) {

        this.issueReportRepository = issueReportRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // 1. SUBMIT A NEW REPORT
    // ==========================================

    public IssueReport submitReport(ReportRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Report details are required");
        }

        User citizen = userRepository.findById(request.getCitizenId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Citizen not found"));

        if (citizen.getUserType() != UserType.CITIZEN) {
            throw new IllegalArgumentException(
                    "Only Citizens can submit reports");
        }

        String officialEmail = request.getOfficialEmail();

        if (officialEmail == null || officialEmail.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Official email is required");
        }

        User official = userRepository.findByEmail(
                officialEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No registered Official found with this email"));

        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException(
                    "The provided email does not belong to an Official");
        }

        requireText(request.getIssueCategory(), "Issue category");
        requireText(request.getPriority(), "Priority");
        requireText(request.getDescription(), "Description");
        requireText(request.getStreetRoad(), "Street/Road");
        requireText(request.getAreaLocality(), "Area/Locality");
        requireText(request.getCity(), "City");
        requireText(request.getState(), "State");
        requireText(request.getPinCode(), "PIN code");

        if ("Other".equalsIgnoreCase(request.getIssueCategory().trim())) {
            requireText(
                    request.getOtherCategory(),
                    "Please specify the issue category");
        }

        String priority = request.getPriority()
                .trim().toUpperCase(Locale.ROOT);

        if (!priority.equals("LOW")
                && !priority.equals("MEDIUM")
                && !priority.equals("HIGH")) {

            throw new IllegalArgumentException(
                    "Priority must be Low, Medium, or High");
        }

        if (!request.getPinCode().trim().matches("[0-9]{6}")) {
            throw new IllegalArgumentException(
                    "PIN code must contain exactly 6 digits");
        }

        IssueReport report = new IssueReport();

        report.setCitizen(citizen);
        report.setOfficial(official);

        report.setIssueCategory(request.getIssueCategory().trim());

        if ("Other".equalsIgnoreCase(request.getIssueCategory().trim())) {
            report.setOtherCategory(request.getOtherCategory().trim());
        } else {
            report.setOtherCategory(null);
        }

        report.setPriority(priority);
        report.setDescription(request.getDescription().trim());

        report.setHouseBuilding(request.getHouseBuilding());
        report.setStreetRoad(request.getStreetRoad().trim());
        report.setAreaLocality(request.getAreaLocality().trim());
        report.setLandmark(request.getLandmark());

        report.setCity(request.getCity().trim());
        report.setState(request.getState().trim());
        report.setPinCode(request.getPinCode().trim());

        return issueReportRepository.save(report);
    }


    // ==========================================
    // 2. VALIDATE REQUIRED TEXT FIELDS
    // ==========================================

    private void requireText(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required");
        }
    }


    // ==========================================
    // 3. GET REPORTS FOR AN OFFICIAL
    // ==========================================

    public List<ReportResponseDTO> getReportsForOfficial(Long officialId) {

        User official = userRepository.findById(officialId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Official not found"));

        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException(
                    "User is not an Official");
        }

        List<IssueReport> reports =
                issueReportRepository.findByOfficial_Id(officialId);

        List<ReportResponseDTO> response = new ArrayList<>();

        for (IssueReport report : reports) {

            ReportResponseDTO dto = new ReportResponseDTO();

            dto.setReportId(report.getId());
            dto.setIssueCategory(report.getIssueCategory());
            dto.setPriority(report.getPriority());
            dto.setDescription(report.getDescription());

            dto.setHouseBuilding(report.getHouseBuilding());
            dto.setStreetRoad(report.getStreetRoad());
            dto.setAreaLocality(report.getAreaLocality());
            dto.setLandmark(report.getLandmark());

            dto.setCity(report.getCity());
            dto.setState(report.getState());
            dto.setPinCode(report.getPinCode());

            dto.setStatus(report.getStatus());
            dto.setCreatedAt(report.getCreatedAt());
            
         // Contractor work progress details
            dto.setWorkStatus(report.getWorkStatus());
            dto.setWorkDescription(report.getWorkDescription());
            dto.setWorkCompletedAt(report.getWorkCompletedAt());

            // Official verification details
            dto.setVerificationStatus(report.getVerificationStatus());
            dto.setVerificationRemarks(report.getVerificationRemarks());
            dto.setVerifiedAt(report.getVerifiedAt());

            dto.setCitizenName(report.getCitizen().getName());
            dto.setCitizenEmail(report.getCitizen().getEmail());

            response.add(dto);
        }

        return response;
    }


    // ==========================================
    // 4. GET DETAILS OF ONE COMPLAINT
    // ==========================================

    @Transactional(readOnly = true)
    public ReportResponseDTO getComplaintDetails(
            Long reportId, Long officialId) {

        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        if (report.getOfficial() == null ||
                !report.getOfficial().getId().equals(officialId)) {

            throw new IllegalArgumentException(
                    "You are not authorized to view this complaint");
        }

        ReportResponseDTO dto = new ReportResponseDTO();

        dto.setReportId(report.getId());
        dto.setIssueCategory(report.getIssueCategory());
        dto.setPriority(report.getPriority());
        dto.setDescription(report.getDescription());

        dto.setHouseBuilding(report.getHouseBuilding());
        dto.setStreetRoad(report.getStreetRoad());
        dto.setAreaLocality(report.getAreaLocality());
        dto.setLandmark(report.getLandmark());

        dto.setCity(report.getCity());
        dto.setState(report.getState());
        dto.setPinCode(report.getPinCode());

        dto.setStatus(report.getStatus());
        dto.setCreatedAt(report.getCreatedAt());

        dto.setCitizenName(report.getCitizen().getName());
        dto.setCitizenEmail(report.getCitizen().getEmail());

        User contractor = report.getContractor();

        if (contractor != null) {
            dto.setContractorId(contractor.getId());
            dto.setContractorName(contractor.getContractorName());
        }

        dto.setWorkStatus(report.getWorkStatus());
        dto.setWorkDescription(report.getWorkDescription());
        dto.setWorkCompletedAt(report.getWorkCompletedAt());
        dto.setVerificationStatus(report.getVerificationStatus());
        dto.setVerificationRemarks(report.getVerificationRemarks());
        dto.setVerifiedAt(report.getVerifiedAt());

        return dto;
    }


    // ==========================================
    // 5. GET REPORTS FOR A CITIZEN
    // ==========================================

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> getReportsForCitizen(Long citizenId) {

        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Citizen not found"));

        if (citizen.getUserType() != UserType.CITIZEN) {
            throw new IllegalArgumentException("User is not a Citizen");
        }

        List<IssueReport> reports =
                issueReportRepository.findByCitizen_Id(citizenId);

        List<ReportResponseDTO> response = new ArrayList<>();

        for (IssueReport report : reports) {

            ReportResponseDTO dto = new ReportResponseDTO();

            dto.setReportId(report.getId());
            dto.setIssueCategory(report.getIssueCategory());
            dto.setPriority(report.getPriority());
            dto.setDescription(report.getDescription());

            dto.setHouseBuilding(report.getHouseBuilding());
            dto.setStreetRoad(report.getStreetRoad());
            dto.setAreaLocality(report.getAreaLocality());
            dto.setLandmark(report.getLandmark());

            dto.setCity(report.getCity());
            dto.setState(report.getState());
            dto.setPinCode(report.getPinCode());

            dto.setStatus(report.getStatus());
            dto.setCreatedAt(report.getCreatedAt());

            dto.setCitizenName(report.getCitizen().getName());
            dto.setCitizenEmail(report.getCitizen().getEmail());
            
            User contractor = report.getContractor();

            if (contractor != null) {
                dto.setContractorId(contractor.getId());
                dto.setContractorName(contractor.getContractorName());
                dto.setWorkStatus(report.getWorkStatus());
                dto.setVerificationStatus(report.getVerificationStatus());
            }

            response.add(dto);
        }

        return response;
    }


    // ==========================================
    // GET REPORTS ASSIGNED TO A CONTRACTOR
    // ==========================================

    public List<ReportResponseDTO> getReportsForContractor(
            Long contractorId) {

        User contractor = userRepository.findById(contractorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Contractor not found"));

        if (contractor.getUserType() != UserType.CONTRACTOR) {
            throw new IllegalArgumentException(
                    "User is not a Contractor");
        }

        List<IssueReport> reports =
                issueReportRepository.findByContractor_Id(contractorId);

        List<ReportResponseDTO> response = new ArrayList<>();

        for (IssueReport report : reports) {

            ReportResponseDTO dto = new ReportResponseDTO();

            dto.setReportId(report.getId());
            dto.setIssueCategory(report.getIssueCategory());
            dto.setPriority(report.getPriority());
            dto.setDescription(report.getDescription());

            dto.setHouseBuilding(report.getHouseBuilding());
            dto.setStreetRoad(report.getStreetRoad());
            dto.setAreaLocality(report.getAreaLocality());
            dto.setLandmark(report.getLandmark());

            dto.setCity(report.getCity());
            dto.setState(report.getState());
            dto.setPinCode(report.getPinCode());

            dto.setStatus(report.getStatus());
            dto.setCreatedAt(report.getCreatedAt());

            // Contractor work progress details
            dto.setWorkStatus(report.getWorkStatus());
            dto.setWorkDescription(report.getWorkDescription());
            dto.setWorkCompletedAt(report.getWorkCompletedAt());

            // Official verification details
            dto.setVerificationStatus(report.getVerificationStatus());
            dto.setVerificationRemarks(report.getVerificationRemarks());
            dto.setVerifiedAt(report.getVerifiedAt());

            dto.setCitizenName(report.getCitizen().getName());
            dto.setCitizenEmail(report.getCitizen().getEmail());

            response.add(dto);
        }

        return response;
    }


    // ==========================================
    // 6. UPDATE REPORT STATUS
    // ==========================================

    @Transactional
    public IssueReport updateReportStatus(
            Long reportId,
            Long officialId,
            String newStatus) {

        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Report not found"));

        User official = userRepository.findById(officialId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Official not found"));

        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException(
                    "User is not an Official");
        }

        if (!report.getOfficial().getId().equals(officialId)) {
            throw new IllegalArgumentException(
                    "This report is not assigned to this Official");
        }

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Status is required");
        }

        newStatus = newStatus.trim().toUpperCase(Locale.ROOT);

        if (!newStatus.equals("SUBMITTED")
                && !newStatus.equals("IN_PROGRESS")
                && !newStatus.equals("RESOLVED")) {

            throw new IllegalArgumentException(
                    "Invalid status. Use SUBMITTED, IN_PROGRESS, or RESOLVED");
        }

        report.setStatus(newStatus);

        return issueReportRepository.save(report);
    }


    // ==========================================
    // 7. GET COMPLAINT STATISTICS FOR ANALYTICS
    // ==========================================

    public Map<String, Long> getComplaintStatistics(Long citizenId) {

        Map<String, Long> statistics = new HashMap<>();

        List<IssueReport> reports =
                issueReportRepository.findByCitizen_Id(citizenId);

        long total = reports.size();

        long submitted = 0;
        long inProgress = 0;
        long resolved = 0;

        for (IssueReport report : reports) {

            if ("SUBMITTED".equals(report.getStatus())) {
                submitted++;
            } else if ("IN_PROGRESS".equals(report.getStatus())) {
                inProgress++;
            } else if ("RESOLVED".equals(report.getStatus())) {
                resolved++;
            }
        }

        statistics.put("total", total);
        statistics.put("submitted", submitted);
        statistics.put("inProgress", inProgress);
        statistics.put("resolved", resolved);

        return statistics;
    }


    // ==========================================
    // 8. FIND CONTRACTORS MATCHING A COMPLAINT
    // ==========================================

    public List<UserProfileResponseDTO> getMatchingContractors(
            Long reportId, Long officialId) {

        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        if (report.getOfficial() == null ||
                !report.getOfficial().getId().equals(officialId)) {

            throw new IllegalArgumentException(
                    "You are not authorized to view this complaint");
        }

        String category = report.getIssueCategory();

        if ("Other".equalsIgnoreCase(category)) {
            category = report.getOtherCategory();
        }

        if (category == null || category.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<User> contractors =
                userRepository.findByUserTypeAndContractorSpecialization(
                        UserType.CONTRACTOR,
                        category.trim());

        List<UserProfileResponseDTO> response = new ArrayList<>();

        for (User contractor : contractors) {

            UserProfileResponseDTO dto = new UserProfileResponseDTO();

            dto.setId(contractor.getId());
            dto.setName(contractor.getName());
            dto.setEmail(contractor.getEmail());
            dto.setPhoneNumber(contractor.getPhoneNumber());

            dto.setContractorName(contractor.getContractorName());
            dto.setContractorId(contractor.getContractorId());

            dto.setContractorSpecialization(
                    contractor.getContractorSpecialization());

            response.add(dto);
        }

        return response;
    }


    // ==========================================
    // 9. ASSIGN CONTRACTOR TO A COMPLAINT
    // ==========================================

    @Transactional
    public IssueReport assignContractor(
            Long reportId,
            Long officialId,
            Long contractorId) {

        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        User official = userRepository.findById(officialId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Official not found"));

        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException(
                    "Only Officials can assign contractors");
        }

        if (report.getOfficial() == null ||
                !report.getOfficial().getId().equals(officialId)) {

            throw new IllegalArgumentException(
                    "You are not authorized to assign this complaint");
        }

        User contractor = userRepository.findById(contractorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Contractor not found"));

        if (contractor.getUserType() != UserType.CONTRACTOR) {
            throw new IllegalArgumentException(
                    "Selected user is not a Contractor");
        }

        String category = report.getIssueCategory();

        if ("Other".equalsIgnoreCase(category)) {
            category = report.getOtherCategory();
        }

        String specialization =
                contractor.getContractorSpecialization();

        if (category == null || specialization == null ||
                !category.trim().equalsIgnoreCase(specialization.trim())) {

            throw new IllegalArgumentException(
                    "Contractor specialization does not match complaint category");
        }

        report.setContractor(contractor);

        return issueReportRepository.save(report);
    }
    

    // ==========================================
    // UPDATE CONTRACTOR WORK PROGRESS
    // ==========================================

    @Transactional
    public IssueReport updateContractorWorkProgress(
            Long reportId,
            Long contractorId,
            String workStatus,
            String workDescription) {

        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        User contractor = userRepository.findById(contractorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Contractor not found"));

        if (contractor.getUserType() != UserType.CONTRACTOR) {
            throw new IllegalArgumentException(
                    "User is not a Contractor");
        }

        if (report.getContractor() == null ||
                !report.getContractor().getId().equals(contractorId)) {

            throw new IllegalArgumentException(
                    "This complaint is not assigned to you");
        }

        if (workStatus == null || workStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Work status is required");
        }

        workStatus = workStatus.trim().toUpperCase(Locale.ROOT);

        if (!workStatus.equals("IN_PROGRESS")
                && !workStatus.equals("SUBMITTED_FOR_VERIFICATION")) {

            throw new IllegalArgumentException(
                    "Invalid work status");
        }

        if (workDescription == null ||
                workDescription.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Work description is required");
        }

        if ("SUBMITTED_FOR_VERIFICATION".equals(workStatus)) {

            if (!"IN_PROGRESS".equals(report.getWorkStatus())) {
                throw new IllegalArgumentException(
                        "Start the work before submitting it for verification");
            }

            // Update submission date.
            report.setWorkCompletedAt(java.time.LocalDateTime.now());

            // Reset previous verification decision.
            report.setVerificationStatus("PENDING");
            report.setVerificationRemarks(null);
            report.setVerifiedAt(null);
        }
        
        if ("IN_PROGRESS".equals(workStatus)
                && "SUBMITTED_FOR_VERIFICATION".equals(
                        report.getWorkStatus())) {

            throw new IllegalArgumentException(
                    "Work has already been submitted for verification");
        }

        report.setWorkStatus(workStatus);
        report.setWorkDescription(workDescription.trim());

        return issueReportRepository.save(report);
    }


 // ==========================================
 // OFFICIAL VERIFIES CONTRACTOR WORK
 // ==========================================

 @Transactional
 public IssueReport verifyContractorWork(
         Long reportId,
         Long officialId,
         String decision,
         String remarks) {

     IssueReport report = issueReportRepository.findById(reportId)
             .orElseThrow(() ->
                     new IllegalArgumentException("Complaint not found"));

     User official = userRepository.findById(officialId)
             .orElseThrow(() ->
                     new IllegalArgumentException("Official not found"));

     if (official.getUserType() != UserType.OFFICIAL) {
         throw new IllegalArgumentException("User is not an Official");
     }

     if (report.getOfficial() == null ||
             !report.getOfficial().getId().equals(officialId)) {
         throw new IllegalArgumentException(
                 "You are not authorized to verify this complaint");
     }

     if (!"SUBMITTED_FOR_VERIFICATION".equals(
             report.getWorkStatus())) {
         throw new IllegalArgumentException(
                 "Contractor has not submitted this work for verification");
     }

     if (decision == null || decision.trim().isEmpty()) {
         throw new IllegalArgumentException(
                 "Verification decision is required");
     }

     decision = decision.trim().toUpperCase(Locale.ROOT);

     if (!decision.equals("APPROVE") && !decision.equals("REJECT")) {
         throw new IllegalArgumentException(
                 "Decision must be APPROVE or REJECT");
     }

     if ("REJECT".equals(decision) &&
             (remarks == null || remarks.trim().isEmpty())) {
         throw new IllegalArgumentException(
                 "Remarks are required when rejecting work");
     }

     report.setVerifiedAt(java.time.LocalDateTime.now());
     report.setVerificationRemarks(
             remarks == null ? null : remarks.trim());

     if ("APPROVE".equals(decision)) {

         report.setVerificationStatus("APPROVED");
         report.setStatus("RESOLVED");

     } else {

    	 	report.setVerificationStatus("REJECTED");
    	    report.setWorkStatus("IN_PROGRESS");
    	    report.setStatus("IN_PROGRESS");
     }

     return issueReportRepository.save(report);
 }

}
