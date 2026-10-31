
package com.lokvanta.service;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.model.IssueReport;
import com.lokvanta.model.User;
import com.lokvanta.model.UserType;
import com.lokvanta.repository.IssueReportRepository;
import com.lokvanta.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

import com.lokvanta.dto.ReportResponseDTO;

import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final IssueReportRepository issueReportRepository;
    private final UserRepository userRepository;

    public ReportService(IssueReportRepository issueReportRepository,
                         UserRepository userRepository) {
        this.issueReportRepository = issueReportRepository;
        this.userRepository = userRepository;
    }

    public IssueReport submitReport(ReportRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException("Report details are required");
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

        String priority = request.getPriority().trim().toUpperCase(Locale.ROOT);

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

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required");
        }
    }
    
    public List<ReportResponseDTO> getReportsForOfficial(Long officialId) {

        User official = userRepository.findById(officialId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Official not found"));

        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException("User is not an Official");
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

            dto.setCitizenName(report.getCitizen().getName());
            dto.setCitizenEmail(report.getCitizen().getEmail());

            response.add(dto);
        }

        return response;
    }
    
    @Transactional
    public IssueReport updateReportStatus(
            Long reportId,
            Long officialId,
            String newStatus) {

        // Find the report
        IssueReport report = issueReportRepository.findById(reportId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Report not found"));

        // Find the Official
        User official = userRepository.findById(officialId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Official not found"));

        // Make sure the user is an Official
        if (official.getUserType() != UserType.OFFICIAL) {
            throw new IllegalArgumentException("User is not an Official");
        }

        // Only the Official assigned to this report can update it
        if (!report.getOfficial().getId().equals(officialId)) {
            throw new IllegalArgumentException(
                    "This report is not assigned to this Official");
        }

        // Validate the new status
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status is required");
        }

        newStatus = newStatus.trim().toUpperCase();

        if (!newStatus.equals("SUBMITTED")
                && !newStatus.equals("IN_PROGRESS")
                && !newStatus.equals("RESOLVED")) {

            throw new IllegalArgumentException(
                    "Invalid status. Use SUBMITTED, IN_PROGRESS, or RESOLVED");
        }

        // Update and save the report
        report.setStatus(newStatus);

        return issueReportRepository.save(report);
    }
}
