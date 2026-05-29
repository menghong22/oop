package com.posapp.util;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class SwingWorkerUtil {

    @FunctionalInterface
    public interface BackgroundTask<T> {
        T execute() throws Exception;
    }

    public static <T> void execute(
            BackgroundTask<T> task, 
            Consumer<T> onSuccess, 
            Consumer<Exception> onFailure) {
        
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            
            @Override
            protected T doInBackground() throws Exception {
                return task.execute();
            }
            
            @Override
            protected void done() {
                try {
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (onFailure != null) {
                        if (cause instanceof Exception) {
                            onFailure.accept((Exception) cause);
                        } else {
                            onFailure.accept(new Exception(cause));
                        }
                    } else {
                        System.err.println("Background task failed: " + cause.getMessage());
                        cause.printStackTrace();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    if (onFailure != null) {
                        onFailure.accept(new Exception("Task was interrupted", e));
                    }
                }
            }
        };
        
        worker.execute();
    }
    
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