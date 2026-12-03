package com.shelfspace.dao;

import com.shelfspace.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao {
    List<Book> findAll(String searchQuery, Integer categoryId, Boolean availableOnly);
    Optional<Book> findById(int id);
    Optional<Book> findByIsbn(String isbn);
    int insert(Book book);
    boolean update(Book book);
    boolean delete(int id);
    boolean updateAvailableCopies(Connection conn, int bookId, int delta) throws SQLException;
    boolean hasActiveOrHistoricalLoans(int bookId);
    int countTotalTitles();
    int countTotalCopies();
    int countAvailableCopies();
}
