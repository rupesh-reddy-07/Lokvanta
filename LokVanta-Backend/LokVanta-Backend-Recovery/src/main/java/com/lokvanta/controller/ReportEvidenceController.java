package com.lokvanta.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.model.IssueReport;
import com.lokvanta.model.ReportEvidence;
import com.lokvanta.model.UserType;
import com.lokvanta.repository.ReportEvidenceRepository.FileSummary;
import com.lokvanta.service.ReportEvidenceService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/reports")
public class ReportEvidenceController {

    private final ReportEvidenceService evidenceService;

    public ReportEvidenceController(ReportEvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> submitWithEvidence(
            @RequestPart("report") ReportRequestDTO request,
            @RequestPart(value = "evidence", required = false) List<MultipartFile> files,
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
        IssueReport report = evidenceService.submit(
                request, files == null ? List.of() : files);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Report submitted successfully",
                "reportId", report.getId(),
                "status", report.getStatus()));
    }

    @GetMapping("/{reportId}/evidence")
    public ResponseEntity<List<FileSummary>> list(
            @PathVariable Long reportId, HttpSession session) {

        List<FileSummary> files = evidenceService.list(
                reportId,
                (Long) session.getAttribute("userId"),
                (UserType) session.getAttribute("userType"));

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(files);
    }

    @GetMapping("/{reportId}/evidence/{fileId}")
    public ResponseEntity<byte[]> download(
            @PathVariable Long reportId,
            @PathVariable Long fileId,
            HttpSession session) {

        ReportEvidence file = evidenceService.download(
                reportId,
                fileId,
                (Long) session.getAttribute("userId"),
                (UserType) session.getAttribute("userType"));

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.getContent());
    }
}