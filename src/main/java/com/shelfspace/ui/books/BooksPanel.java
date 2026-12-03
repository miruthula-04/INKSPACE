package com.shelfspace.ui.books;

import com.shelfspace.components.BadgeRenderer;
import com.shelfspace.components.CustomTable;
import com.shelfspace.components.ModernButton;
import com.shelfspace.components.SearchBox;
import com.shelfspace.model.Book;
import com.shelfspace.model.Category;
import com.shelfspace.service.BookService;
import com.shelfspace.service.LendingService;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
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
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

public class BooksPanel extends JPanel {

    private final BookService bookService;
    private final LendingService lendingService;
    private final Integer currentUserId;

    private SearchBox searchBox;
    private JComboBox<CategoryWrapper> categoryFilter;
    private JCheckBox availableOnlyCheck;
    private JLabel statusLabel;

    private CustomTable table;
    private DefaultTableModel tableModel;
    private List<Book> currentBooks = new ArrayList<>();

    public BooksPanel(Integer currentUserId) {
        this.bookService = new BookService();
        this.lendingService = new LendingService();
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        // 1. Controls Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        // Left filter controls
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);

        searchBox = new SearchBox("Search by title, author, ISBN...");
        searchBox.setOnSearch(query -> loadBooks());

        categoryFilter = new JComboBox<>();
        categoryFilter.setPreferredSize(new Dimension(180, 38));
        categoryFilter.setFont(Theme.FONT_BODY);
        populateCategoryFilter();
        categoryFilter.addActionListener(e -> loadBooks());

        availableOnlyCheck = new JCheckBox("Available Only");
        availableOnlyCheck.setFont(Theme.FONT_BODY);
        availableOnlyCheck.setOpaque(false);
        availableOnlyCheck.setForeground(Theme.TEXT_SECONDARY);
        availableOnlyCheck.addActionListener(e -> loadBooks());

        filters.add(searchBox);
        filters.add(categoryFilter);
        filters.add(availableOnlyCheck);

        // Right action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        ModernButton addBtn = new ModernButton("+ Add Book", ModernButton.ButtonType.PRIMARY);
        addBtn.setPreferredSize(new Dimension(115, 38));
        addBtn.addActionListener(e -> openAddDialog());

        ModernButton editBtn = new ModernButton("Edit", ModernButton.ButtonType.SECONDARY);
        editBtn.setPreferredSize(new Dimension(75, 38));
        editBtn.addActionListener(e -> openEditDialog());

        ModernButton detailsBtn = new ModernButton("Details", ModernButton.ButtonType.SECONDARY);
        detailsBtn.setPreferredSize(new Dimension(85, 38));
        detailsBtn.addActionListener(e -> openDetailDialog());

        ModernButton deleteBtn = new ModernButton("Delete", ModernButton.ButtonType.DANGER);
        deleteBtn.setPreferredSize(new Dimension(85, 38));
        deleteBtn.addActionListener(e -> performDelete());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(detailsBtn);
        actions.add(deleteBtn);

        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // 2. Data Table
        String[] columns = {"ID", "ISBN", "Title", "Author", "Category", "Shelf", "Total", "Available", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new CustomTable(tableModel);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(260);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
        table.getColumnModel().getColumn(7).setPreferredWidth(60);
        table.getColumnModel().getColumn(8).setPreferredWidth(110);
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

        // 3. Status Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel = new JLabel("Loading books...");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        footer.add(statusLabel, BorderLayout.WEST);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadBooks();
    }

    private void populateCategoryFilter() {
        categoryFilter.removeAllItems();
        categoryFilter.addItem(new CategoryWrapper(null, "All Categories"));
        for (Category c : bookService.getAllCategories()) {
            categoryFilter.addItem(new CategoryWrapper(c.getId(), c.getName()));
        }
    }

    public void loadBooks() {
        String query = searchBox.getText();
        CategoryWrapper sel = (CategoryWrapper) categoryFilter.getSelectedItem();
        Integer catId = (sel != null) ? sel.id : null;
        boolean availOnly = availableOnlyCheck.isSelected();

        SwingWorker<List<Book>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Book> doInBackground() {
                return bookService.getAllBooks(query, catId, availOnly);
            }

            @Override
            protected void done() {
                try {
                    currentBooks = get();
                    tableModel.setRowCount(0);
                    for (Book b : currentBooks) {
                        String status = b.getAvailableCopies() == 0 ? "Out of Stock" : (b.getAvailableCopies() == b.getTotalCopies() ? "Available" : "Partially Borrowed");
                        tableModel.addRow(new Object[]{
                                b.getId(),
                                b.getIsbn(),
                                b.getTitle(),
                                b.getAuthor(),
                                b.getCategoryName() != null ? b.getCategoryName() : "General",
                                b.getShelfLocation() != null ? b.getShelfLocation() : "—",
                                b.getTotalCopies(),
                                b.getAvailableCopies(),
                                status
                        });
                    }
                    statusLabel.setText("Showing " + currentBooks.size() + " books in library catalog.");
                } catch (Exception ex) {
                    statusLabel.setText("Error loading books: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private Book getSelectedBook() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentBooks.size()) {
            return currentBooks.get(row);
        }
        return null;
    }

    private void openAddDialog() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        BookFormDialog dialog = new BookFormDialog(parent, bookService, null, currentUserId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadBooks();
        }
    }

    private void openEditDialog() {
        Book book = getSelectedBook();
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Please select a book row to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        BookFormDialog dialog = new BookFormDialog(parent, bookService, book, currentUserId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadBooks();
        }
    }

    private void openDetailDialog() {
        Book book = getSelectedBook();
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Please select a book row to inspect.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        BookDetailDialog dialog = new BookDetailDialog(parent, book, lendingService);
        dialog.setVisible(true);
    }

    private void performDelete() {
        Book book = getSelectedBook();
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Please select a book row to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete '" + book.getTitle() + "'?\nThis action will only proceed if there are zero historical or active loans referencing it.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookService.deleteBook(book.getId(), currentUserId);
                JOptionPane.showMessageDialog(this, "Book successfully removed.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBooks();
            } catch (IllegalStateException isEx) {
                JOptionPane.showMessageDialog(this, isEx.getMessage(), "Safe Deletion Blocked", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Deletion failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private record CategoryWrapper(Integer id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }
}
