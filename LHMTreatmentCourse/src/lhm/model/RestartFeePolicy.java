/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import lhm.ocl.Ocl;

public class RestartFeePolicy {
    private double baseFee;
    private double monthlyRate;

    public RestartFeePolicy(double baseFee, double monthlyRate) {
        // context RestartFeePolicy inv RatesNotNegative: self.baseFee >= 0 and self.monthlyRate >= 0
        Ocl.inv("RestartFeePolicy", "RatesNotNegative", baseFee >= 0 && monthlyRate >= 0,
                "base fee " + baseFee + ", monthly rate " + monthlyRate);
        this.baseFee = baseFee;
        this.monthlyRate = monthlyRate;
    }

    public double calculate(LongTermCourse course) {
        if (course == null) {
            return 0.0;
        }
        return baseFee + (course.getMonthsInactive() * monthlyRate);
    }

    public double getBaseFee() {
        return baseFee;
    }

    public double getMonthlyRate() {
        return monthlyRate;
    }
}