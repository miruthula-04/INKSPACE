package com.shelfspace.model;

import java.time.LocalDateTime;

public class Member {
    private int id;
    private String memberCode;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String identifierNumber;
    private MemberStatus membershipStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Computed / UI helper field
    private int activeLoansCount;

    public Member() {
        this.membershipStatus = MemberStatus.ACTIVE;
    }

    public Member(int id, String memberCode, String fullName, String email, String phone,
                  String department, String identifierNumber, MemberStatus membershipStatus) {
        this.id = id;
        this.memberCode = memberCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.identifierNumber = identifierNumber;
        this.membershipStatus = membershipStatus != null ? membershipStatus : MemberStatus.ACTIVE;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getIdentifierNumber() { return identifierNumber; }
    public void setIdentifierNumber(String identifierNumber) { this.identifierNumber = identifierNumber; }

    public MemberStatus getMembershipStatus() { return membershipStatus; }
    public void setMembershipStatus(MemberStatus membershipStatus) { this.membershipStatus = membershipStatus; }

    public boolean isActive() {
        return this.membershipStatus == MemberStatus.ACTIVE;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int getActiveLoansCount() { return activeLoansCount; }
    public void setActiveLoansCount(int activeLoansCount) { this.activeLoansCount = activeLoansCount; }

    @Override
    public String toString() {
        return fullName + " [" + memberCode + "]";
    }
}
