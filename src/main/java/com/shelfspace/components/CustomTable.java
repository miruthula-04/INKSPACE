package com.shelfspace.components;

import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class CustomTable extends JTable {

    public CustomTable(TableModel model) {
        super(model);
        initStyle();
    }

    public CustomTable() {
        super();
        initStyle();
    }

    private void initStyle() {
        setRowHeight(38);
        setShowHorizontalLines(true);
        setShowVerticalLines(false);
        setGridColor(Theme.BORDER);
        setSelectionBackground(Theme.SELECTION);
        setSelectionForeground(Theme.TEXT_PRIMARY);
        setFont(Theme.FONT_BODY);
        setFillsViewportHeight(true);
        setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = getTableHeader();
        header.setFont(Theme.FONT_SMALL_BOLD);
        header.setBackground(Theme.BG_MAIN);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new TableCellRenderer() {
            private final DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) defaultRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(Theme.BG_MAIN);
                label.setForeground(Theme.TEXT_SECONDARY);
                label.setFont(Theme.FONT_SMALL_BOLD);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_DARK),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false; // Display tables are read-only; editing happens through dedicated dialogs
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);

        if (c instanceof JLabel label) {
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        }

        if (!isRowSelected(row)) {
            c.setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_ALT);
            c.setForeground(Theme.TEXT_PRIMARY);
        } else {
            c.setBackground(Theme.SELECTION);
            c.setForeground(Theme.ACCENT_PRIMARY);
        }

        return c;
    }
}
