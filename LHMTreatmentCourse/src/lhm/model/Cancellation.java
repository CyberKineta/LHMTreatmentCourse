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

public class Cancellation {
    private LocalDateTime cancelledOn;
    private String reason;
    private double refundAmount;
    private Refund refund;

    public Cancellation(String reason, double refundAmount) {
        this.cancelledOn = LocalDateTime.now();
        this.reason = reason;
        this.refundAmount = refundAmount;
    }

    public LocalDateTime getCancelledOn() {
        return cancelledOn;
    }

    public String getReason() {
        return reason;
    }

    public double refundDue() {
        return refundAmount;
    }

    public Refund getRefund() {
        return refund;
    }

    public void setRefund(Refund refund) {
        this.refund = refund;
    }
}