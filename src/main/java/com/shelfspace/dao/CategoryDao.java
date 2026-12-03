package com.shelfspace.dao;

import com.shelfspace.model.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryDao {
    List<Category> findAll();
    Optional<Category> findById(int id);
    Optional<Category> findByName(String name);
    int insert(Category category);
}
