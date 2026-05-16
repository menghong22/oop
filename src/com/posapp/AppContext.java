package com.posapp;

import com.posapp.controller.AuthController;
import com.posapp.controller.InventoryController;
import com.posapp.controller.ReportController;
import com.posapp.controller.SalesController;
import com.posapp.dao.ProductDAO;
import com.posapp.dao.SaleDAO;
import com.posapp.dao.UserDAO;
import com.posapp.dao.impl.PostgresProductDAO;
import com.posapp.dao.impl.PostgresSaleDAO;
import com.posapp.dao.impl.PostgresUserDAO;

/**
 * Application Context - Central dependency injection container.
 * 
 * WHY THIS EXISTS:
 * This is the "wiring" of the entire application. Instead of each class
 * creating its own dependencies (which leads to chaos), AppContext creates
 * everything ONCE and passes dependencies where they're needed.
 * 
 * BENEFITS OF THIS APPROACH:
 * 
 * 1. SINGLE SOURCE OF TRUTH:
 *    There's only ONE instance of each DAO and Controller.
 *    Everyone shares the same objects.
 * 
 * 2. EASY TO SWAP IMPLEMENTATIONS:
 *    Want to switch from PostgreSQL to MySQL?
 *    Just change the DAO implementations here.
 *    The rest of the application doesn't change at all!
 * 
 * 3. TESTABLE:
 *    For testing, create a TestAppContext that provides mock DAOs.
 *    No real database needed for unit tests.
 * 
 * 4. CLEAR DEPENDENCIES:
 *    Looking at this file tells you exactly how the application
 *    is structured and what depends on what.
 * 
 * DEPENDENCY GRAPH:
 * 
 *   AppContext
 *   ├── UserDAO (PostgresUserDAO)
 *   ├── ProductDAO (PostgresProductDAO)
 *   ├── SaleDAO (PostgresSaleDAO)
 *   ├── AuthController → depends on UserDAO
 *   ├── SalesController → depends on ProductDAO, SaleDAO, AuthController
 *   ├── InventoryController → depends on ProductDAO
 *   └── ReportController → depends on SaleDAO, ProductDAO
 * 
 * USAGE:
 *   AppContext context = new AppContext();
 *   context.getAuthController().login("admin", "admin123");
 *   context.getSalesController().addToCart(product);
 * 
 * @author Chin Menghong - Team Leader
 */
public class AppContext {
    
    // ===== DAOs (Data Access Layer) =====
    // These are created FIRST because controllers depend on them
    
    private final UserDAO userDAO;
    private final ProductDAO productDAO;
    private final SaleDAO saleDAO;
    
    // ===== Controllers (Business Logic Layer) =====
    // These depend on DAOs and sometimes on each other
    
    private final AuthController authController;
    private final SalesController salesController;
    private final InventoryController inventoryController;
    private final ReportController reportController;
    
    /**
     * Constructor - Creates and wires ALL components.
     * 
     * ORDER MATTERS:
     * 1. Create DAOs first (no dependencies)
     * 2. Create AuthController (depends on UserDAO)
     * 3. Create other controllers (depend on DAOs + AuthController)
     * 
     * WHY CREATE EVERYTHING AT STARTUP?
     * - Ensures all dependencies are available immediately
     * - Fails fast if something is misconfigured (better than failing mid-operation)
     * - Only one place to initialize everything
     */
    public AppContext() {
        System.out.println("🚀 Initializing Café POS System...");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // ===== STEP 1: Create DAOs =====
        System.out.println("📡 Connecting to database...");
        this.userDAO = new PostgresUserDAO();
        this.productDAO = new PostgresProductDAO();
        this.saleDAO = new PostgresSaleDAO();
        System.out.println("✅ Database connection established");
        
        // ===== STEP 2: Create AuthController =====
        System.out.println("🔐 Initializing authentication...");
        this.authController = new AuthController(userDAO);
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
    // Each getter returns the SINGLE shared instance
    
    /**
     * Gets the UserDAO instance.
     * Used for user-related database operations.
     */
    public UserDAO getUserDAO() {
        return userDAO;
    }
    
    /**
     * Gets the ProductDAO instance.
     * Used for product/menu database operations.
     */
    public ProductDAO getProductDAO() {
        return productDAO;
    }
    
    /**
     * Gets the SaleDAO instance.
     * Used for sales transaction database operations.
     */
    public SaleDAO getSaleDAO() {
        return saleDAO;
    }
    
    /**
     * Gets the AuthController instance.
     * Used for login, logout, and permission checks.
     */
    public AuthController getAuthController() {
        return authController;
    }
    
    /**
     * Gets the SalesController instance.
     * Used for cart management and checkout operations.
     */
    public SalesController getSalesController() {
        return salesController;
    }
    
    /**
     * Gets the InventoryController instance.
     * Used for product management and stock operations.
     */
    public InventoryController getInventoryController() {
        return inventoryController;
    }
    
    /**
     * Gets the ReportController instance.
     * Used for sales reports and analytics.
     */
    public ReportController getReportController() {
        return reportController;
    }
    
    /**
     * Quick access: Checks if a user is currently logged in.
     * Convenience method so views don't need to call getAuthController().isLoggedIn()
     */
    public boolean isLoggedIn() {
        return authController.isLoggedIn();
    }
    
    /**
     * Quick access: Gets the current user's display name.
     */
    public String getCurrentUserName() {
        return authController.getCurrentUserDisplayName();
    }
    
    /**
     * Quick access: Checks if current user is admin.
     */
    public boolean isAdmin() {
        return authController.isAdmin();
    }
}