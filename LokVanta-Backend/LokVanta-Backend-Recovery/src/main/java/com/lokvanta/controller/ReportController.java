package com.lokvanta.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.dto.ReportResponseDTO;
import com.lokvanta.dto.UpdateReportStatusDTO;
import com.lokvanta.model.IssueReport;
import com.lokvanta.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<?> submitReport(
            @RequestBody ReportRequestDTO request) {

        IssueReport report = reportService.submitReport(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Report submitted successfully",
                        "reportId", report.getId(),
                        "status", report.getStatus()
                )
        );
    }

    @GetMapping("/official/{officialId}")
    public ResponseEntity<List<ReportResponseDTO>> getReportsForOfficial(
            @PathVariable Long officialId) {

        return ResponseEntity.ok(
                reportService.getReportsForOfficial(officialId)
        );
    }
    
    @PatchMapping("/{reportId}/status")
    public ResponseEntity<?> updateReportStatus(
            @PathVariable Long reportId,
            @RequestBody UpdateReportStatusDTO request) {

        IssueReport report = reportService.updateReportStatus(
                reportId,
                request.getOfficialId(),
                request.getStatus()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Report status updated successfully",
                        "reportId", report.getId(),
                        "status", report.getStatus()
                )
        );
    }
}