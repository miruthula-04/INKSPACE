package com.shelfspace.ui.history;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.components.SearchBox;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import com.shelfspace.service.LendingService;
import com.shelfspace.ui.Theme;
import com.shelfspace.util.DateUtil;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final LendingService lendingService;

    private SearchBox searchBox;
    private JComboBox<StatusItem> statusFilter;
    private JLabel statusLabel;

    private CustomTable table;
    private DefaultTableModel tableModel;
    private List<Loan> currentLoans = new ArrayList<>();

    public HistoryPanel() {
        this.lendingService = new LendingService();

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        // 1. Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);

        searchBox = new SearchBox("Search by title, patron, or loan ID...");
        searchBox.setOnSearch(q -> loadLoans());

        statusFilter = new JComboBox<>();
        statusFilter.setFont(Theme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(150, 38));
        statusFilter.addItem(new StatusItem(null, "All Statuses"));
        statusFilter.addItem(new StatusItem(LoanStatus.ISSUED, "Active / Issued"));
        statusFilter.addItem(new StatusItem(LoanStatus.OVERDUE, "Overdue"));
        statusFilter.addItem(new StatusItem(LoanStatus.RETURNED, "Returned"));
        statusFilter.addActionListener(e -> loadLoans());

        filters.add(searchBox);
        filters.add(statusFilter);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton detailsBtn = new ModernButton("Loan Details", ModernButton.ButtonType.SECONDARY);
        detailsBtn.setPreferredSize(new Dimension(110, 38));
        detailsBtn.addActionListener(e -> showDetails());

        ModernButton refreshBtn = new ModernButton("⟳ Refresh", ModernButton.ButtonType.SECONDARY);
        refreshBtn.setPreferredSize(new Dimension(95, 38));
        refreshBtn.addActionListener(e -> loadLoans());

        actions.add(detailsBtn);
        actions.add(refreshBtn);

        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // 2. Data Table
        String[] cols = {"Loan ID", "Book Title", "ISBN", "Patron", "Code", "Issue Date", "Due Date", "Return Date", "Fine ($)", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new CustomTable(tableModel);

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(85);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(95);
        table.getColumnModel().getColumn(7).setPreferredWidth(95);
        table.getColumnModel().getColumn(8).setPreferredWidth(75);
        table.getColumnModel().getColumn(9).setPreferredWidth(95);
        table.getColumnModel().getColumn(9).setCellRenderer(new BadgeRenderer());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(Theme.CARD_BORDER);

        // 3. Status Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel = new JLabel("Loading loans...");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        footer.add(statusLabel, BorderLayout.WEST);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadLoans();
    }

    public void loadLoans() {
        String q = searchBox.getText();
        StatusItem item = (StatusItem) statusFilter.getSelectedItem();
        LoanStatus status = item != null ? item.status : null;

        SwingWorker<List<Loan>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Loan> doInBackground() {
                return lendingService.getAllLoans(q, status, null, null, null, null);
            }

            @Override
            protected void done() {
                try {
                    currentLoans = get();
                    tableModel.setRowCount(0);
                    for (Loan l : currentLoans) {
                        tableModel.addRow(new Object[]{
                                l.getId(),
                                l.getBookTitle(),
                                l.getBookIsbn(),
                                l.getMemberName(),
                                l.getMemberCode(),
                                DateUtil.formatDate(l.getIssueDate()),
                                DateUtil.formatDate(l.getDueDate()),
                                DateUtil.formatDate(l.getReturnDate()),
                                String.format("%.2f", l.getFineAmount().doubleValue()),
                                l.isOverdue() ? "Overdue" : l.getLoanStatus().getDisplayName()
                        });
                    }
                    statusLabel.setText("Showing " + currentLoans.size() + " loan circulation records.");
                } catch (Exception ex) {
                    statusLabel.setText("Error loading loan records: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentLoans.size()) {
            JOptionPane.showMessageDialog(this, "Please select a loan record from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Loan l = currentLoans.get(row);
        StringBuilder sb = new StringBuilder();
        sb.append("Loan Transaction Record #").append(l.getId()).append("\n\n");
        sb.append("• Book Title: ").append(l.getBookTitle()).append("\n");
        sb.append("• Book ISBN: ").append(l.getBookIsbn()).append("\n");
        sb.append("• Patron: ").append(l.getMemberName()).append(" (").append(l.getMemberCode()).append(")\n");
        sb.append("• Issue Date: ").append(DateUtil.formatDate(l.getIssueDate())).append("\n");
        sb.append("• Due Date: ").append(DateUtil.formatDate(l.getDueDate())).append("\n");
        sb.append("• Return Date: ").append(DateUtil.formatDate(l.getReturnDate())).append("\n");
        sb.append("• Status: ").append(l.isOverdue() ? "OVERDUE" : l.getLoanStatus().name()).append("\n");
        sb.append("• Fine Amount: $").append(String.format("%.2f", l.getFineAmount().doubleValue())).append("\n");
        sb.append("• Fine Paid: ").append(l.isFinePaid() ? "Yes" : "No").append("\n");
        if (l.isFineWaived()) {
            sb.append("• Fine Waived: Yes (Reason: ").append(l.getWaiverReason()).append(")\n");
        }
        if (l.getIssuedByUserName() != null) {
            sb.append("• Issued By: ").append(l.getIssuedByUserName()).append("\n");
        }
        if (l.getReturnedByUserName() != null) {
            sb.append("• Processed By: ").append(l.getReturnedByUserName()).append("\n");
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Loan Details #" + l.getId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private record StatusItem(LoanStatus status, String name) {
        @Override
        public String toString() {
            return name;
        }
    }
}
