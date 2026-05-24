package com.posapp.util;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Utility class for running background tasks without freezing the UI.
 * 
 * WHY THIS EXISTS:
 * In Java Swing, ALL UI updates happen on the "Event Dispatch Thread" (EDT).
 * If we run a database query on the EDT, the entire application freezes
 * until the query completes. This feels unprofessional and broken.
 * 
 * SwingWorker solves this by:
 * 1. Running the heavy work on a BACKGROUND thread
 * 2. Automatically running the result/error handling back on the EDT
 *    (so we can safely update UI components)
 * 
 * HOW TO USE:
 * <pre>
 * SwingWorkerUtil.execute(
 *     () -> userDAO.findByUsername("admin"),     // Runs in background
 *     user -> statusLabel.setText("Found!"),      // Runs on EDT (success)
 *     error -> statusLabel.setText("Error!")       // Runs on EDT (failure)
 * );
 * </pre>
 */
public class SwingWorkerUtil {

    /**
     * Functional interface for work that returns a result.
     * Like Runnable, but can return a value.
     */
    @FunctionalInterface
    public interface BackgroundTask<T> {
        T execute() throws Exception;
    }

    /**
     * Executes a background task and handles the result on the UI thread.
     * 
     * THIS IS THE MAIN METHOD YOU'LL USE EVERYWHERE.
     * 
     * @param task      The work to do in background (database query, file I/O, etc.)
     * @param onSuccess What to do with the result (update UI, show data, etc.)
     * @param onFailure What to do if something goes wrong (show error message)
     * @param <T>       The type of result the background task returns
     * 
     * Example:
     * SwingWorkerUtil.execute(
     *     () -> productDAO.searchByName("latte"),
     *     products -> productTable.setList(products),
     *     error -> JOptionPane.showMessageDialog(null, "Search failed: " + error.getMessage())
     * );
     */
    public static <T> void execute(
            BackgroundTask<T> task, 
            Consumer<T> onSuccess, 
            Consumer<Exception> onFailure) {
        
        // Create a SwingWorker that does the heavy work on a background thread
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            
            @Override
            protected T doInBackground() throws Exception {
                // THIS RUNS ON A BACKGROUND THREAD
                // Safe to do: database queries, file I/O, calculations
                // NOT safe to do: update JLabels, JTables, or any Swing component
                return task.execute();
            }
            
            @Override
            protected void done() {
                // THIS RUNS ON THE EDT (Event Dispatch Thread)
                // Safe to do: update JLabels, JTables, show dialogs
                // NOT safe to do: long database queries
                try {
                    T result = get();  // Get the result from doInBackground()
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (ExecutionException e) {
                    // ExecutionException wraps the real exception from doInBackground()
                    Throwable cause = e.getCause();
                    if (onFailure != null) {
                        if (cause instanceof Exception) {
                            onFailure.accept((Exception) cause);
                        } else {
                            onFailure.accept(new Exception(cause));
                        }
                    } else {
                        // If no error handler provided, print to console
                        System.err.println("Background task failed: " + cause.getMessage());
                        cause.printStackTrace();
                    }
                } catch (InterruptedException e) {
                    // Thread was interrupted (app is shutting down, etc.)
                    Thread.currentThread().interrupt();
                    if (onFailure != null) {
                        onFailure.accept(new Exception("Task was interrupted", e));
                    }
                }
            }
        };
        
        // Start the worker (launches the background thread)
        worker.execute();
<<<<<<< HEAD
    }
    
    /**
     * Simple version: run a task with no return value (fire-and-forget).
     * Useful for: saving data, logging, etc. where you don't need a result.
     * 
     * Example: SwingWorkerUtil.run(() -> saleDAO.save(sale));
     */
    public static void run(Runnable task) {
        new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                System.err.println("Background task failed: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
}
=======
    }
    
    /**
     * Simple version: run a task with no return value (fire-and-forget).
     * Useful for: saving data, logging, etc. where you don't need a result.
     * 
     * Example: SwingWorkerUtil.run(() -> saleDAO.save(sale));
     */
    public static void run(Runnable task) {
        new Thread(() -> {
            try {
                task.run();
            } catch (Exception e) {
                System.err.println("Background task failed: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
}
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
