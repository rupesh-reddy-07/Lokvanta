package com.lokvanta.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.model.ReportEvidence;

public interface ReportEvidenceRepository extends JpaRepository<ReportEvidence, Long> {

    interface FileSummary {
        Long getId();
        String getFileName();
    }

    List<FileSummary> findByReport_IdOrderById(Long reportId);

    Optional<ReportEvidence> findByIdAndReport_Id(Long id, Long reportId);
}