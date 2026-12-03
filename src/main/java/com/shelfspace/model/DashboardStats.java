package com.shelfspace.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardStats {
    private int totalTitles;
    private int totalPhysicalCopies;
    private int availableCopies;
    private int currentlyBorrowedCopies;
    private int registeredMembers;
    private int activeMembers;
    private int overdueLoans;
    private BigDecimal totalFinesOutstanding = BigDecimal.ZERO;
    private BigDecimal totalFinesCollected = BigDecimal.ZERO;

    // Monthly trends (Month Label -> Count)
    private Map<String, Integer> monthlyBorrowingTrends = new HashMap<>();

    // Top borrowed books (Book Title -> Count)
    private Map<String, Integer> topBorrowedBooks = new HashMap<>();

    // Recent activities
    private List<Loan> recentIssues = new ArrayList<>();
    private List<Loan> recentReturns = new ArrayList<>();
    private List<Loan> urgentOverdueLoans = new ArrayList<>();

    public DashboardStats() {}

    public int getTotalTitles() { return totalTitles; }
    public void setTotalTitles(int totalTitles) { this.totalTitles = totalTitles; }

    public int getTotalPhysicalCopies() { return totalPhysicalCopies; }
    public void setTotalPhysicalCopies(int totalPhysicalCopies) { this.totalPhysicalCopies = totalPhysicalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public int getCurrentlyBorrowedCopies() { return currentlyBorrowedCopies; }
    public void setCurrentlyBorrowedCopies(int currentlyBorrowedCopies) { this.currentlyBorrowedCopies = currentlyBorrowedCopies; }

    public int getRegisteredMembers() { return registeredMembers; }
    public void setRegisteredMembers(int registeredMembers) { this.registeredMembers = registeredMembers; }

    public int getActiveMembers() { return activeMembers; }
    public void setActiveMembers(int activeMembers) { this.activeMembers = activeMembers; }

    public int getOverdueLoans() { return overdueLoans; }
    public void setOverdueLoans(int overdueLoans) { this.overdueLoans = overdueLoans; }

    public BigDecimal getTotalFinesOutstanding() { return totalFinesOutstanding; }
    public void setTotalFinesOutstanding(BigDecimal totalFinesOutstanding) { this.totalFinesOutstanding = totalFinesOutstanding; }

    public BigDecimal getTotalFinesCollected() { return totalFinesCollected; }
    public void setTotalFinesCollected(BigDecimal totalFinesCollected) { this.totalFinesCollected = totalFinesCollected; }

    public Map<String, Integer> getMonthlyBorrowingTrends() { return monthlyBorrowingTrends; }
    public void setMonthlyBorrowingTrends(Map<String, Integer> trends) { this.monthlyBorrowingTrends = trends; }

    public Map<String, Integer> getTopBorrowedBooks() { return topBorrowedBooks; }
    public void setTopBorrowedBooks(Map<String, Integer> topBooks) { this.topBorrowedBooks = topBooks; }

    public List<Loan> getRecentIssues() { return recentIssues; }
    public void setRecentIssues(List<Loan> recentIssues) { this.recentIssues = recentIssues; }

    public List<Loan> getRecentReturns() { return recentReturns; }
    public void setRecentReturns(List<Loan> recentReturns) { this.recentReturns = recentReturns; }

    public List<Loan> getUrgentOverdueLoans() { return urgentOverdueLoans; }
    public void setUrgentOverdueLoans(List<Loan> urgentOverdueLoans) { this.urgentOverdueLoans = urgentOverdueLoans; }
}
