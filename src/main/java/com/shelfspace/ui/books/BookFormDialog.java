package com.shelfspace.ui.books;

import com.shelfspace.components.ModernButton;
import com.shelfspace.model.Book;
import com.shelfspace.model.Category;
import com.shelfspace.service.BookService;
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
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.Year;
import java.util.List;

public class BookFormDialog extends JDialog {

    private final BookService bookService;
    private final Integer currentUserId;
    private Book book;
    private boolean saved = false;

    private JTextField isbnField;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JComboBox<Category> categoryComboBox;
    private JSpinner yearSpinner;
    private JTextField shelfField;
    private JSpinner totalCopiesSpinner;

    public BookFormDialog(JFrame parent, BookService bookService, Book bookToEdit, Integer currentUserId) {
        super(parent, bookToEdit == null ? "Add New Book" : "Edit Book Details", true);
        this.bookService = bookService;
        this.book = bookToEdit;
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(520, 560);
        setResizable(false);
        setLocationRelativeTo(parent);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Theme.BG_SIDEBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titleLbl = new JLabel(bookToEdit == null ? "Register New Title" : "Modify Book Record");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);

        JLabel descLbl = new JLabel("Enter catalog metadata, publication details, and physical copy inventory.");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(titleLbl);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(descLbl);

        // Form
        JPanel form = new JPanel(new GridLayout(8, 1, 0, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(18, 24, 18, 24),
                Theme.CARD_BORDER
        ));

        titleField = addTextField(form, "Title *", book != null ? book.getTitle() : "");
        authorField = addTextField(form, "Author(s) *", book != null ? book.getAuthor() : "");
        isbnField = addTextField(form, "ISBN (10 or 13 digits) *", book != null ? book.getIsbn() : "");
        publisherField = addTextField(form, "Publisher", book != null ? book.getPublisher() : "");

        // Category dropdown
        JPanel catPanel = new JPanel(new BorderLayout(0, 4));
        catPanel.setOpaque(false);
        JLabel catLbl = new JLabel("Category");
        catLbl.setFont(Theme.FONT_SMALL_BOLD);
        catLbl.setForeground(Theme.TEXT_SECONDARY);
        categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(Theme.FONT_BODY);
        populateCategories();
        catPanel.add(catLbl, BorderLayout.NORTH);
        catPanel.add(categoryComboBox, BorderLayout.CENTER);
        form.add(catPanel);

        // Year & Shelf grid
        JPanel row2 = new JPanel(new GridLayout(1, 2, 12, 0));
        row2.setOpaque(false);

        int currentYear = Year.now().getValue();
        int initialYear = (book != null && book.getPublicationYear() != null) ? book.getPublicationYear() : currentYear;
        yearSpinner = new JSpinner(new SpinnerNumberModel(initialYear, 1000, currentYear + 2, 1));
        yearSpinner.setFont(Theme.FONT_BODY);
        JPanel yPanel = new JPanel(new BorderLayout(0, 4));
        yPanel.setOpaque(false);
        JLabel yLbl = new JLabel("Publication Year");
        yLbl.setFont(Theme.FONT_SMALL_BOLD);
        yLbl.setForeground(Theme.TEXT_SECONDARY);
        yPanel.add(yLbl, BorderLayout.NORTH);
        yPanel.add(yearSpinner, BorderLayout.CENTER);
        row2.add(yPanel);

        shelfField = new JTextField(book != null ? book.getShelfLocation() : "");
        shelfField.setFont(Theme.FONT_BODY);
        JPanel sPanel = new JPanel(new BorderLayout(0, 4));
        sPanel.setOpaque(false);
        JLabel sLbl = new JLabel("Shelf / Location Tag");
        sLbl.setFont(Theme.FONT_SMALL_BOLD);
        sLbl.setForeground(Theme.TEXT_SECONDARY);
        sPanel.add(sLbl, BorderLayout.NORTH);
        sPanel.add(shelfField, BorderLayout.CENTER);
        row2.add(sPanel);
        form.add(row2);

        // Copies Spinner
        int initialCopies = book != null ? book.getTotalCopies() : 3;
        totalCopiesSpinner = new JSpinner(new SpinnerNumberModel(initialCopies, 1, 9999, 1));
        totalCopiesSpinner.setFont(Theme.FONT_BODY);
        JPanel cPanel = new JPanel(new BorderLayout(0, 4));
        cPanel.setOpaque(false);
        JLabel cLbl = new JLabel("Total Physical Copies *");
        cLbl.setFont(Theme.FONT_SMALL_BOLD);
        cLbl.setForeground(Theme.TEXT_SECONDARY);
        cPanel.add(cLbl, BorderLayout.NORTH);
        cPanel.add(totalCopiesSpinner, BorderLayout.CENTER);
        form.add(cPanel);

        // Bottom Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.ButtonType.SECONDARY);
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.addActionListener(e -> dispose());

        ModernButton saveBtn = new ModernButton(book == null ? "Create Book" : "Save Changes", ModernButton.ButtonType.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(130, 36));
        saveBtn.addActionListener(e -> save());

        footer.add(cancelBtn);
        footer.add(saveBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JTextField addTextField(JPanel parent, String label, String value) {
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

    private void populateCategories() {
        List<Category> list = bookService.getAllCategories();
        for (Category c : list) {
            categoryComboBox.addItem(c);
            if (book != null && book.getCategoryId() != null && book.getCategoryId() == c.getId()) {
                categoryComboBox.setSelectedItem(c);
            }
        }
    }

    private void save() {
        try {
            if (book == null) {
                book = new Book();
            }

            book.setTitle(titleField.getText().trim());
            book.setAuthor(authorField.getText().trim());
            book.setIsbn(isbnField.getText().trim());
            book.setPublisher(publisherField.getText().trim());

            Category selCat = (Category) categoryComboBox.getSelectedItem();
            if (selCat != null) {
                book.setCategoryId(selCat.getId());
                book.setCategoryName(selCat.getName());
            }

            book.setPublicationYear((Integer) yearSpinner.getValue());
            book.setShelfLocation(shelfField.getText().trim());

            int newTotal = (Integer) totalCopiesSpinner.getValue();
            book.setTotalCopies(newTotal);
            if (book.getId() <= 0) {
                book.setAvailableCopies(newTotal);
            }

            bookService.saveBook(book, currentUserId);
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
