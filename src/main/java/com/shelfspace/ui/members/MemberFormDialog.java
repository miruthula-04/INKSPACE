package com.shelfspace.ui.members;

import com.shelfspace.components.ModernButton;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import com.shelfspace.service.MemberService;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class MemberFormDialog extends JDialog {

    private final MemberService memberService;
    private final Integer currentUserId;
    private Member member;
    private boolean saved = false;

    private JTextField codeField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField deptField;
    private JTextField idNumberField;
    private JComboBox<MemberStatus> statusComboBox;

    public MemberFormDialog(JFrame parent, MemberService memberService, Member memberToEdit, Integer currentUserId) {
        super(parent, memberToEdit == null ? "Register Member" : "Edit Member Details", true);
        this.memberService = memberService;
        this.member = memberToEdit;
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(480, 560);
        setResizable(false);
        setLocationRelativeTo(parent);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Theme.BG_SIDEBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titleLbl = new JLabel(memberToEdit == null ? "New Member Registration" : "Edit Member Record");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);

        JLabel descLbl = new JLabel("Enroll or modify student and faculty patron information.");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(titleLbl);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(descLbl);

        // Form
        JPanel form = new JPanel(new GridLayout(7, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 24, 18, 24),
                Theme.CARD_BORDER
        ));

        nameField = addField(form, "Full Name *", member != null ? member.getFullName() : "");
        emailField = addField(form, "College Email *", member != null ? member.getEmail() : "");
        phoneField = addField(form, "Phone Number *", member != null ? member.getPhone() : "");
        deptField = addField(form, "Department / Major *", member != null ? member.getDepartment() : "");
        idNumberField = addField(form, "Student or Staff ID *", member != null ? member.getIdentifierNumber() : "");
        codeField = addField(form, "Member Code (Leave blank to auto-generate)", member != null ? member.getMemberCode() : "");

        // Status
        JPanel sPanel = new JPanel(new BorderLayout(0, 4));
        sPanel.setOpaque(false);
        JLabel sLbl = new JLabel("Membership Status");
        sLbl.setFont(Theme.FONT_SMALL_BOLD);
        sLbl.setForeground(Theme.TEXT_SECONDARY);
        statusComboBox = new JComboBox<>(MemberStatus.values());
        statusComboBox.setFont(Theme.FONT_BODY);
        if (member != null) statusComboBox.setSelectedItem(member.getMembershipStatus());
        sPanel.add(sLbl, BorderLayout.NORTH);
        sPanel.add(statusComboBox, BorderLayout.CENTER);
        form.add(sPanel);

        // Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.ButtonType.SECONDARY);
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.addActionListener(e -> dispose());

        ModernButton saveBtn = new ModernButton(member == null ? "Register Member" : "Save Changes", ModernButton.ButtonType.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(140, 36));
        saveBtn.addActionListener(e -> save());

        footer.add(cancelBtn);
        footer.add(saveBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JTextField addField(JPanel parent, String label, String value) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        JTextField tf = new JTextField(value);
        tf.setFont(Theme.FONT_BODY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        parent.add(p);
        return tf;
    }

    private void save() {
        try {
            if (member == null) {
                member = new Member();
            }

            member.setFullName(nameField.getText().trim());
            member.setEmail(emailField.getText().trim());
            member.setPhone(phoneField.getText().trim());
            member.setDepartment(deptField.getText().trim());
            member.setIdentifierNumber(idNumberField.getText().trim());
            member.setMemberCode(codeField.getText().trim());
            member.setMembershipStatus((MemberStatus) statusComboBox.getSelectedItem());

            memberService.saveMember(member, currentUserId);
            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
