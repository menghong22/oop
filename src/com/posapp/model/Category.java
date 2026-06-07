package com.posapp.model;

/**
 * Category model represents a product category stored in the database.
 *
 * @author POS Team
 */
public class Category {

    private Integer id;
    private String name;
    private String description;
    private Integer parentId;

    public Category() {
    }

    public Category(Integer id, String name, String description, Integer parentId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentId = parentId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    @Override
    public String toString() {
        return (id != null ? id + " - " : "") + name;
    }
}
