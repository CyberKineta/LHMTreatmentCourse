/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import lhm.interfaces.IFeePolicy;
import lhm.model.LongTermCourse;
import lhm.model.RestartFeePolicy;

public class FeeService implements IFeePolicy {
    private final RestartFeePolicy policy;

    public FeeService(RestartFeePolicy policy) {
        this.policy = policy;
    }

    @Override
    public double calculateRestartFee(LongTermCourse course) {
        return policy.calculate(course);
    }
}