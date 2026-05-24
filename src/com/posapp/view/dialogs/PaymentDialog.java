package com.posapp.view.dialogs;

import com.posapp.util.CurrencyUtil;
<<<<<<< HEAD
=======

import javax.swing.*;
import javax.swing.border.EmptyBorder;
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
<<<<<<< HEAD
import javax.swing.*;
import javax.swing.border.EmptyBorder;
=======
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4

/**
 * Payment Dialog - Handles cash and card payment input.
 * 
 * WHY THIS EXISTS:
 * When a customer is ready to pay, the barista needs to:
 * - For CASH: Enter how much the customer gave, see the change
 * - For CARD: Enter the last 4 digits of the card for reference
 * 
 * This dialog collects that information before completing the sale.
 * 
 * @author POS Team
 */
public class PaymentDialog extends JDialog {
    
    // Payment details
    private boolean paymentConfirmed = false;
    private BigDecimal amountPaid = BigDecimal.ZERO;
    private String cardLast4Digits = "";
    
    // UI Components
    private JTextField amountField;
    private JTextField cardField;
    private JLabel totalLabel;
    private JLabel changeLabel;
    private JButton confirmButton;
    private JButton cancelButton;
    
    private final BigDecimal total;
    private final boolean isCash;
    
    // Café colors
    private static final Color CAFE_BROWN = new Color(101, 67, 33);
    private static final Color CAFE_GREEN = new Color(76, 175, 80);
    
    /**
     * Constructor.
     * 
     * @param parent The parent frame
     * @param title Dialog title
     * @param total The total amount to pay
     * @param isCash true for cash payment, false for card
     */
    public PaymentDialog(JFrame parent, String title, BigDecimal total, boolean isCash) {
        super(parent, title, true);
        this.total = total;
        this.isCash = isCash;
        
        initComponents();
        
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }
    
    /**
     * Builds the payment dialog UI.
     */
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(Color.WHITE);
        
        // ===== HEADER =====
        JLabel headerLabel = new JLabel(isCash ? "💵 Cash Payment" : "💳 Card Payment", 
                                         JLabel.CENTER);
<<<<<<< HEAD
        headerLabel.setFont(new Font("Work Sans", Font.BOLD, 20));
=======
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        headerLabel.setForeground(CAFE_BROWN);
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // ===== TOTAL DISPLAY =====
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        totalPanel.setBackground(Color.WHITE);
        
        JLabel totalTitleLabel = new JLabel("Total Due: ");
<<<<<<< HEAD
        totalTitleLabel.setFont(new Font("Work Sans", Font.BOLD, 18));
        
        totalLabel = new JLabel(CurrencyUtil.format(total));
        totalLabel.setFont(new Font("Work Sans", Font.BOLD, 24));
=======
        totalTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        totalLabel = new JLabel(CurrencyUtil.format(total));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        totalLabel.setForeground(CAFE_BROWN);
        
        totalPanel.add(totalTitleLabel);
        totalPanel.add(totalLabel);
        
        // ===== INPUT PANEL =====
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);
        
        if (isCash) {
            // === CASH PAYMENT ===
            JLabel amountLabel = new JLabel("Amount Received: $");
<<<<<<< HEAD
            amountLabel.setFont(new Font("Work Sans", Font.PLAIN, 16));
            
            amountField = new JTextField(10);
            amountField.setFont(new Font("Work Sans", Font.PLAIN, 18));
=======
            amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            
            amountField = new JTextField(10);
            amountField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            amountField.setHorizontalAlignment(JTextField.RIGHT);
            
            // Auto-calculate change as user types
            amountField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    calculateChange();
                }
            });
            
            JLabel changeTitleLabel = new JLabel("Change: ");
<<<<<<< HEAD
            changeTitleLabel.setFont(new Font("Work Sans", Font.BOLD, 16));
            
            changeLabel = new JLabel("$0.00");
            changeLabel.setFont(new Font("Work Sans", Font.BOLD, 20));
