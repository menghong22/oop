package com.posapp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    
    private Integer id;
    private String invoiceNumber;
    private Integer userId;
    private String cashierName;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal total;
    private String paymentMethod;
    private String paymentReference;
    private BigDecimal amountPaid;
    private BigDecimal change;
    private Timestamp saleTime;
    private String status;
    private List<SaleItem> items;
    
    public Sale() {
        this.items = new ArrayList<>();
        this.status = "completed";
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.amountPaid = BigDecimal.ZERO;
        this.change = BigDecimal.ZERO;
    }
    
    public Sale(Integer userId, String cashierName, List<SaleItem> items) {
        this();
        this.userId = userId;
        this.cashierName = cashierName;
        this.items = items != null ? items : new ArrayList<>();
        calculateTotals();
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getCashierName() {
        return cashierName;
    }
    
    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getTax() {
        return tax;
    }
    
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }
    
    public BigDecimal getDiscount() {
        return discount;
    }
    
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentReference() {
        return paymentReference;
    }
    
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    public BigDecimal getAmountPaid() {
        return amountPaid;
    }
    
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
        if (this.total != null) {
            this.change = amountPaid.subtract(this.total)
                    .max(BigDecimal.ZERO)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }
    }
    
    public BigDecimal getChange() {
        return change;
    }
    
    public void setChange(BigDecimal change) {
        this.change = change;
    }
    
    public Timestamp getSaleTime() {
        return saleTime;
    }
    
    public void setSaleTime(Timestamp saleTime) {
        this.saleTime = saleTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<SaleItem> getItems() {
        return items;
    }
    
    public void setItems(List<SaleItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        calculateTotals();
    }
    
    public void addItem(SaleItem item) {
        this.items.add(item);
        calculateTotals();
    }
    
    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            this.items.remove(index);
            calculateTotals();
        }
    }
    
    public void clearItems() {
        this.items.clear();
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }
    
    public void calculateTotals() {
        this.subtotal = BigDecimal.ZERO;
        for (SaleItem item : items) {
            this.subtotal = this.subtotal.add(item.getTotalPrice());
        }
        
        this.tax = this.subtotal.multiply(new BigDecimal("0.10"))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        
        this.total = this.subtotal.add(this.tax).subtract(this.discount)
                .max(BigDecimal.ZERO)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
    
    public int getItemCount() {
        int count = 0;
        for (SaleItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
    
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    public boolean isPaid() {
        return paymentMethod != null && !paymentMethod.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return "Sale{" +
                "invoiceNumber='" + invoiceNumber + '\'' +
                ", cashierName='" + cashierName + '\'' +
                ", items=" + items.size() +
                ", total=" + total +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}