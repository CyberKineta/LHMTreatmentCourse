/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import lhm.interfaces.IInsurance;
import lhm.model.InsurancePolicy;
import lhm.model.TreatmentCourse;

public class InsuranceService implements IInsurance {
    @Override
    public double surchargeFor(TreatmentCourse course, String itemType) {
        if (course == null || course.getInsurancePolicy() == null) {
            return 0.0;
        }
        InsurancePolicy policy = course.getInsurancePolicy();
        return policy.surchargeFor(itemType);
    }
}