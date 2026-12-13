package com.lokvanta.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.dto.ReportResponseDTO;
import com.lokvanta.dto.UpdateReportStatusDTO;
import com.lokvanta.model.IssueReport;
import com.lokvanta.model.UserType;
import com.lokvanta.service.ReportService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> submitReport(
            @RequestBody ReportRequestDTO request,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.CITIZEN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Citizens can submit reports"));
        }

        request.setCitizenId(userId);
        IssueReport report = reportService.submitReport(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Report submitted successfully",
                "reportId", report.getId(),
                "status", report.getStatus()));
    }

    @GetMapping("/my-assigned")
    public ResponseEntity<?> getMyAssignedReports(HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Officials can access assigned complaints"));
        }

        return ResponseEntity.ok(reportService.getReportsForOfficial(officialId));
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<?> getMyComplaints(HttpSession session) {

        Long citizenId = (Long) session.getAttribute("userId");

        if (citizenId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.CITIZEN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Citizens can access their complaints"));
        }

        return ResponseEntity.ok(reportService.getReportsForCitizen(citizenId));
    }

    @PatchMapping("/{reportId}/status")
    public ResponseEntity<?> updateReportStatus(
            @PathVariable Long reportId,
            @RequestBody UpdateReportStatusDTO request,
            HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Officials can update complaint status"));
        }

        try {
            IssueReport report = reportService.updateReportStatus(
                    reportId, officialId, request.getStatus());

            return ResponseEntity.ok(Map.of(
                    "message", "Complaint status updated successfully",
                    "reportId", report.getId(),
                    "status", report.getStatus()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/my-analytics")
    public ResponseEntity<?> getMyAnalytics(HttpSession session) {

        Long citizenId = (Long) session.getAttribute("userId");

        if (citizenId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.CITIZEN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Citizens can access Analytics"));
        }

        return ResponseEntity.ok(reportService.getComplaintStatistics(citizenId));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<?> getComplaintDetails(
            @PathVariable Long reportId,
            HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first");
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only Officials can view complaint details");
        }

        try {
            ReportResponseDTO response =
                    reportService.getComplaintDetails(reportId, officialId);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{reportId}/matching-contractors")
    public ResponseEntity<?> getMatchingContractors(
            @PathVariable Long reportId,
            HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Officials can view matching contractors"));
        }

        try {
            return ResponseEntity.ok(reportService.getMatchingContractors(reportId, officialId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{reportId}/assign-contractor")
    public ResponseEntity<?> assignContractor(
            @PathVariable Long reportId,
            @RequestBody Map<String, Long> request,
            HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Officials can assign contractors"));
        }

        if (request == null || request.get("contractorId") == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Contractor ID is required"));
        }

        try {
            IssueReport report = reportService.assignContractor(
                    reportId, officialId, request.get("contractorId"));

            return ResponseEntity.ok(Map.of(
                    "message", "Contractor assigned successfully",
                    "reportId", report.getId(),
                    "contractorId", report.getContractor().getId(),
                    "contractorName", report.getContractor().getContractorName()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/contractor/my-assigned")
    public ResponseEntity<?> getMyAssignedComplaints(HttpSession session) {

        Long contractorId = (Long) session.getAttribute("userId");

        if (contractorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.CONTRACTOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Contractors can access assigned complaints"));
        }

        try {
            return ResponseEntity.ok(reportService.getReportsForContractor(contractorId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/test-progress")
    public ResponseEntity<String> testProgress() {
        return ResponseEntity.ok("ReportController is working");
    }

    @PatchMapping("/{reportId}/contractor/work-progress")
    public ResponseEntity<?> updateContractorWorkProgress(
            @PathVariable Long reportId,
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Long contractorId = (Long) session.getAttribute("userId");

        if (contractorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.CONTRACTOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Contractors can update work progress"));
        }

        if (request == null || request.get("workStatus") == null
                || request.get("workDescription") == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Work status and description are required"));
        }

        try {
            IssueReport report = reportService.updateContractorWorkProgress(
                    reportId,
                    contractorId,
                    request.get("workStatus"),
                    request.get("workDescription"));

            return ResponseEntity.ok(Map.of(
                    "message", "Work progress updated successfully",
                    "reportId", report.getId(),
                    "workStatus", report.getWorkStatus(),
                    "workDescription", report.getWorkDescription()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/{reportId}/verify-work")
    public ResponseEntity<?> verifyContractorWork(
            @PathVariable Long reportId,
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Long officialId = (Long) session.getAttribute("userId");

        if (officialId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        if (session.getAttribute("userType") != UserType.OFFICIAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Only Officials can verify contractor work"));
        }

        if (request == null || request.get("decision") == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Verification decision is required"));
        }

        try {
            IssueReport report = reportService.verifyContractorWork(
                    reportId, officialId, request.get("decision"), request.get("remarks"));

            return ResponseEntity.ok(Map.of(
                    "message", "Work verification updated successfully",
                    "reportId", report.getId(),
                    "verificationStatus", report.getVerificationStatus(),
                    "workStatus", report.getWorkStatus(),
                    "complaintStatus", report.getStatus()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}