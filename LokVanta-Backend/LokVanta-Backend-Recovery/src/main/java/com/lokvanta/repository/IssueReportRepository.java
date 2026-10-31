package com.lokvanta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.model.IssueReport;

public interface IssueReportRepository
        extends JpaRepository<IssueReport, Long> {

    List<IssueReport> findByOfficial_Id(Long officialId);

}