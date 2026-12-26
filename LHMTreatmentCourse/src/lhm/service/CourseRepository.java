/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import java.util.LinkedHashMap;
import java.util.Map;
import lhm.interfaces.ICourseRecords;
import lhm.model.Practitioner;
import lhm.model.TreatmentCourse;

public class CourseRepository implements ICourseRecords {
    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();
    private final Map<String, Practitioner> practitioners = new LinkedHashMap<>();

    @Override
    public TreatmentCourse findById(String courseId) {
        return courses.get(courseId);
    }

    @Override
    public void saveCourse(TreatmentCourse course) {
        if (course != null) {
            courses.put(course.getCourseId(), course);
        }
    }

    @Override
    public Practitioner findPractitionerById(String practitionerId) {
        return practitioners.get(practitionerId);
    }

    @Override
    public void savePractitioner(Practitioner practitioner) {
        if (practitioner != null) {
            practitioners.put(practitioner.getPersonId(), practitioner);
        }
    }

    @Override
    public Practitioner findAvailablePractitioner(String specialty) {
        for (Practitioner p : practitioners.values()) {
            if (p.isAvailable() && (specialty == null || p.getSpecialty().equalsIgnoreCase(specialty))) {
                return p;
            }
        }
        return null;
    }
}