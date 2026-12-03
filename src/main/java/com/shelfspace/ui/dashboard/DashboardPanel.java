package com.shelfspace.ui.dashboard;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.components.SimpleBarChart;
import com.shelfspace.components.StatCard;
import com.shelfspace.model.DashboardStats;
import com.shelfspace.model.Loan;
import com.shelfspace.service.DashboardService;
import com.shelfspace.ui.Theme;
import com.shelfspace.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {

    private final DashboardService dashboardService;
    private final Consumer<String> onQuickNavigate;

    private StatCard cardTitles;
    private StatCard cardTotalCopies;
    private StatCard cardAvailable;
    private StatCard cardBorrowed;
    private StatCard cardMembers;
    private StatCard cardOverdue;

    private SimpleBarChart trendsChart;
    private SimpleBarChart topBooksChart;

    private CustomTable recentIssuesTable;
    private DefaultTableModel recentIssuesModel;

    private CustomTable recentReturnsTable;
    private DefaultTableModel recentReturnsModel;

    private CustomTable urgentOverdueTable;
    private DefaultTableModel urgentOverdueModel;

    public DashboardPanel(Consumer<String> onQuickNavigate) {
        this.dashboardService = new DashboardService();
        this.onQuickNavigate = onQuickNavigate;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        // 1. Top Bar: Quick Actions & Refresh
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel sectionTitle = new JLabel("Key Performance Indicators");
        sectionTitle.setFont(Theme.FONT_HEADER);
        sectionTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);

        ModernButton btnIssue = new ModernButton("⇄ Issue Book", ModernButton.ButtonType.PRIMARY);
        btnIssue.setPreferredSize(new Dimension(130, 36));
        btnIssue.addActionListener(e -> navigate("Issue & Return"));

        ModernButton btnAddBook = new ModernButton("+ Add Book", ModernButton.ButtonType.SECONDARY);
        btnAddBook.setPreferredSize(new Dimension(110, 36));
        btnAddBook.addActionListener(e -> navigate("Books"));

        ModernButton btnAddMember = new ModernButton("+ Register Member", ModernButton.ButtonType.SECONDARY);
        btnAddMember.setPreferredSize(new Dimension(145, 36));
        btnAddMember.addActionListener(e -> navigate("Members"));

        ModernButton btnRefresh = new ModernButton("⟳ Refresh", ModernButton.ButtonType.SECONDARY);
        btnRefresh.setPreferredSize(new Dimension(95, 36));
        btnRefresh.addActionListener(e -> loadData());

        actionGroup.add(btnIssue);
        actionGroup.add(btnAddBook);
        actionGroup.add(btnAddMember);
        actionGroup.add(btnRefresh);

        topBar.add(sectionTitle, BorderLayout.WEST);
        topBar.add(actionGroup, BorderLayout.EAST);

        // 2. Metric Stat Cards Grid (6 cards)
        JPanel statsGrid = new JPanel(new GridLayout(1, 6, 12, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(800, 110));

        cardTitles = new StatCard("Total Titles", "...", "Catalog inventory", Theme.ACCENT_PRIMARY);
        cardTotalCopies = new StatCard("Physical Copies", "...", "Stock on hand", new Color(0x63, 0x66, 0xF1));
        cardAvailable = new StatCard("Available Copies", "...", "On library shelves", Theme.SUCCESS);
        cardBorrowed = new StatCard("Active Loans", "...", "In circulation", new Color(0x02, 0x84, 0xC7));
        cardMembers = new StatCard("Members", "...", "Active patrons", new Color(0x8B, 0x5C, 0xF6));
        cardOverdue = new StatCard("Overdue Loans", "...", "Requires attention", Theme.DANGER);

        statsGrid.add(cardTitles);
        statsGrid.add(cardTotalCopies);
        statsGrid.add(cardAvailable);
        statsGrid.add(cardBorrowed);
        statsGrid.add(cardMembers);
        statsGrid.add(cardOverdue);

        // 3. Middle Section: Interactive Charts
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setPreferredSize(new Dimension(800, 240));

        trendsChart = new SimpleBarChart("Borrowing Activity Over Time", Theme.ACCENT_PRIMARY);
        topBooksChart = new SimpleBarChart("Most Popular Books Borrowed", new Color(0x63, 0x66, 0xF1));

        chartsPanel.add(trendsChart);
        chartsPanel.add(topBooksChart);

        // 4. Bottom Section: Recent Activity Tables (Tabs)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_SMALL_BOLD);
        tabbedPane.setBackground(Color.WHITE);

        // Tab A: Recently Issued
        recentIssuesModel = new DefaultTableModel(new String[]{"Loan ID", "Book Title", "Member Name", "Issue Date", "Due Date", "Status"}, 0);
        recentIssuesTable = new CustomTable(recentIssuesModel);
        recentIssuesTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        tabbedPane.addTab("Recently Issued Books", new JScrollPane(recentIssuesTable));

        // Tab B: Recent Returns
        recentReturnsModel = new DefaultTableModel(new String[]{"Loan ID", "Book Title", "Member Name", "Return Date", "Fine ($)", "Status"}, 0);
        recentReturnsTable = new CustomTable(recentReturnsModel);
        recentReturnsTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        tabbedPane.addTab("Recent Returns", new JScrollPane(recentReturnsTable));

        // Tab C: Urgent Overdue Loans
        urgentOverdueModel = new DefaultTableModel(new String[]{"Loan ID", "Book Title", "Member Name", "Due Date", "Days Overdue", "Fine ($)"}, 0);
        urgentOverdueTable = new CustomTable(urgentOverdueModel);
        tabbedPane.addTab("Overdue Loans Requiring Attention", new JScrollPane(urgentOverdueTable));

        // Assemble Content
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setOpaque(false);

        centerContainer.add(statsGrid);
        centerContainer.add(Box.createVerticalStrut(16));
        centerContainer.add(chartsPanel);
        centerContainer.add(Box.createVerticalStrut(16));
        centerContainer.add(tabbedPane);

        add(topBar, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);

        // Initial Data Load
        loadData();
    }

    private void navigate(String page) {
        if (onQuickNavigate != null) onQuickNavigate.accept(page);
    }

    public void loadData() {
        SwingWorker<DashboardStats, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardStats doInBackground() {
                return dashboardService.getDashboardStats();
            }

            @Override
            protected void done() {
                try {
                    DashboardStats stats = get();
                    updateUI(stats);
                } catch (Exception ex) {
                    // Log notice
                }
            }
        };
        worker.execute();
    }

    private void updateUI(DashboardStats stats) {
        cardTitles.setValue(String.format("%,d", stats.getTotalTitles()));
        cardTotalCopies.setValue(String.format("%,d", stats.getTotalPhysicalCopies()));
        cardAvailable.setValue(String.format("%,d", stats.getAvailableCopies()));
        cardBorrowed.setValue(String.format("%,d", stats.getCurrentlyBorrowedCopies()));
        cardMembers.setValue(String.format("%,d", stats.getActiveMembers()));
        cardOverdue.setValue(String.format("%,d", stats.getOverdueLoans()));

        // Charts
        trendsChart.setData(stats.getMonthlyBorrowingTrends());
        topBooksChart.setData(stats.getTopBorrowedBooks());

        // Tables
        recentIssuesModel.setRowCount(0);
        for (Loan l : stats.getRecentIssues()) {
            recentIssuesModel.addRow(new Object[]{
                    l.getId(), l.getBookTitle(), l.getMemberName(),
                    DateUtil.formatDate(l.getIssueDate()), DateUtil.formatDate(l.getDueDate()),
                    l.getLoanStatus().getDisplayName()
            });
        }

        recentReturnsModel.setRowCount(0);
        for (Loan l : stats.getRecentReturns()) {
            recentReturnsModel.addRow(new Object[]{
                    l.getId(), l.getBookTitle(), l.getMemberName(),
                    DateUtil.formatDate(l.getReturnDate()), String.format("%.2f", l.getFineAmount().doubleValue()),
                    "Returned"
            });
        }

        urgentOverdueModel.setRowCount(0);
        for (Loan l : stats.getUrgentOverdueLoans()) {
            long days = DateUtil.calculateOverdueDays(l.getDueDate(), null, 0);
            urgentOverdueModel.addRow(new Object[]{
                    l.getId(), l.getBookTitle(), l.getMemberName(),
                    DateUtil.formatDate(l.getDueDate()), days + " days",
                    String.format("%.2f", l.getFineAmount().doubleValue())
            });
        }
    }
}
