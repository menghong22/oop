package com.posapp.view.components;

<<<<<<< HEAD
import java.awt.*;
import javax.swing.*;
=======
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4

/**
 * On-screen number pad for touch-screen POS operations.
 * 
 * @author POS Team
 */
public class NumberPad extends JPanel {
    
    private JTextField targetField;
    private StringBuilder currentInput = new StringBuilder();
    
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    
    public NumberPad() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);
        
        // Display
        JTextField display = new JTextField("0");
<<<<<<< HEAD
        display.setFont(new Font("Work Sans", Font.BOLD, 24));
=======
        display.setFont(new Font("Segoe UI", Font.BOLD, 24));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        add(display, BorderLayout.NORTH);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(4, 3, 5, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        String[] buttons = {
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            "C", "0", "⌫"
        };
        
        for (String text : buttons) {
            JButton button = new JButton(text);
<<<<<<< HEAD
            button.setFont(new Font("Work Sans", Font.BOLD, 18));
=======
            button.setFont(new Font("Segoe UI", Font.BOLD, 18));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            button.setFocusPainted(false);
            
            if (text.equals("C")) {
                button.setBackground(Color.RED);
                button.setForeground(Color.WHITE);
            } else if (text.equals("⌫")) {
                button.setBackground(Color.ORANGE);
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(CAFE_BROWN);
                button.setForeground(Color.WHITE);
            }
            
            button.addActionListener(e -> handleButtonPress(text, display));
            buttonPanel.add(button);
        }
        
        add(buttonPanel, BorderLayout.CENTER);
    }
    
    private void handleButtonPress(String text, JTextField display) {
        switch (text) {
            case "C":
                currentInput.setLength(0);
                display.setText("0");
                break;
            case "⌫":
                if (currentInput.length() > 0) {
                    currentInput.setLength(currentInput.length() - 1);
                }
                display.setText(currentInput.length() > 0 ? currentInput.toString() : "0");
                break;
            default:
                currentInput.append(text);
                display.setText(currentInput.toString());
                break;
        }
        
        if (targetField != null) {
            targetField.setText(currentInput.toString());
        }
    }
    
    public void setTargetField(JTextField field) {
        this.targetField = field;
    }
    
    public String getValue() {
        return currentInput.length() > 0 ? currentInput.toString() : "0";
    }
    
    public void clear() {
        currentInput.setLength(0);
    }
}