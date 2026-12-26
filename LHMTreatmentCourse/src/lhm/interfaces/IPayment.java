/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.interfaces;

/**
 *
 * @author mohdy
 */
import lhm.model.Payment;
import lhm.model.Refund;

public interface IPayment {
    Payment chargeRestartFee(String requestId, double amount, String method);
    Refund issueRefund(double amount);
}