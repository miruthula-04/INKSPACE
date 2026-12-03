package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.AuditDaoImpl;
import com.shelfspace.dao.LoanDao;
import com.shelfspace.dao.LoanDaoImpl;
import com.shelfspace.dao.MemberDao;
import com.shelfspace.dao.MemberDaoImpl;
import com.shelfspace.model.AuditLog;
import com.shelfspace.model.Loan;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import com.shelfspace.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class MemberService {
    private static final Logger logger = LoggerFactory.getLogger(MemberService.class);
    private final MemberDao memberDao;
    private final LoanDao loanDao;
    private final AuditDao auditDao;

    public MemberService(MemberDao memberDao, LoanDao loanDao, AuditDao auditDao) {
        this.memberDao = memberDao;
        this.loanDao = loanDao;
        this.auditDao = auditDao;
    }

    public MemberService() {
        this(new MemberDaoImpl(), new LoanDaoImpl(), new AuditDaoImpl());
    }

    public List<Member> getAllMembers(String search, MemberStatus status) {
        return memberDao.findAll(search, status);
    }

    public Optional<Member> getMemberById(int id) {
        return memberDao.findById(id);
    }

    public Optional<Member> getMemberByCode(String code) {
        return memberDao.findByCode(code);
    }

    public Member saveMember(Member member, Integer currentUserId) {
        validateMember(member);

        // Auto-generate member code if missing
        if (!ValidationUtil.isNotBlank(member.getMemberCode())) {
            member.setMemberCode(generateUniqueMemberCode());
        }

        // Check code uniqueness
        Optional<Member> existingCode = memberDao.findByCode(member.getMemberCode());
        if (existingCode.isPresent() && existingCode.get().getId() != member.getId()) {
            throw new IllegalArgumentException("Member Code '" + member.getMemberCode() + "' is already assigned to " + existingCode.get().getFullName());
        }

        // Check email uniqueness
        Optional<Member> existingEmail = memberDao.findByEmail(member.getEmail());
        if (existingEmail.isPresent() && existingEmail.get().getId() != member.getId()) {
            throw new IllegalArgumentException("Email address '" + member.getEmail() + "' is already registered to " + existingEmail.get().getFullName());
        }

        // Check identifier number uniqueness
        Optional<Member> existingIdNum = memberDao.findByIdentifier(member.getIdentifierNumber());
        if (existingIdNum.isPresent() && existingIdNum.get().getId() != member.getId()) {
            throw new IllegalArgumentException("College Identifier '" + member.getIdentifierNumber() + "' is already registered to " + existingIdNum.get().getFullName());
        }

        if (member.getId() <= 0) {
            // New registration
            int id = memberDao.insert(member);
            member.setId(id);
            auditDao.insert(new AuditLog(currentUserId, "REGISTER_MEMBER", "MEMBER", String.valueOf(id), "Registered member: " + member.getFullName()));
            logger.info("Registered member ID: {}", id);
        } else {
            // Update
            boolean updated = memberDao.update(member);
            if (!updated) {
                throw new RuntimeException("Failed to update member record.");
            }
            auditDao.insert(new AuditLog(currentUserId, "UPDATE_MEMBER", "MEMBER", String.valueOf(member.getId()), "Updated member: " + member.getFullName()));
            logger.info("Updated member ID: {}", member.getId());
        }
        return member;
    }

    public boolean setMemberStatus(int memberId, MemberStatus newStatus, Integer currentUserId) {
        Optional<Member> opt = memberDao.findById(memberId);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Member not found with ID: " + memberId);
        }
        Member member = opt.get();
        boolean ok = memberDao.updateStatus(memberId, newStatus);
        if (ok) {
            auditDao.insert(new AuditLog(currentUserId, "STATUS_CHANGE", "MEMBER", String.valueOf(memberId),
                    String.format("Changed status of %s to %s", member.getFullName(), newStatus.getDisplayName())));
            logger.info("Changed status of member {} to {}", memberId, newStatus);
        }
        return ok;
    }

    public List<Loan> getActiveLoans(int memberId) {
        return loanDao.findActiveLoansByMember(memberId);
    }

    public List<Loan> getBorrowingHistory(int memberId) {
        return loanDao.findAll(null, null, memberId, null, null, null);
    }

    public void validateMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member data cannot be null.");
        }
        if (!ValidationUtil.isNotBlank(member.getFullName())) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isNotBlank(member.getEmail())) {
            throw new IllegalArgumentException("Email address is required.");
        }
        if (!ValidationUtil.isValidEmail(member.getEmail())) {
            throw new IllegalArgumentException("Please provide a valid email address (e.g. user@college.edu).");
        }
        if (!ValidationUtil.isNotBlank(member.getPhone())) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (!ValidationUtil.isValidPhone(member.getPhone())) {
            throw new IllegalArgumentException("Please enter a valid phone number (at least 7 digits).");
        }
        if (!ValidationUtil.isNotBlank(member.getDepartment())) {
            throw new IllegalArgumentException("Department or Major is required.");
        }
        if (!ValidationUtil.isNotBlank(member.getIdentifierNumber())) {
            throw new IllegalArgumentException("Student or Staff Identifier is required.");
        }
    }

    private String generateUniqueMemberCode() {
        for (int i = 0; i < 50; i++) {
            int num = ThreadLocalRandom.current().nextInt(1000, 9999);
            String code = "MEM-" + num;
            if (memberDao.findByCode(code).isEmpty()) {
                return code;
            }
        }
        return "MEM-" + System.currentTimeMillis() % 100000;
    }
}
