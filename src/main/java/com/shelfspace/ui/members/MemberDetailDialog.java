package com.shelfspace.ui.members;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.model.Loan;
import com.shelfspace.model.Member;
import com.shelfspace.service.MemberService;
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

public class MemberDetailDialog extends JDialog {

    public MemberDetailDialog(JFrame parent, Member member, MemberService memberService) {
        super(parent, "Member Profile — " + member.getFullName(), true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(700, 620);
        setLocationRelativeTo(parent);

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.BG_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel nameLbl = new JLabel(member.getFullName());
        nameLbl.setFont(Theme.FONT_TITLE);
        nameLbl.setForeground(Color.WHITE);

        JLabel codeLbl = new JLabel("Member Code: " + member.getMemberCode() + " • " + member.getMembershipStatus().getDisplayName());
        codeLbl.setFont(Theme.FONT_BODY);
        codeLbl.setForeground(Theme.TEXT_MUTED);

        header.add(nameLbl);
        header.add(Box.createVerticalStrut(4));
        header.add(codeLbl);

        // Profile Cards
        JPanel profileCard = new JPanel(new GridLayout(2, 3, 14, 12));
        profileCard.setBackground(Color.WHITE);
        profileCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 24, 18, 24),
                Theme.CARD_BORDER
        ));

        addProfileItem(profileCard, "College Email", member.getEmail());
        addProfileItem(profileCard, "Phone", member.getPhone());
        addProfileItem(profileCard, "Department", member.getDepartment());
        addProfileItem(profileCard, "Student/Staff ID", member.getIdentifierNumber());
        addProfileItem(profileCard, "Account Status", member.getMembershipStatus().getDisplayName());
        addProfileItem(profileCard, "Active Borrowed Loans", String.valueOf(member.getActiveLoansCount()));

        // History Table
        JPanel historyPanel = new JPanel(new BorderLayout(0, 8));
        historyPanel.setOpaque(false);
        historyPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 16, 24));

        JLabel histLbl = new JLabel("Patron Borrowing History & Active Loans");
        histLbl.setFont(Theme.FONT_SUBHEADER);
        histLbl.setForeground(Theme.TEXT_PRIMARY);

        DefaultTableModel historyModel = new DefaultTableModel(new String[]{"Loan ID", "Book Title", "Issue Date", "Due Date", "Return Date", "Fine ($)", "Status"}, 0);
        CustomTable historyTable = new CustomTable(historyModel);
        historyTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());

        List<Loan> loans = memberService.getBorrowingHistory(member.getId());
        for (Loan l : loans) {
            historyModel.addRow(new Object[]{
                    l.getId(), l.getBookTitle(),
                    DateUtil.formatDate(l.getIssueDate()), DateUtil.formatDate(l.getDueDate()),
                    DateUtil.formatDate(l.getReturnDate()),
                    String.format("%.2f", l.getFineAmount().doubleValue()),
                    l.getLoanStatus().getDisplayName()
            });
        }

        historyPanel.add(histLbl, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Center
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(profileCard, BorderLayout.NORTH);
        center.add(historyPanel, BorderLayout.CENTER);

        // Close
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

    private void addProfileItem(JPanel parent, String title, String val) {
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
