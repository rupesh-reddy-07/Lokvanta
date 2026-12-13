
package com.lokvanta.dto;

public class ContractorRegisterRequestDTO {

    private String contractorName;
    private String businessEmail;
    private String businessPhoneNumber;
    private String password;
    private String reEnterPassword;
    private Boolean termsAccepted;
    private String contractorSpecialization;

    public ContractorRegisterRequestDTO() {
    }

    public String getContractorName() {
        return contractorName;
    }

    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }

    public String getBusinessEmail() {
        return businessEmail;
    }

    public void setBusinessEmail(String businessEmail) {
        this.businessEmail = businessEmail;
    }

    public String getBusinessPhoneNumber() {
        return businessPhoneNumber;
    }

    public void setBusinessPhoneNumber(String businessPhoneNumber) {
        this.businessPhoneNumber = businessPhoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getReEnterPassword() {
        return reEnterPassword;
    }

    public void setReEnterPassword(String reEnterPassword) {
        this.reEnterPassword = reEnterPassword;
    }

    public Boolean getTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(Boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    public String getContractorSpecialization() {
        return contractorSpecialization;
    }

    public void setContractorSpecialization(String contractorSpecialization) {
        this.contractorSpecialization = contractorSpecialization;
    }
}
