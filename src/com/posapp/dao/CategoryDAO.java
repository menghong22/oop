package com.posapp.dao;

import com.posapp.model.Category;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Category operations.
 */
public interface CategoryDAO {

    /**
     * Finds all categories, ordered by name.
     *
     * @return List of categories
     */
    List<Category> findAll();

    /**
     * Finds a category by its ID.
     *
     * @param id The category ID
     * @return Optional containing the Category if found
     */
    Optional<Category> findById(Integer id);

    /**
     * Saves a new category to the database.
     *
     * @param category The category to save
     * @return The saved category with generated ID
     */
    Category save(Category category);

    /**
     * Updates an existing category.
     *
     * @param category The category to update
     */
    void update(Category category);

    /**
     * Deletes a category by ID.
     *
     * @param id The category ID
     */
    void delete(Integer id);
}
