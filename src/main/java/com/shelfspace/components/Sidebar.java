package com.shelfspace.components;

import com.shelfspace.model.Role;
import com.shelfspace.model.User;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    public static final String PAGE_OVERVIEW = "Overview";
    public static final String PAGE_BOOKS = "Books";
    public static final String PAGE_MEMBERS = "Members";
    public static final String PAGE_ISSUE_RETURN = "Issue & Return";
    public static final String PAGE_HISTORY = "Borrowing History";
    public static final String PAGE_REPORTS = "Reports";
    public static final String PAGE_SETTINGS = "Settings";

    private final List<NavItem> navItems = new ArrayList<>();
    private String selectedPage = PAGE_OVERVIEW;
    private Consumer<String> onNavigate;
    private final JPanel itemsContainer;

    public Sidebar(User currentUser, Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SIDEBAR);
        setPreferredSize(new Dimension(230, 700));

        // 1. Header (Brand)
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));

        JLabel logoLabel = new JLabel("✦ SHELFSPACE");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logoLabel.setForeground(Color.WHITE);

        JLabel tagLabel = new JLabel("A smarter way to manage");
        tagLabel.setFont(Theme.FONT_SMALL);
        tagLabel.setForeground(Theme.TEXT_MUTED);

        brandPanel.add(logoLabel, BorderLayout.NORTH);
        brandPanel.add(tagLabel, BorderLayout.SOUTH);

        // 2. Navigation items
        itemsContainer = new JPanel();
        itemsContainer.setLayout(new BoxLayout(itemsContainer, BoxLayout.Y_AXIS));
        itemsContainer.setOpaque(false);
        itemsContainer.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        addNavItem(PAGE_OVERVIEW, "⊞  Overview", false);
        addNavItem(PAGE_BOOKS, "📖  Books", false);
        addNavItem(PAGE_MEMBERS, "👥  Members", false);
        addNavItem(PAGE_ISSUE_RETURN, "⇄  Issue & Return", false);
        addNavItem(PAGE_HISTORY, "📋  Borrowing History", false);
        addNavItem(PAGE_REPORTS, "📊  Reports", false);

        boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;
        addNavItem(PAGE_SETTINGS, "⚙  Settings", !isAdmin);

        // 3. User Badge & Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BG_SIDEBAR_ACTIVE),
                BorderFactory.createEmptyBorder(16, 18, 20, 18)
        ));

        String userDisplay = currentUser != null ? currentUser.getFullName() : "Administrator";
        String roleDisplay = currentUser != null ? currentUser.getRole().getDisplayName() : "Admin";

        JLabel userLabel = new JLabel(userDisplay);
        userLabel.setFont(Theme.FONT_BODY_BOLD);
        userLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel(roleDisplay.toUpperCase());
        roleLabel.setFont(Theme.FONT_SMALL_BOLD);
        roleLabel.setForeground(Theme.ACCENT_PRIMARY);

        footerPanel.add(userLabel, BorderLayout.NORTH);
        footerPanel.add(roleLabel, BorderLayout.SOUTH);

        add(brandPanel, BorderLayout.NORTH);
        add(itemsContainer, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void addNavItem(String id, String label, boolean adminOnly) {
        NavItem item = new NavItem(id, label, adminOnly);
        navItems.add(item);
        itemsContainer.add(item);
        itemsContainer.add(Box.createVerticalStrut(4));
    }

    public void selectPage(String pageId) {
        this.selectedPage = pageId;
        for (NavItem item : navItems) {
            item.setSelected(item.pageId.equals(pageId));
        }
        repaint();
    }

    private class NavItem extends JPanel {
        final String pageId;
        final String labelText;
        final boolean adminOnly;
        boolean selected = false;
        boolean hovered = false;

        NavItem(String pageId, String labelText, boolean adminOnly) {
            this.pageId = pageId;
            this.labelText = labelText;
            this.adminOnly = adminOnly;

            setLayout(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(206, 40));
            setMaximumSize(new Dimension(206, 40));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (pageId.equals(selectedPage)) {
                selected = true;
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    selectPage(pageId);
                    if (onNavigate != null) {
                        onNavigate.accept(pageId);
                    }
                }
            });
        }

        void setSelected(boolean sel) {
            this.selected = sel;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (selected) {
                g2.setColor(Theme.BG_SIDEBAR_ACTIVE);
                g2.fillRoundRect(0, 0, w, h, 8, 8);

                // Blue active pill on left
                g2.setColor(Theme.ACCENT_PRIMARY);
                g2.fillRoundRect(2, 6, 4, h - 12, 3, 3);
            } else if (hovered) {
                g2.setColor(Theme.BG_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
            }

            g2.setFont(selected ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
            g2.setColor(selected ? Theme.TEXT_SIDEBAR_ACTIVE : (hovered ? Color.WHITE : Theme.TEXT_SIDEBAR));

            FontMetrics fm = g2.getFontMetrics();
            int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(labelText, 16, textY);

            if (adminOnly) {
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("Admin", w - 45, textY);
            }

            g2.dispose();
        }
    }
}
