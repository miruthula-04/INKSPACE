package com.shelfspace.ui.reports;

import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.service.ReportService;
import com.shelfspace.ui.Theme;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;

public class ReportsPanel extends JPanel {

    private final ReportService reportService;
    private JComboBox<String> reportTypeCombo;
    private JLabel statusLabel;

    private CustomTable table;
    private DefaultTableModel tableModel;
    private ReportService.ReportData currentReportData;

    public ReportsPanel() {
        this.reportService = new ReportService();

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel selectLbl = new JLabel("Select Report:");
        selectLbl.setFont(Theme.FONT_BODY_BOLD);
        selectLbl.setForeground(Theme.TEXT_PRIMARY);

        reportTypeCombo = new JComboBox<>(new String[]{
                "Inventory Summary",
                "Overdue Loans Register",
                "Member Borrowing Activity",
                "Most Borrowed Books",
                "Fine Collection & Waivers"
        });
        reportTypeCombo.setFont(Theme.FONT_BODY);
        reportTypeCombo.setPreferredSize(new Dimension(240, 38));
        reportTypeCombo.addActionListener(e -> generateReport());

        left.add(selectLbl);
        left.add(reportTypeCombo);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        ModernButton runBtn = new ModernButton("⟳ Refresh Report", ModernButton.ButtonType.SECONDARY);
        runBtn.setPreferredSize(new Dimension(135, 38));
        runBtn.addActionListener(e -> generateReport());

        ModernButton exportBtn = new ModernButton("⬇ Export to CSV", ModernButton.ButtonType.PRIMARY);
        exportBtn.setPreferredSize(new Dimension(135, 38));
        exportBtn.addActionListener(e -> exportCsv());

        right.add(runBtn);
        right.add(exportBtn);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        // Table
        tableModel = new DefaultTableModel();
        table = new CustomTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(Theme.CARD_BORDER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel = new JLabel("Select a report type to query database.");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        footer.add(statusLabel, BorderLayout.WEST);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        generateReport();
    }

    public void generateReport() {
        String type = (String) reportTypeCombo.getSelectedItem();
        statusLabel.setText("Compiling report queries...");

        SwingWorker<ReportService.ReportData, Void> worker = new SwingWorker<>() {
            @Override
            protected ReportService.ReportData doInBackground() {
                if ("Overdue Loans Register".equals(type)) {
                    return reportService.generateOverdueLoansReport();
                } else if ("Member Borrowing Activity".equals(type)) {
                    return reportService.generateMemberActivityReport();
                } else if ("Most Borrowed Books".equals(type)) {
                    return reportService.generateMostBorrowedBooksReport();
                } else if ("Fine Collection & Waivers".equals(type)) {
                    return reportService.generateFineCollectionsReport();
                } else {
                    return reportService.generateInventorySummaryReport();
                }
            }

            @Override
            protected void done() {
                try {
                    currentReportData = get();
                    tableModel.setDataVector(
                            currentReportData.rows.toArray(new Object[0][0]),
                            currentReportData.headers
                    );
                    statusLabel.setText(String.format("Report compiled with %d records at %s.",
                            currentReportData.rows.size(),
                            currentReportData.generatedAt.format(com.shelfspace.util.DateUtil.DATETIME_FMT)));
                } catch (Exception ex) {
                    statusLabel.setText("Failed compiling report: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void exportCsv() {
        if (currentReportData == null || currentReportData.rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No report data available to export.", "Empty Report", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Report to CSV");
        fileChooser.setSelectedFile(new File(currentReportData.reportName + "_" + System.currentTimeMillis() + ".csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Comma Separated (*.csv)", "csv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            if (!selectedFile.getName().toLowerCase().endsWith(".csv")) {
                selectedFile = new File(selectedFile.getAbsolutePath() + ".csv");
            }

            try {
                currentReportData.exportToCsv(selectedFile);
                JOptionPane.showMessageDialog(
                        this,
                        "Report exported successfully:\n" + selectedFile.getAbsolutePath(),
                        "Export Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Export failed: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
