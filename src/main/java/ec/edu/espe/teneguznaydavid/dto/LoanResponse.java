package ec.edu.espe.teneguznaydavid.dto;

public class LoanResponse {
    private String loanId;
    private String approvalCode;

    public LoanResponse(String loanId, String approvalCode) {
        this.loanId = loanId;
        this.approvalCode = approvalCode;
    }

    public String getLoanId() {
        return loanId;
    }

    public void setLoanId(String loanId) {
        this.loanId = loanId;
    }

    public String getApprovalCode() {
        return approvalCode;
    }

    public void setApprovalCode(String approvalCode) {
        this.approvalCode = approvalCode;
    }
}
