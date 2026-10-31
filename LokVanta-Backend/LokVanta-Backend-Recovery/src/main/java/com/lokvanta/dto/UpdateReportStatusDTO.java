package com.lokvanta.dto;

public class UpdateReportStatusDTO {

    private Long officialId;
    private String status;

    public UpdateReportStatusDTO() {
    }

    public Long getOfficialId() {
        return officialId;
    }

    public void setOfficialId(Long officialId) {
        this.officialId = officialId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}