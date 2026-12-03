package com.shelfspace.dao;

import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;

import java.util.List;
import java.util.Optional;

public interface MemberDao {
    List<Member> findAll(String searchQuery, MemberStatus status);
    Optional<Member> findById(int id);
    Optional<Member> findByCode(String memberCode);
    Optional<Member> findByEmail(String email);
    Optional<Member> findByIdentifier(String identifierNumber);
    int insert(Member member);
    boolean update(Member member);
    boolean updateStatus(int memberId, MemberStatus status);
    int getActiveLoanCount(int memberId);
    boolean hasHistoricalLoans(int memberId);
    int countTotalMembers();
    int countActiveMembers();
}
