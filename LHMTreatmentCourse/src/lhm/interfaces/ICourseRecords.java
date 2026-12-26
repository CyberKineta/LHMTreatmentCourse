/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.interfaces;

/**
 *
 * @author mohdy
 */
import lhm.model.Practitioner;
import lhm.model.TreatmentCourse;

public interface ICourseRecords {
    TreatmentCourse findById(String courseId);
    void saveCourse(TreatmentCourse course);
    Practitioner findPractitionerById(String practitionerId);
    void savePractitioner(Practitioner practitioner);
    Practitioner findAvailablePractitioner(String specialty);
}
