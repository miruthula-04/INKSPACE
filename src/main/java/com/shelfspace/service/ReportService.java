package com.shelfspace.service;

import com.shelfspace.dao.BookDao;
import com.shelfspace.dao.BookDaoImpl;
import com.shelfspace.dao.LoanDao;
import com.shelfspace.dao.LoanDaoImpl;
import com.shelfspace.dao.MemberDao;
import com.shelfspace.dao.MemberDaoImpl;
import com.shelfspace.model.Book;
import com.shelfspace.model.Loan;
import com.shelfspace.model.Member;
import com.shelfspace.util.CsvExporter;
import com.shelfspace.util.DateUtil;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;

    public ReportService(BookDao bookDao, MemberDao memberDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.memberDao = memberDao;
        this.loanDao = loanDao;
    }

    public ReportService() {
        this(new BookDaoImpl(), new MemberDaoImpl(), new LoanDaoImpl());
    }

    public static class ReportData {
        public final String reportName;
        public final String[] headers;
        public final List<String[]> rows;
        public final LocalDateTime generatedAt = LocalDateTime.now();

        public ReportData(String reportName, String[] headers, List<String[]> rows) {
            this.reportName = reportName;
            this.headers = headers;
            this.rows = rows;
        }

        public void exportToCsv(File file) throws IOException {
            CsvExporter.exportToFile(file, headers, rows);
        }
    }

    public ReportData generateInventorySummaryReport() {
        String[] headers = {"Book ID", "ISBN", "Title", "Author", "Category", "Shelf", "Total Copies", "Available Copies", "Borrowed Copies", "Status"};
        List<Book> books = bookDao.findAll(null, null, null);
        List<String[]> rows = new ArrayList<>();

        for (Book b : books) {
            String status = b.getAvailableCopies() == 0 ? "Out of Stock" : (b.getAvailableCopies() == b.getTotalCopies() ? "Fully Available" : "Partially Borrowed");
            rows.add(new String[]{
                    String.valueOf(b.getId()),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategoryName() != null ? b.getCategoryName() : "General",
                    b.getShelfLocation() != null ? b.getShelfLocation() : "—",
                    String.valueOf(b.getTotalCopies()),
                    String.valueOf(b.getAvailableCopies()),
                    String.valueOf(b.getBorrowedCopies()),
                    status
            });
        }
        return new ReportData("Inventory_Summary_Report", headers, rows);
    }

    public ReportData generateOverdueLoansReport() {
        String[] headers = {"Loan ID", "Book Title", "ISBN", "Member Name", "Member Code", "Issue Date", "Due Date", "Days Overdue", "Estimated Fine ($)"};
        List<Loan> overdues = loanDao.findOverdueLoans();
        List<String[]> rows = new ArrayList<>();

        for (Loan l : overdues) {
            long days = DateUtil.calculateOverdueDays(l.getDueDate(), null, 0);
            rows.add(new String[]{
                    String.valueOf(l.getId()),
                    l.getBookTitle(),
                    l.getBookIsbn(),
                    l.getMemberName(),
                    l.getMemberCode(),
                    DateUtil.formatDate(l.getIssueDate()),
                    DateUtil.formatDate(l.getDueDate()),
                    String.valueOf(days),
                    String.format("%.2f", l.getFineAmount().doubleValue())
            });
        }
        return new ReportData("Overdue_Loans_Report", headers, rows);
    }

    public ReportData generateMemberActivityReport() {
        String[] headers = {"Member ID", "Code", "Full Name", "Email", "Department", "Identifier", "Status", "Active Loans"};
        List<Member> members = memberDao.findAll(null, null);
        List<String[]> rows = new ArrayList<>();

        for (Member m : members) {
            rows.add(new String[]{
                    String.valueOf(m.getId()),
                    m.getMemberCode(),
                    m.getFullName(),
                    m.getEmail(),
                    m.getDepartment(),
                    m.getIdentifierNumber(),
                    m.getMembershipStatus().getDisplayName(),
                    String.valueOf(m.getActiveLoansCount())
            });
        }
        return new ReportData("Member_Activity_Report", headers, rows);
    }

    public ReportData generateMostBorrowedBooksReport() {
        String[] headers = {"Rank", "Book Title", "Times Borrowed"};
        Map<String, Integer> top = loanDao.getTopBorrowedBooks(20);
        List<String[]> rows = new ArrayList<>();

        int rank = 1;
        for (Map.Entry<String, Integer> entry : top.entrySet()) {
            rows.add(new String[]{
                    String.valueOf(rank++),
                    entry.getKey(),
                    String.valueOf(entry.getValue())
            });
        }
        return new ReportData("Most_Borrowed_Books_Report", headers, rows);
    }

    public ReportData generateFineCollectionsReport() {
        String[] headers = {"Loan ID", "Book Title", "Member Name", "Return Date", "Fine Amount ($)", "Paid", "Waived", "Waiver Justification"};
        List<Loan> loans = loanDao.findAll(null, null, null, null, null, null);
        List<String[]> rows = new ArrayList<>();

        for (Loan l : loans) {
            if (l.getFineAmount().doubleValue() > 0 || l.isFineWaived()) {
                rows.add(new String[]{
                        String.valueOf(l.getId()),
                        l.getBookTitle(),
                        l.getMemberName(),
                        DateUtil.formatDate(l.getReturnDate()),
                        String.format("%.2f", l.getFineAmount().doubleValue()),
                        l.isFinePaid() ? "Yes" : "No",
                        l.isFineWaived() ? "Yes" : "No",
                        l.getWaiverReason() != null ? l.getWaiverReason() : ""
                });
            }
        }
        return new ReportData("Fine_Collections_Report", headers, rows);
    }
}
