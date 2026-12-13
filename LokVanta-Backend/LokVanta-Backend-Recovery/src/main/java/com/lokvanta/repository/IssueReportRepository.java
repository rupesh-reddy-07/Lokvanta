package com.lokvanta.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.lokvanta.model.IssueReport;

public interface IssueReportRepository extends JpaRepository<IssueReport, Long> {

    List<IssueReport> findByOfficial_Id(Long officialId);

    List<IssueReport> findByCitizen_Id(Long citizenId);

    // Find complaints assigned to a particular contractor.
    List<IssueReport> findByContractor_Id(Long contractorId);

    // Find complaints that have not yet been assigned.
    List<IssueReport> findByContractorIsNull();

    long countByStatus(String status);

    @Query("select count(distinct report.citizen.id) from IssueReport report")
    long countCitizensWhoReported();

    @Query(value = """
            SELECT AVG(TIMESTAMPDIFF(SECOND, created_at, verified_at)) / 3600.0
            FROM issue_reports
            WHERE status = 'RESOLVED'
              AND verification_status = 'APPROVED'
              AND verified_at >= created_at
            """, nativeQuery = true)
    BigDecimal findAverageApprovalHours();
}