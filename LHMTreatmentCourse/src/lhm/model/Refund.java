/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import java.time.LocalDate;

public class Refund {
    private double amount;
    private LocalDate refundedOn;

    public Refund(double amount, LocalDate refundedOn) {
        this.amount = amount;
        this.refundedOn = refundedOn;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getRefundedOn() {
        return refundedOn;
    }
}