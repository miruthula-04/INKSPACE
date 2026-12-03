package com.shelfspace.ui.books;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.model.Book;
import com.shelfspace.model.Loan;
import com.shelfspace.service.LendingService;
import com.shelfspace.ui.Theme;
import com.shelfspace.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class BookDetailDialog extends JDialog {

    public BookDetailDialog(JFrame parent, Book book, LendingService lendingService) {
        super(parent, "Book Details — " + book.getTitle(), true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(650, 600);
        setLocationRelativeTo(parent);

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.BG_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titleLbl = new JLabel(book.getTitle());
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);

        JLabel authorLbl = new JLabel("by " + book.getAuthor());
        authorLbl.setFont(Theme.FONT_BODY);
        authorLbl.setForeground(Theme.TEXT_MUTED);

        header.add(titleLbl);
        header.add(Box.createVerticalStrut(4));
        header.add(authorLbl);

        // Metadata grid card
        JPanel metaCard = new JPanel(new GridLayout(3, 3, 14, 12));
        metaCard.setBackground(Color.WHITE);
        metaCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 24, 18, 24),
                Theme.CARD_BORDER
        ));

        addMetaItem(metaCard, "ISBN", book.getIsbn());
        addMetaItem(metaCard, "Publisher", book.getPublisher() != null ? book.getPublisher() : "—");
        addMetaItem(metaCard, "Category", book.getCategoryName() != null ? book.getCategoryName() : "General");
        addMetaItem(metaCard, "Year", book.getPublicationYear() != null ? String.valueOf(book.getPublicationYear()) : "—");
        addMetaItem(metaCard, "Shelf Location", book.getShelfLocation() != null ? book.getShelfLocation() : "—");
        addMetaItem(metaCard, "Total Copies", String.valueOf(book.getTotalCopies()));
        addMetaItem(metaCard, "Available Copies", String.valueOf(book.getAvailableCopies()));
        addMetaItem(metaCard, "Borrowed Copies", String.valueOf(book.getBorrowedCopies()));
        addMetaItem(metaCard, "Status", book.isAvailable() ? "Available" : "Out of Stock");

        // Loan History Table
        JPanel historyPanel = new JPanel(new BorderLayout(0, 8));
        historyPanel.setOpaque(false);
        historyPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 16, 24));

        JLabel histLbl = new JLabel("Borrowing History For This Book");
        histLbl.setFont(Theme.FONT_SUBHEADER);
        histLbl.setForeground(Theme.TEXT_PRIMARY);

        DefaultTableModel historyModel = new DefaultTableModel(new String[]{"Loan ID", "Member Name", "Issue Date", "Due Date", "Return Date", "Status"}, 0);
        CustomTable historyTable = new CustomTable(historyModel);
        historyTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());

        List<Loan> loans = lendingService.getAllLoans(null, null, null, book.getId(), null, null);
        for (Loan l : loans) {
            historyModel.addRow(new Object[]{
                    l.getId(), l.getMemberName(),
                    DateUtil.formatDate(l.getIssueDate()), DateUtil.formatDate(l.getDueDate()),
                    DateUtil.formatDate(l.getReturnDate()), l.getLoanStatus().getDisplayName()
            });
        }

        historyPanel.add(histLbl, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Center container
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(metaCard, BorderLayout.NORTH);
        center.add(historyPanel, BorderLayout.CENTER);

        // Close button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 12));
        footer.setOpaque(false);
        ModernButton closeBtn = new ModernButton("Close", ModernButton.ButtonType.SECONDARY);
        closeBtn.setPreferredSize(new Dimension(90, 36));
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void addMetaItem(JPanel parent, String title, String val) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(Theme.TEXT_MUTED);
        JLabel v = new JLabel(val);
        v.setFont(Theme.FONT_BODY_BOLD);
        v.setForeground(Theme.TEXT_PRIMARY);
        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        parent.add(p);
    }
}
