package com.shelfspace.ui.members;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.components.SearchBox;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import com.shelfspace.service.MemberService;
import com.shelfspace.ui.Theme;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class MembersPanel extends JPanel {

    private final MemberService memberService;
    private final Integer currentUserId;

    private SearchBox searchBox;
    private JComboBox<StatusWrapper> statusFilter;
    private JLabel statusLabel;

    private CustomTable table;
    private DefaultTableModel tableModel;
    private List<Member> currentMembers = new ArrayList<>();

    public MembersPanel(Integer currentUserId) {
        this.memberService = new MemberService();
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        // 1. Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        // Filters
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);

        searchBox = new SearchBox("Search by name, ID, code, department...");
        searchBox.setOnSearch(q -> loadMembers());

        statusFilter = new JComboBox<>();
        statusFilter.setPreferredSize(new Dimension(150, 38));
        statusFilter.setFont(Theme.FONT_BODY);
        statusFilter.addItem(new StatusWrapper(null, "All Statuses"));
        for (MemberStatus s : MemberStatus.values()) {
            statusFilter.addItem(new StatusWrapper(s, s.getDisplayName()));
        }
        statusFilter.addActionListener(e -> loadMembers());

        filters.add(searchBox);
        filters.add(statusFilter);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton addBtn = new ModernButton("+ Register Member", ModernButton.ButtonType.PRIMARY);
        addBtn.setPreferredSize(new Dimension(145, 38));
        addBtn.addActionListener(e -> openRegisterDialog());

        ModernButton editBtn = new ModernButton("Edit", ModernButton.ButtonType.SECONDARY);
        editBtn.setPreferredSize(new Dimension(75, 38));
        editBtn.addActionListener(e -> openEditDialog());

        ModernButton historyBtn = new ModernButton("Profile & Loans", ModernButton.ButtonType.SECONDARY);
        historyBtn.setPreferredSize(new Dimension(125, 38));
        historyBtn.addActionListener(e -> openDetailDialog());

        ModernButton toggleStatusBtn = new ModernButton("Toggle Status", ModernButton.ButtonType.SECONDARY);
        toggleStatusBtn.setPreferredSize(new Dimension(115, 38));
        toggleStatusBtn.addActionListener(e -> toggleMemberStatus());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(historyBtn);
        actions.add(toggleStatusBtn);

        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // 2. Table
        String[] columns = {"ID", "Code", "Full Name", "Email", "Phone", "Department", "Identifier", "Active Loans", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new CustomTable(tableModel);

        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(85);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setCellRenderer(new BadgeRenderer());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openDetailDialog();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(Theme.CARD_BORDER);

        // 3. Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel = new JLabel("Loading members...");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        footer.add(statusLabel, BorderLayout.WEST);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadMembers();
    }

    public void loadMembers() {
        String q = searchBox.getText();
        StatusWrapper sel = (StatusWrapper) statusFilter.getSelectedItem();
        MemberStatus status = (sel != null) ? sel.status : null;

        SwingWorker<List<Member>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Member> doInBackground() {
                return memberService.getAllMembers(q, status);
            }

            @Override
            protected void done() {
                try {
                    currentMembers = get();
                    tableModel.setRowCount(0);
                    for (Member m : currentMembers) {
                        tableModel.addRow(new Object[]{
                                m.getId(),
                                m.getMemberCode(),
                                m.getFullName(),
                                m.getEmail(),
                                m.getPhone(),
                                m.getDepartment(),
                                m.getIdentifierNumber(),
                                m.getActiveLoansCount(),
                                m.getMembershipStatus().getDisplayName()
                        });
                    }
                    statusLabel.setText("Showing " + currentMembers.size() + " registered members.");
                } catch (Exception ex) {
                    statusLabel.setText("Error loading members: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private Member getSelectedMember() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentMembers.size()) {
            return currentMembers.get(row);
        }
        return null;
    }

    private void openRegisterDialog() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        MemberFormDialog dialog = new MemberFormDialog(parent, memberService, null, currentUserId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadMembers();
        }
    }

    private void openEditDialog() {
        Member member = getSelectedMember();
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Please select a member row to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        MemberFormDialog dialog = new MemberFormDialog(parent, memberService, member, currentUserId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadMembers();
        }
    }

    private void openDetailDialog() {
        Member member = getSelectedMember();
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Please select a member row to inspect.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        MemberDetailDialog dialog = new MemberDetailDialog(parent, member, memberService);
        dialog.setVisible(true);
    }

    private void toggleMemberStatus() {
        Member member = getSelectedMember();
        if (member == null) {
            JOptionPane.showMessageDialog(this, "Please select a member to change status.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MemberStatus nextStatus = (member.getMembershipStatus() == MemberStatus.ACTIVE) ? MemberStatus.INACTIVE : MemberStatus.ACTIVE;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Change status of " + member.getFullName() + " to " + nextStatus.getDisplayName() + "?",
                "Update Member Status",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                memberService.setMemberStatus(member.getId(), nextStatus, currentUserId);
                loadMembers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error changing status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private record StatusWrapper(MemberStatus status, String name) {
        @Override
        public String toString() {
            return name;
        }
    }
}
