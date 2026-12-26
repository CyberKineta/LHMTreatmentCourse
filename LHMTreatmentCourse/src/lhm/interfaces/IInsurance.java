/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.interfaces;

/**
 *
 * @author mohdy
 */
import lhm.model.TreatmentCourse;

public interface IInsurance {
    double surchargeFor(TreatmentCourse course, String itemType);
}