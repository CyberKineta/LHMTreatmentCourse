/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import java.time.LocalDateTime;

public class Payment {
    private String paymentId;
    private double amount;
    private String method;
    private LocalDateTime paidOn;
    private boolean paid;

    public Payment(String paymentId, double amount, String method) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.method = method;
        this.paid = false;
    }

    public boolean pay() {
        if (amount > 0 && method != null && !method.trim().isEmpty()
                && !"DECLINED".equalsIgnoreCase(method)) {
            this.paid = true;
            this.paidOn = LocalDateTime.now();
            return true;
        }
        this.paid = false;
        return false;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public LocalDateTime getPaidOn() {
        return paidOn;
    }

    public boolean isPaid() {
        return paid;
    }
}