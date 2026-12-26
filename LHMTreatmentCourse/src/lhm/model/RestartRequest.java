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
import lhm.ocl.Ocl;

public class RestartRequest {
    private String requestId;
    private LocalDateTime requestedOn;
    private double fee;
    private boolean approved;
    private boolean closed;

    private LongTermCourse course;
    private Person requestedBy;
    private Practitioner approvedBy;
    private Payment payment;

    public RestartRequest(String requestId, LongTermCourse course, Person requestedBy) {
        this.requestId = requestId;
        this.requestedOn = LocalDateTime.now();
        this.course = course;
        this.requestedBy = requestedBy;
        this.fee = 0.0;
        this.approved = false;
        this.closed = false;
    }

    public void approve(Practitioner by) {
        this.approved = true;
        this.approvedBy = by;
    }

    public String getRequestId() {
        return requestId;
    }

    public LocalDateTime getRequestedOn() {
        return requestedOn;
    }

    public double getFee() {
        return fee;
    }

    // context RestartRequest inv FeeNotNegative: self.fee >= 0
    public void setFee(double fee) {
        Ocl.inv("RestartRequest", "FeeNotNegative", fee >= 0, "fee is " + fee);
        this.fee = fee;
    }

    public boolean isApproved() {
        return approved;
    }

    /** Open means it can still be paid: not closed and no successful payment yet. */
    public boolean isOpen() {
        return !closed && !isPaid();
    }

    public boolean isPaid() {
        return payment != null && payment.isPaid();
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public LongTermCourse getCourse() {
        return course;
    }

    public Person getRequestedBy() {
        return requestedBy;
    }

    public Practitioner getApprovedBy() {
        return approvedBy;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}