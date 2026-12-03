package com.shelfspace.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Loan {
    private int id;
    private int bookId;
    private int memberId;
    private Integer issuedByUserId;
    private Integer returnedByUserId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BigDecimal fineAmount;
    private boolean finePaid;
    private boolean fineWaived;
    private String waiverReason;
    private LoanStatus loanStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Join helper fields for clean UI display
    private String bookTitle;
    private String bookIsbn;
    private String memberName;
    private String memberCode;
    private String issuedByUserName;
    private String returnedByUserName;

    public Loan() {
        this.fineAmount = BigDecimal.ZERO;
        this.loanStatus = LoanStatus.ISSUED;
    }

    public Loan(int id, int bookId, int memberId, LocalDate issueDate, LocalDate dueDate, LoanStatus loanStatus) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.fineAmount = BigDecimal.ZERO;
        this.loanStatus = loanStatus != null ? loanStatus : LoanStatus.ISSUED;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public Integer getIssuedByUserId() { return issuedByUserId; }
    public void setIssuedByUserId(Integer issuedByUserId) { this.issuedByUserId = issuedByUserId; }

    public Integer getReturnedByUserId() { return returnedByUserId; }
    public void setReturnedByUserId(Integer returnedByUserId) { this.returnedByUserId = returnedByUserId; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public BigDecimal getFineAmount() { return fineAmount != null ? fineAmount : BigDecimal.ZERO; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }

    public boolean isFinePaid() { return finePaid; }
    public void setFinePaid(boolean finePaid) { this.finePaid = finePaid; }

    public boolean isFineWaived() { return fineWaived; }
    public void setFineWaived(boolean fineWaived) { this.fineWaived = fineWaived; }

    public String getWaiverReason() { return waiverReason; }
    public void setWaiverReason(String waiverReason) { this.waiverReason = waiverReason; }

    public LoanStatus getLoanStatus() { return loanStatus; }
    public void setLoanStatus(LoanStatus loanStatus) { this.loanStatus = loanStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getIssuedByUserName() { return issuedByUserName; }
    public void setIssuedByUserName(String issuedByUserName) { this.issuedByUserName = issuedByUserName; }

    public String getReturnedByUserName() { return returnedByUserName; }
    public void setReturnedByUserName(String returnedByUserName) { this.returnedByUserName = returnedByUserName; }

    public boolean isOverdue() {
        if (loanStatus == LoanStatus.OVERDUE) return true;
        if (loanStatus == LoanStatus.ISSUED && dueDate != null && LocalDate.now().isAfter(dueDate)) {
            return true;
        }
        return false;
    }

    public boolean isReturned() {
        return loanStatus == LoanStatus.RETURNED;
    }
}
