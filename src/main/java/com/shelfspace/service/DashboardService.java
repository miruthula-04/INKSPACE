package com.shelfspace.service;

import com.shelfspace.dao.BookDao;
import com.shelfspace.dao.BookDaoImpl;
import com.shelfspace.dao.LoanDao;
import com.shelfspace.dao.LoanDaoImpl;
import com.shelfspace.dao.MemberDao;
import com.shelfspace.dao.MemberDaoImpl;
import com.shelfspace.model.DashboardStats;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;

import java.util.List;

public class DashboardService {
    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;

    public DashboardService(BookDao bookDao, MemberDao memberDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.memberDao = memberDao;
        this.loanDao = loanDao;
    }

    public DashboardService() {
        this(new BookDaoImpl(), new MemberDaoImpl(), new LoanDaoImpl());
    }

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        // 1. Inventory & Member Aggregates
        stats.setTotalTitles(bookDao.countTotalTitles());
        int totalCopies = bookDao.countTotalCopies();
        int availCopies = bookDao.countAvailableCopies();
        stats.setTotalPhysicalCopies(totalCopies);
        stats.setAvailableCopies(availCopies);
        stats.setCurrentlyBorrowedCopies(Math.max(0, totalCopies - availCopies));

        stats.setRegisteredMembers(memberDao.countTotalMembers());
        stats.setActiveMembers(memberDao.countActiveMembers());

        // 2. Loans & Fines Aggregates
        stats.setOverdueLoans(loanDao.countOverdueLoans());
        stats.setTotalFinesOutstanding(loanDao.sumOutstandingFines());
        stats.setTotalFinesCollected(loanDao.sumCollectedFines());

        // 3. Trends & Charts
        stats.setMonthlyBorrowingTrends(loanDao.getMonthlyBorrowingTrends());
        stats.setTopBorrowedBooks(loanDao.getTopBorrowedBooks(6));

        // 4. Activity Lists
        List<Loan> allLoans = loanDao.findAll(null, null, null, null, null, null);

        stats.setRecentIssues(allLoans.stream()
                .filter(l -> l.getLoanStatus() == LoanStatus.ISSUED || l.getLoanStatus() == LoanStatus.OVERDUE)
                .limit(5)
                .toList());

        stats.setRecentReturns(allLoans.stream()
                .filter(l -> l.getLoanStatus() == LoanStatus.RETURNED)
                .limit(5)
                .toList());

        stats.setUrgentOverdueLoans(loanDao.findOverdueLoans().stream().limit(5).toList());

        return stats;
    }
}
