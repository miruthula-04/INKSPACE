package com.shelfspace.ui.loans;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.components.SearchBox;
import com.shelfspace.model.AppSettings;
import com.shelfspace.model.Book;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import com.shelfspace.model.Member;
import com.shelfspace.service.BookService;
import com.shelfspace.service.LendingService;
import com.shelfspace.service.MemberService;
import com.shelfspace.service.SettingsService;
import com.shelfspace.ui.Theme;
import com.shelfspace.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IssueReturnPanel extends JPanel {

    private final LendingService lendingService;
    private final BookService bookService;
    private final MemberService memberService;
    private final SettingsService settingsService;
    private final Integer currentUserId;

    // --- Tab 1: Issue State ---
    private JComboBox<MemberItem> issueMemberCombo;
    private JComboBox<BookItem> issueBookCombo;
    private JLabel memberDetailsLabel;
    private JLabel bookDetailsLabel;
    private JLabel issueDateLabel;
    private JLabel dueDateLabel;
    private ModernButton btnConfirmIssue;
    private AppSettings cachedSettings;

    // --- Tab 2: Return State ---
    private SearchBox returnSearchBox;
    private CustomTable activeLoansTable;
    private DefaultTableModel activeLoansModel;
    private List<Loan> currentActiveLoans = new ArrayList<>();
    private Loan selectedReturnLoan;

    private JLabel returnBookLabel;
    private JLabel returnMemberLabel;
    private JLabel returnDueLabel;
    private JLabel returnOverdueLabel;
    private JLabel returnFineLabel;
    private JCheckBox waiveFineCheck;
    private JTextField waiverReasonField;
    private ModernButton btnConfirmReturn;

    public IssueReturnPanel(Integer currentUserId) {
        this.lendingService = new LendingService();
        this.bookService = new BookService();
        this.memberService = new MemberService();
        this.settingsService = new SettingsService();
        this.currentUserId = currentUserId;
        this.cachedSettings = settingsService.getSettings();

        setLayout(new BorderLayout());
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_SUBHEADER);
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("⇄ Issue Book to Member", createIssueTab());
        tabbedPane.addTab("✓ Process Book Return", createReturnTab());

        add(tabbedPane, BorderLayout.CENTER);

        // Initial Data Load
        refreshIssueDropdowns();
        loadActiveLoansForReturn();
    }

    // =========================================================================
    // 1. ISSUE TAB
    // =========================================================================
    private JPanel createIssueTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Two Column Cards: Left Selectors, Right Summary & Confirm
        JPanel split = new JPanel(new GridLayout(1, 2, 20, 0));
        split.setOpaque(false);

        // Left Card: Selection
        JPanel leftCard = new JPanel();
        leftCard.setLayout(new BoxLayout(leftCard, BoxLayout.Y_AXIS));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(Theme.CARD_BORDER);

        JLabel leftTitle = new JLabel("1. Select Patron & Book");
        leftTitle.setFont(Theme.FONT_HEADER);
        leftTitle.setForeground(Theme.TEXT_PRIMARY);

        // Member selector
        JLabel memberLbl = new JLabel("Borrowing Member *");
        memberLbl.setFont(Theme.FONT_SMALL_BOLD);
        memberLbl.setForeground(Theme.TEXT_SECONDARY);
        issueMemberCombo = new JComboBox<>();
        issueMemberCombo.setFont(Theme.FONT_BODY);
        issueMemberCombo.setPreferredSize(new Dimension(360, 38));
        issueMemberCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        issueMemberCombo.addActionListener(e -> onMemberSelected());

        // Book selector
        JLabel bookLbl = new JLabel("Book Title to Issue *");
        bookLbl.setFont(Theme.FONT_SMALL_BOLD);
        bookLbl.setForeground(Theme.TEXT_SECONDARY);
        issueBookCombo = new JComboBox<>();
        issueBookCombo.setFont(Theme.FONT_BODY);
        issueBookCombo.setPreferredSize(new Dimension(360, 38));
        issueBookCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        issueBookCombo.addActionListener(e -> onBookSelected());

        ModernButton refreshBtn = new ModernButton("⟳ Refresh Lists", ModernButton.ButtonType.SECONDARY);
        refreshBtn.setPreferredSize(new Dimension(130, 34));
        refreshBtn.addActionListener(e -> refreshIssueDropdowns());

        leftCard.add(leftTitle);
        leftCard.add(Box.createVerticalStrut(16));
        leftCard.add(memberLbl);
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(issueMemberCombo);
        leftCard.add(Box.createVerticalStrut(14));
        leftCard.add(bookLbl);
        leftCard.add(Box.createVerticalStrut(4));
        leftCard.add(issueBookCombo);
        leftCard.add(Box.createVerticalStrut(16));
        leftCard.add(refreshBtn);
        leftCard.add(Box.createVerticalGlue());

        // Right Card: Transaction Verification & Confirmation
        JPanel rightCard = new JPanel();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(Theme.CARD_BORDER);

        JLabel rightTitle = new JLabel("2. Loan Parameters & Verification");
        rightTitle.setFont(Theme.FONT_HEADER);
        rightTitle.setForeground(Theme.TEXT_PRIMARY);

        // Patron Card
        memberDetailsLabel = new JLabel("<html><b>Member:</b> Please select a member</html>");
        memberDetailsLabel.setFont(Theme.FONT_BODY);
        memberDetailsLabel.setForeground(Theme.TEXT_PRIMARY);

        // Book Card
        bookDetailsLabel = new JLabel("<html><b>Book:</b> Please select a title</html>");
        bookDetailsLabel.setFont(Theme.FONT_BODY);
        bookDetailsLabel.setForeground(Theme.TEXT_PRIMARY);

        LocalDate today = LocalDate.now();
        LocalDate due = today.plusDays(cachedSettings.getLoanDurationDays());

        issueDateLabel = new JLabel("Issue Date: " + DateUtil.formatDate(today));
        issueDateLabel.setFont(Theme.FONT_BODY);
        issueDateLabel.setForeground(Theme.TEXT_SECONDARY);

        dueDateLabel = new JLabel("Due Date: " + DateUtil.formatDate(due) + " (" + cachedSettings.getLoanDurationDays() + " days)");
        dueDateLabel.setFont(Theme.FONT_BODY_BOLD);
        dueDateLabel.setForeground(Theme.ACCENT_PRIMARY);

        btnConfirmIssue = new ModernButton("Confirm Loan Issuance", ModernButton.ButtonType.PRIMARY);
        btnConfirmIssue.setPreferredSize(new Dimension(240, 42));
        btnConfirmIssue.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnConfirmIssue.addActionListener(e -> performIssue());

        rightCard.add(rightTitle);
        rightCard.add(Box.createVerticalStrut(16));
        rightCard.add(memberDetailsLabel);
        rightCard.add(Box.createVerticalStrut(12));
        rightCard.add(bookDetailsLabel);
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(issueDateLabel);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(dueDateLabel);
        rightCard.add(Box.createVerticalStrut(24));
        rightCard.add(btnConfirmIssue);
        rightCard.add(Box.createVerticalGlue());

        split.add(leftCard);
        split.add(rightCard);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshIssueDropdowns() {
        cachedSettings = settingsService.getSettings();

        // Populate Members
        issueMemberCombo.removeAllItems();
        List<Member> members = memberService.getAllMembers(null, null);
        for (Member m : members) {
            issueMemberCombo.addItem(new MemberItem(m));
        }

        // Populate Books
        issueBookCombo.removeAllItems();
        List<Book> books = bookService.getAllBooks(null, null, null);
        for (Book b : books) {
            issueBookCombo.addItem(new BookItem(b));
        }

        onMemberSelected();
        onBookSelected();
    }

    private void onMemberSelected() {
        MemberItem mi = (MemberItem) issueMemberCombo.getSelectedItem();
        if (mi == null || mi.member == null) {
            memberDetailsLabel.setText("<html><b>Member:</b> None selected</html>");
            return;
        }
        Member m = mi.member;
        String statusColor = m.isActive() ? "#059669" : "#DC2626";
        memberDetailsLabel.setText(String.format(
                "<html><b>Patron:</b> %s (%s)<br/>" +
                "<b>Email:</b> %s | <b>Dept:</b> %s<br/>" +
                "<b>Account Status:</b> <span style='color:%s;'>%s</span> | <b>Active Loans:</b> %d / %d</html>",
                m.getFullName(), m.getMemberCode(), m.getEmail(), m.getDepartment(),
                statusColor, m.getMembershipStatus().getDisplayName(),
                m.getActiveLoansCount(), cachedSettings.getMaxLoansPerMember()
        ));
        validateIssueState();
    }

    private void onBookSelected() {
        BookItem bi = (BookItem) issueBookCombo.getSelectedItem();
        if (bi == null || bi.book == null) {
            bookDetailsLabel.setText("<html><b>Book:</b> None selected</html>");
            return;
        }
        Book b = bi.book;
        String availColor = b.isAvailable() ? "#059669" : "#DC2626";
        bookDetailsLabel.setText(String.format(
                "<html><b>Title:</b> %s<br/>" +
                "<b>Author:</b> %s | <b>ISBN:</b> %s<br/>" +
                "<b>Shelf Location:</b> %s<br/>" +
                "<b>Stock:</b> <span style='color:%s;'>%d Available</span> of %d Total</html>",
                b.getTitle(), b.getAuthor(), b.getIsbn(),
                b.getShelfLocation() != null ? b.getShelfLocation() : "General Stacks",
                availColor, b.getAvailableCopies(), b.getTotalCopies()
        ));
        validateIssueState();
    }

    private void validateIssueState() {
        MemberItem mi = (MemberItem) issueMemberCombo.getSelectedItem();
        BookItem bi = (BookItem) issueBookCombo.getSelectedItem();

        boolean canIssue = true;
        String reason = "";

        if (mi == null || mi.member == null || bi == null || bi.book == null) {
            canIssue = false;
        } else {
            if (!mi.member.isActive()) {
                canIssue = false;
                reason = " (Member Inactive)";
            } else if (mi.member.getActiveLoansCount() >= cachedSettings.getMaxLoansPerMember()) {
                canIssue = false;
                reason = " (Borrowing Quota Reached)";
            } else if (bi.book.getAvailableCopies() <= 0) {
                canIssue = false;
                reason = " (Out of Stock)";
            }
        }

        btnConfirmIssue.setEnabled(canIssue);
        btnConfirmIssue.setText(canIssue ? "Confirm Loan Issuance" : "Cannot Issue" + reason);
    }

    private void performIssue() {
        MemberItem mi = (MemberItem) issueMemberCombo.getSelectedItem();
        BookItem bi = (BookItem) issueBookCombo.getSelectedItem();
        if (mi == null || bi == null) return;

        try {
            Loan loan = lendingService.issueBook(bi.book.getId(), mi.member.getId(), currentUserId, LocalDate.now(), null);
            JOptionPane.showMessageDialog(
                    this,
                    String.format("Loan #%d successfully created!\n\nBook: %s\nPatron: %s\nDue Date: %s",
                            loan.getId(), bi.book.getTitle(), mi.member.getFullName(), DateUtil.formatDate(loan.getDueDate())),
                    "Issue Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
            refreshIssueDropdowns();
            loadActiveLoansForReturn();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Loan Issuance Failed:\n" + ex.getMessage(), "Transaction Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 2. RETURN TAB
    // =========================================================================
    private JPanel createReturnTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Top Filter Bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        returnSearchBox = new SearchBox("Search active loans by book, patron name, or loan ID...");
        returnSearchBox.setOnSearch(q -> filterActiveLoans(q));

        ModernButton refreshBtn = new ModernButton("⟳ Refresh Loans", ModernButton.ButtonType.SECONDARY);
        refreshBtn.setPreferredSize(new Dimension(130, 38));
        refreshBtn.addActionListener(e -> loadActiveLoansForReturn());

        topBar.add(returnSearchBox, BorderLayout.CENTER);
        topBar.add(refreshBtn, BorderLayout.EAST);

        // Split View: Table on Left (60%), Return Settlement Card on Right (40%)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        // Table
        String[] cols = {"Loan ID", "Book Title", "Patron Name", "Issue Date", "Due Date", "Status"};
        activeLoansModel = new DefaultTableModel(cols, 0);
        activeLoansTable = new CustomTable(activeLoansModel);
        activeLoansTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        activeLoansTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onReturnLoanSelected();
            }
        });

        JScrollPane tableScroll = new JScrollPane(activeLoansTable);
        tableScroll.setBorder(Theme.CARD_BORDER);

        // Settlement Card
        JPanel settlementCard = new JPanel();
        settlementCard.setLayout(new BoxLayout(settlementCard, BoxLayout.Y_AXIS));
        settlementCard.setBackground(Color.WHITE);
        settlementCard.setBorder(Theme.CARD_BORDER);
        settlementCard.setPreferredSize(new Dimension(320, 400));

        JLabel setHeader = new JLabel("Return Settlement & Fine Review");
        setHeader.setFont(Theme.FONT_HEADER);
        setHeader.setForeground(Theme.TEXT_PRIMARY);

        returnBookLabel = new JLabel("<html><b>Book:</b> Select a loan to inspect</html>");
        returnBookLabel.setFont(Theme.FONT_BODY);

        returnMemberLabel = new JLabel("<html><b>Patron:</b> —</html>");
        returnMemberLabel.setFont(Theme.FONT_BODY);

        returnDueLabel = new JLabel("Due Date: —");
        returnDueLabel.setFont(Theme.FONT_BODY);

        returnOverdueLabel = new JLabel("Overdue Duration: —");
        returnOverdueLabel.setFont(Theme.FONT_BODY);

        returnFineLabel = new JLabel("Assessed Fine: $0.00");
        returnFineLabel.setFont(Theme.FONT_HEADER);
        returnFineLabel.setForeground(Theme.TEXT_PRIMARY);

        waiveFineCheck = new JCheckBox("Explicitly Waive Fine");
        waiveFineCheck.setFont(Theme.FONT_BODY_BOLD);
        waiveFineCheck.setOpaque(false);
        waiveFineCheck.setForeground(Theme.WARNING);
        waiveFineCheck.addActionListener(e -> waiverReasonField.setEnabled(waiveFineCheck.isSelected()));

        waiverReasonField = new JTextField();
        waiverReasonField.setFont(Theme.FONT_BODY);
        waiverReasonField.setEnabled(false);
        waiverReasonField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        btnConfirmReturn = new ModernButton("Process Return", ModernButton.ButtonType.SUCCESS);
        btnConfirmReturn.setPreferredSize(new Dimension(220, 40));
        btnConfirmReturn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnConfirmReturn.setEnabled(false);
        btnConfirmReturn.addActionListener(e -> performReturn());

        settlementCard.add(setHeader);
        settlementCard.add(Box.createVerticalStrut(14));
        settlementCard.add(returnBookLabel);
        settlementCard.add(Box.createVerticalStrut(8));
        settlementCard.add(returnMemberLabel);
        settlementCard.add(Box.createVerticalStrut(8));
        settlementCard.add(returnDueLabel);
        settlementCard.add(Box.createVerticalStrut(8));
        settlementCard.add(returnOverdueLabel);
        settlementCard.add(Box.createVerticalStrut(12));
        settlementCard.add(returnFineLabel);
        settlementCard.add(Box.createVerticalStrut(12));
        settlementCard.add(waiveFineCheck);
        settlementCard.add(Box.createVerticalStrut(4));
        settlementCard.add(new JLabel("Waiver Justification Reason:"));
        settlementCard.add(Box.createVerticalStrut(4));
        settlementCard.add(waiverReasonField);
        settlementCard.add(Box.createVerticalStrut(18));
        settlementCard.add(btnConfirmReturn);
        settlementCard.add(Box.createVerticalGlue());

        splitPane.setLeftComponent(tableScroll);
        splitPane.setRightComponent(settlementCard);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    public void loadActiveLoansForReturn() {
        SwingWorker<List<Loan>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Loan> doInBackground() {
                return lendingService.getAllLoans(null, null, null, null, null, null)
                        .stream()
                        .filter(l -> l.getLoanStatus() == LoanStatus.ISSUED || l.getLoanStatus() == LoanStatus.OVERDUE)
                        .toList();
            }

            @Override
            protected void done() {
                try {
                    currentActiveLoans = get();
                    filterActiveLoans(returnSearchBox != null ? returnSearchBox.getText() : "");
                } catch (Exception ignored) {}
            }
        };
        worker.execute();
    }

    private void filterActiveLoans(String query) {
        activeLoansModel.setRowCount(0);
        String q = query != null ? query.trim().toLowerCase() : "";

        for (Loan l : currentActiveLoans) {
            boolean match = q.isEmpty()
                    || l.getBookTitle().toLowerCase().contains(q)
                    || l.getMemberName().toLowerCase().contains(q)
                    || String.valueOf(l.getId()).contains(q);

            if (match) {
                activeLoansModel.addRow(new Object[]{
                        l.getId(),
                        l.getBookTitle(),
                        l.getMemberName(),
                        DateUtil.formatDate(l.getIssueDate()),
                        DateUtil.formatDate(l.getDueDate()),
                        l.isOverdue() ? "Overdue" : "Issued"
                });
            }
        }
    }

    private void onReturnLoanSelected() {
        int row = activeLoansTable.getSelectedRow();
        if (row < 0) {
            selectedReturnLoan = null;
            btnConfirmReturn.setEnabled(false);
            return;
        }

        int loanId = (int) activeLoansTable.getValueAt(row, 0);
        selectedReturnLoan = currentActiveLoans.stream()
                .filter(l -> l.getId() == loanId)
                .findFirst()
                .orElse(null);

        if (selectedReturnLoan != null) {
            LendingService.ReturnPreview preview = lendingService.previewReturn(selectedReturnLoan.getId(), LocalDate.now());

            returnBookLabel.setText("<html><b>Book:</b> " + preview.bookTitle + "</html>");
            returnMemberLabel.setText("<html><b>Patron:</b> " + preview.memberName + "</html>");
            returnDueLabel.setText("Due Date: " + DateUtil.formatDate(preview.dueDate));

            if (preview.overdueDays > 0) {
                returnOverdueLabel.setText(String.format("<html><b>Overdue:</b> <span style='color:#DC2626;'>%d days late</span></html>", preview.overdueDays));
                returnFineLabel.setText(String.format("Assessed Fine: $%.2f", preview.calculatedFine.doubleValue()));
                returnFineLabel.setForeground(Theme.DANGER);
                waiveFineCheck.setVisible(true);
            } else {
                returnOverdueLabel.setText("Overdue: On time / protected by grace period");
                returnFineLabel.setText("Assessed Fine: $0.00");
                returnFineLabel.setForeground(Theme.SUCCESS);
                waiveFineCheck.setSelected(false);
                waiveFineCheck.setVisible(false);
                waiverReasonField.setEnabled(false);
            }

            btnConfirmReturn.setEnabled(true);
        }
    }

    private void performReturn() {
        if (selectedReturnLoan == null) return;

        boolean waive = waiveFineCheck.isSelected();
        String reason = waiverReasonField.getText().trim();

        if (waive && reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide a reason for waiving the overdue fine.", "Waiver Reason Required", JOptionPane.WARNING_MESSAGE);
            waiverReasonField.requestFocusInWindow();
            return;
        }

        try {
            lendingService.returnBook(selectedReturnLoan.getId(), currentUserId, LocalDate.now(), waive, reason);
            JOptionPane.showMessageDialog(
                    this,
                    "Book return completed successfully!\nAvailable inventory has been replenished.",
                    "Return Processed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Reset return settlement UI
            selectedReturnLoan = null;
            btnConfirmReturn.setEnabled(false);
            returnBookLabel.setText("<html><b>Book:</b> Select a loan to inspect</html>");
            returnMemberLabel.setText("<html><b>Patron:</b> —</html>");
            returnDueLabel.setText("Due Date: —");
            returnOverdueLabel.setText("Overdue Duration: —");
            returnFineLabel.setText("Assessed Fine: $0.00");
            waiveFineCheck.setSelected(false);
            waiverReasonField.setText("");

            loadActiveLoansForReturn();
            refreshIssueDropdowns();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Return Failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private record MemberItem(Member member) {
        @Override
        public String toString() {
            return member.getFullName() + " [" + member.getMemberCode() + "]";
        }
    }

    private record BookItem(Book book) {
        @Override
        public String toString() {
            return book.getTitle() + " (" + book.getAvailableCopies() + "/" + book.getTotalCopies() + " avail)";
        }
    }
}
