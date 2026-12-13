package com.lokvanta.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.lokvanta.dto.ReportRequestDTO;
import com.lokvanta.exception.ResourceNotFoundException;
import com.lokvanta.model.IssueReport;
import com.lokvanta.model.ReportEvidence;
import com.lokvanta.model.User;
import com.lokvanta.model.UserType;
import com.lokvanta.repository.IssueReportRepository;
import com.lokvanta.repository.ReportEvidenceRepository;
import com.lokvanta.repository.ReportEvidenceRepository.FileSummary;

@Service
public class ReportEvidenceService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private static final byte[] PNG_HEADER = {
        (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a
    };

    private final ReportService reportService;
    private final IssueReportRepository reports;
    private final ReportEvidenceRepository evidence;

    public ReportEvidenceService(
            ReportService reportService,
            IssueReportRepository reports,
            ReportEvidenceRepository evidence) {
        this.reportService = reportService;
        this.reports = reports;
        this.evidence = evidence;
    }

    @Transactional
    public IssueReport submit(ReportRequestDTO request, List<MultipartFile> files) {
        if (files.size() > 3) {
            throw new IllegalArgumentException("Attach up to three evidence files");
        }

        IssueReport report = reportService.submitReport(request);

        for (MultipartFile file : files) {
            if (file.isEmpty() || file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "Each evidence file must be between 1 byte and 5 MB");
            }

            byte[] content;
            try {
                content = file.getBytes();
            } catch (IOException exception) {
                throw new IllegalArgumentException("Could not read the evidence file", exception);
            }

            String original = file.getOriginalFilename();
            String name = original == null ? "" : original.replace('\\', '/');
            name = name.substring(name.lastIndexOf('/') + 1).trim();

            if (name.isBlank() || name.length() > 180
                    || name.chars().anyMatch(Character::isISOControl)
                    || !supportedFile(name, content)) {
                throw new IllegalArgumentException(
                        "Choose a JPEG, PNG or MP4 file with a valid filename");
            }

            evidence.save(new ReportEvidence(report, name, content));
        }

        return report;
    }

    @Transactional(readOnly = true)
    public List<FileSummary> list(Long reportId, Long userId, UserType role) {
        requireAccess(reportId, userId, role);
        return evidence.findByReport_IdOrderById(reportId);
    }

    @Transactional(readOnly = true)
    public ReportEvidence download(Long reportId, Long fileId, Long userId, UserType role) {
        requireAccess(reportId, userId, role);
        return evidence.findByIdAndReport_Id(fileId, reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence file not found"));
    }

    private void requireAccess(Long reportId, Long userId, UserType role) {
        if (userId == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login first");
        }

        IssueReport report = reports.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User participant = switch (role) {
            case CITIZEN -> report.getCitizen();
            case OFFICIAL -> report.getOfficial();
            case CONTRACTOR -> report.getContractor();
        };

        if (participant == null || !userId.equals(participant.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Complaint access denied");
        }
    }

    private boolean supportedFile(String name, byte[] content) {
        String lowerName = name.toLowerCase(Locale.ROOT);

        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
            return content.length >= 3 && content[0] == (byte) 0xff
                    && content[1] == (byte) 0xd8 && content[2] == (byte) 0xff;
        }

        if (lowerName.endsWith(".png")) {
            return content.length >= PNG_HEADER.length
                    && Arrays.equals(content, 0, PNG_HEADER.length, PNG_HEADER, 0, PNG_HEADER.length);
        }

        return lowerName.endsWith(".mp4") && content.length >= 12
                && content[4] == 'f' && content[5] == 't'
                && content[6] == 'y' && content[7] == 'p';
    }
}