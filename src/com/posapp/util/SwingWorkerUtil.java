package com.posapp.util;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;



public class SwingWorkerUtil {

    public static <T> void execute(Supplier<T> backgroundTask, Consumer<T> uiUpdate){
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return backgroundTask.get();
            }

            @Override 
            protected void done() {
                try {
                    T result = get();
                    uiUpdate.accept(result);
                } catch (Exception e) {
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "An error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    });
                }
            }
        }.execute();
    }

    public static void executeVoid(Runnable backgroundTask, Runnable onSuccess){
         new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                backgroundTask.run();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null) {
                        SwingUtilities.invokeLater(onSuccess);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(
                            null,
                            "Error: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    });
                }
            }
        }.execute();
    }
}

