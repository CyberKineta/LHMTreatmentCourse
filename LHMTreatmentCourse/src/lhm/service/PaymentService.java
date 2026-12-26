/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import java.time.LocalDate;
import java.util.UUID;
import lhm.interfaces.IPayment;
import lhm.model.Payment;
import lhm.model.Refund;

public class PaymentService implements IPayment {
    @Override
    public Payment chargeRestartFee(String requestId, double amount, String method) {
        String payId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        Payment payment = new Payment(payId, amount, method);
        payment.pay();
        return payment;
    }

    @Override
    public Refund issueRefund(double amount) {
        return new Refund(amount, LocalDate.now());
    }
}