=======
            changeTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            
            changeLabel = new JLabel("$0.00");
            changeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            changeLabel.setForeground(CAFE_GREEN);
            
            gbc.gridx = 0; gbc.gridy = 0;
            inputPanel.add(amountLabel, gbc);
            gbc.gridx = 1;
            inputPanel.add(amountField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            inputPanel.add(changeTitleLabel, gbc);
            gbc.gridx = 1;
            inputPanel.add(changeLabel, gbc);
            
            // Pre-fill with total amount for convenience
            amountField.setText(total.toString());
            calculateChange();
            
        } else {
            // === CARD PAYMENT ===
            JLabel cardLabel = new JLabel("Card Last 4 Digits:");
<<<<<<< HEAD
            cardLabel.setFont(new Font("Work Sans", Font.PLAIN, 16));
            
            cardField = new JTextField(10);
            cardField.setFont(new Font("Work Sans", Font.PLAIN, 18));
=======
            cardLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            
            cardField = new JTextField(10);
            cardField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
            cardField.setHorizontalAlignment(JTextField.CENTER);
            
            // Limit to 4 digits
            cardField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    char c = e.getKeyChar();
                    if (!Character.isDigit(c) || cardField.getText().length() >= 4) {
                        e.consume();
                    }
                }
            });
            
            gbc.gridx = 0; gbc.gridy = 0;
            inputPanel.add(cardLabel, gbc);
            gbc.gridx = 1;
            inputPanel.add(cardField, gbc);
        }
        
        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        confirmButton = new JButton(isCash ? "✅ Complete Sale" : "✅ Process Payment");
<<<<<<< HEAD
        confirmButton.setFont(new Font("Work Sans", Font.BOLD, 14));
=======
        confirmButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        confirmButton.setBackground(CAFE_GREEN);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        confirmButton.addActionListener(e -> confirmPayment());
        
        cancelButton = new JButton("❌ Cancel");
<<<<<<< HEAD
        cancelButton.setFont(new Font("Work Sans", Font.PLAIN, 14));
=======
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
>>>>>>> d80bd0f2e2be2e076fa5840c4fb15baf635bb8b4
        cancelButton.setBackground(Color.LIGHT_GRAY);
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        // ===== ASSEMBLE =====
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(totalPanel, BorderLayout.NORTH);
        centerPanel.add(inputPanel, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Calculates change for cash payments.
     */
    private void calculateChange() {
        try {
            BigDecimal received = new BigDecimal(amountField.getText());
            BigDecimal change = received.subtract(total);
            
            if (change.compareTo(BigDecimal.ZERO) >= 0) {
                changeLabel.setText(CurrencyUtil.format(change));
                changeLabel.setForeground(CAFE_GREEN);
                confirmButton.setEnabled(true);
            } else {
                changeLabel.setText("Insufficient!");
                changeLabel.setForeground(Color.RED);
                confirmButton.setEnabled(false);
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid amount");
            changeLabel.setForeground(Color.RED);
            confirmButton.setEnabled(false);
        }
    }
    
    /**
     * Validates and confirms the payment.
     */
    private void confirmPayment() {
        if (isCash) {
            try {
                amountPaid = new BigDecimal(amountField.getText());
                
                if (amountPaid.compareTo(total) < 0) {
                    JOptionPane.showMessageDialog(this,
                        "Amount received is less than the total!",
                        "Insufficient Payment",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                paymentConfirmed = true;
                dispose();
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid amount!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            }
        } else {
            // Card payment
            String digits = cardField.getText().trim();
            
            if (digits.length() != 4) {
                JOptionPane.showMessageDialog(this,
                    "Please enter the last 4 digits of the card!",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            cardLast4Digits = digits;
            amountPaid = total; // Card pays exact amount
            paymentConfirmed = true;
            dispose();
        }
    }
    
    // ===== GETTERS =====
    
    public boolean isPaymentConfirmed() {
        return paymentConfirmed;
    }
    
    public BigDecimal getAmountPaid() {
        return amountPaid;
    }
    
    public String getCardLast4Digits() {
        return cardLast4Digits;
    }
}