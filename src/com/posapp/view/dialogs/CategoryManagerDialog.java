package com.posapp.view.dialogs;

import com.posapp.AppContext;
import com.posapp.controller.CategoryController;
import com.posapp.model.Category;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CategoryManagerDialog extends JDialog {

    private final CategoryController categoryController;
    private final DefaultListModel<Category> listModel;
    private JList<Category> categoryList;
    private JButton editButton;
    private JButton deleteButton;

    //Constructor
    public CategoryManagerDialog(Frame parent, AppContext context) {
        super(parent, "Manage Categories", true);
        this.categoryController = context.getCategoryController();
        this.listModel = new DefaultListModel<>();

        initComponents();
        refreshCategoryList();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    // UI Initialization
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Category Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        categoryList = new JList<>(listModel);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryList.addListSelectionListener(e -> updateActionButtons());
        JScrollPane scrollPane = new JScrollPane(categoryList);
        scrollPane.setPreferredSize(new Dimension(360, 240));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Categories"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.setBackground(Color.WHITE);

        JButton addButton = new JButton("Add");
        addButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addButton.addActionListener(e -> openCategoryEditor(null));

        editButton = new JButton("Edit");
        editButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        editButton.addActionListener(e -> openCategoryEditor(categoryList.getSelectedValue()));
        editButton.setEnabled(false);

        deleteButton = new JButton("Delete");
        deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        deleteButton.addActionListener(e -> deleteSelectedCategory());
        deleteButton.setEnabled(false);

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    // Helper Methods
    private void refreshCategoryList() {
        listModel.clear();
        List<Category> categories = categoryController.getAllCategories();
        for (Category category : categories) {
            listModel.addElement(category);
        }
        updateActionButtons();
    }

    // Enable or disable edit/delete buttons based on selection
    private void updateActionButtons() {
        boolean selected = !categoryList.isSelectionEmpty();
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    // Open category editor dialog for adding or editing a category
    private void openCategoryEditor(Category category) {
        CategoryEditorDialog editor = new CategoryEditorDialog(this, category);
        editor.setVisible(true);
        if (editor.isSaved()) {
            refreshCategoryList();
        }
    }

    // Delete the selected category after confirmation
    private void deleteSelectedCategory() {
        Category selected = categoryList.getSelectedValue();
        if (selected == null) {
            return;
        }

        int option = JOptionPane.showConfirmDialog(
            this,
            "Delete category '" + selected.getName() + "'?\nThis will not delete any products, but products assigned to this category may lose their category association.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            try {
                categoryController.removeCategory(selected.getId());
                refreshCategoryList();
            } catch (Exception e) {
                showError("Unable to delete category: " + e.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Inner class for category editor dialog
    private class CategoryEditorDialog extends JDialog {

        private final JTextField nameField;
        private final JTextField descriptionField;
        private boolean saved = false;
        private final Category editingCategory;

        public CategoryEditorDialog(Dialog owner, Category category) {
            super(owner, category == null ? "Add Category" : "Edit Category", true);
            this.editingCategory = category != null ? new Category(category.getId(), category.getName(), category.getDescription(), category.getParentId()) : new Category();

            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
            mainPanel.setBackground(Color.WHITE);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.gridy = 0;

            JLabel nameLabel = new JLabel("Category Name:");
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            mainPanel.add(nameLabel, gbc);

            gbc.gridx = 1;
            nameField = new JTextField(20);
            nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            mainPanel.add(nameField, gbc);

            gbc.gridy = 1;
            gbc.gridx = 0;
            JLabel descriptionLabel = new JLabel("Description:");
            descriptionLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            mainPanel.add(descriptionLabel, gbc);

            gbc.gridx = 1;
            descriptionField = new JTextField(20);
            descriptionField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            mainPanel.add(descriptionField, gbc);

            if (category != null) {
                nameField.setText(category.getName());
                descriptionField.setText(category.getDescription());
            }

            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            actionPanel.setBackground(Color.WHITE);

            JButton saveButton = new JButton("Save");
            saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            saveButton.addActionListener(e -> saveCategory());

            JButton cancelButton = new JButton("Cancel");
            cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cancelButton.addActionListener(e -> dispose());

            actionPanel.add(saveButton);
            actionPanel.add(cancelButton);

            getContentPane().setLayout(new BorderLayout());
            getContentPane().add(mainPanel, BorderLayout.CENTER);
            getContentPane().add(actionPanel, BorderLayout.SOUTH);

            pack();
            setLocationRelativeTo(owner);
            setResizable(false);
        }

        private void saveCategory() {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showError("Category name is required.");
                return;
            }

            editingCategory.setName(name);
            editingCategory.setDescription(descriptionField.getText().trim());

            try {
                if (editingCategory.getId() == null) {
                    categoryController.createCategory(editingCategory.getName(), editingCategory.getDescription());
                } else {
                    categoryController.updateCategory(editingCategory);
                }
                saved = true;
                dispose();
            } catch (Exception e) {
                showError("Unable to save category: " + e.getMessage());
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }
}
