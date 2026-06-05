package com.posapp;

import com.posapp.controller.AuthController;
import com.posapp.controller.CategoryController;
import com.posapp.controller.InventoryController;
import com.posapp.controller.ReportController;
import com.posapp.controller.SalesController;
import com.posapp.dao.CategoryDAO;
import com.posapp.dao.ProductDAO;
import com.posapp.dao.SaleDAO;
import com.posapp.dao.UserDAO;
import com.posapp.dao.impl.PostgresCategoryDAO;
import com.posapp.dao.impl.PostgresProductDAO;
import com.posapp.dao.impl.PostgresSaleDAO;
import com.posapp.dao.impl.PostgresUserDAO;
import com.posapp.model.Category;
import com.posapp.model.User;
import com.posapp.util.PasswordUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Application Context - Central dependency injection container.
 * Creates HikariCP connection pool and wires all components.
 */
public class AppContext {
    
    // ===== Connection Pool =====
    private final HikariDataSource dataSource;
    
    // ===== DAOs =====
    private final UserDAO userDAO;
    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;
    private final SaleDAO saleDAO;
    
    // ===== Controllers =====
    private final AuthController authController;
    private final SalesController salesController;
    private final InventoryController inventoryController;
    private final CategoryController categoryController;
    private final ReportController reportController;
    
    public AppContext() {
        System.out.println("🚀 Initializing Café POS System...");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // ===== STEP 0: Create Connection Pool =====
        System.out.println("📡 Connecting to database...");
        
        String dbUrl = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPass = System.getenv("DB_PASS");
        
        if (dbUrl == null || dbUser == null || dbPass == null) {
            throw new RuntimeException(
                "❌ Database environment variables not set!\n" +
                "Please set DB_URL, DB_USER, and DB_PASS.\n" +
                "Run: setx DB_URL \"jdbc:postgresql://...\" (Windows)\n" +
                "  or: export DB_URL=\"jdbc:postgresql://...\" (Mac/Linux)"
            );
        }
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPass);
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(5000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(600000);
        config.setPoolName("CafePOS-Pool");
        
        this.dataSource = new HikariDataSource(config);
        System.out.println("✅ Database connection established");
        
        // ===== STEP 1: Create DAOs =====
        this.userDAO = new PostgresUserDAO(dataSource);
        this.productDAO = new PostgresProductDAO(dataSource);
        this.categoryDAO = new PostgresCategoryDAO(dataSource);
        this.saleDAO = new PostgresSaleDAO(dataSource);
        
        // ===== STEP 2: Create Controllers =====
        System.out.println("🔐 Initializing authentication...");
        this.authController = new AuthController(userDAO);
        this.categoryController = new CategoryController(categoryDAO);
        ensureDefaultUsers();
        ensureDefaultCategories();
        System.out.println("✅ Authentication ready");
        
        // ===== STEP 3: Create Business Controllers =====
        System.out.println("💼 Initializing business controllers...");
        this.salesController = new SalesController(productDAO, saleDAO, authController);
        this.inventoryController = new InventoryController(productDAO);
        this.reportController = new ReportController(saleDAO, productDAO);
        System.out.println("✅ Controllers ready");
        
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("✅ Café POS System initialized successfully!");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    // ===== GETTERS =====
    
    public UserDAO getUserDAO() { return userDAO; }
    public ProductDAO getProductDAO() { return productDAO; }
    public CategoryDAO getCategoryDAO() { return categoryDAO; }
    public CategoryController getCategoryController() { return categoryController; }
    public SaleDAO getSaleDAO() { return saleDAO; }
    public AuthController getAuthController() { return authController; }
    public SalesController getSalesController() { return salesController; }
    public InventoryController getInventoryController() { return inventoryController; }
    public ReportController getReportController() { return reportController; }
    public DataSource getDataSource() { return dataSource; }
    
    public boolean isLoggedIn() { return authController.isLoggedIn(); }
    public String getCurrentUserName() { return authController.getCurrentUserDisplayName(); }
    public boolean isAdmin() { return authController.isAdmin(); }
    
    private void ensureDefaultUsers() {
        ensureDefaultUser("admin", "admin123", "Administrator", "admin");
        ensureDefaultUser("cashier", "cash123", "Cashier User", "cashier");
    }

    private void ensureDefaultCategories() {
        try {
            List<Category> categories = categoryDAO.findAll();
            Set<String> existingNames = new HashSet<>();
            for (Category category : categories) {
                existingNames.add(category.getName());
            }

            List<String> defaultNames = Arrays.asList("Cold Drinks", "Hot Drinks", "Frappe", "Soda");
            for (String defaultName : defaultNames) {
                if (!existingNames.contains(defaultName)) {
                    System.out.println("🔧 Creating default category: " + defaultName);
                    Category category = new Category();
                    category.setName(defaultName);
                    category.setDescription(defaultName + " menu");
                    categoryDAO.save(category);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error ensuring default categories: " + e.getMessage());
        }
    }

    private void ensureDefaultUser(String username, String password, String fullName, String role) {
        try {
            if (!userDAO.existsByUsername(username)) {
                System.out.println("🔧 Creating default user: " + username);
                String hash = PasswordUtil.hash(password);
                User user = new User(username, hash, fullName, role);
                userDAO.save(user);
                System.out.println("✅ Default user created");
                return;
            }

            Optional<User> existing = userDAO.findByUsername(username);
            if (existing.isPresent()) {
                User user = existing.get();
                
                // Verify that the stored password hash actually works
                if (user.getPasswordHash() == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                    System.out.println("🔧 Fixing password hash for: " + username);
                    String newHash = PasswordUtil.hash(password);
                    user.setPasswordHash(newHash);
                    userDAO.updatePassword(user.getId(), newHash);
                    System.out.println("✅ Password fixed");
                }
                
                // Reactivate if inactive
                if (!user.isActive()) {
                    System.out.println("🔧 Reactivating user: " + username);
                    user.setActive(true);
                    userDAO.update(user);
                    System.out.println("✅ User reactivated");
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error ensuring user '" + username + "': " + e.getMessage());
        }
    }

    /**
     * Closes the connection pool on application shutdown.
     */
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("🔌 Connection pool closed.");
        }
    }
}