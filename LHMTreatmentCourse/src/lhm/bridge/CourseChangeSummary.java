/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.bridge;

/**
 *
 * @author mohdy
 */
import java.util.ArrayList;
import java.util.List;
import lhm.model.CourseChange;
import lhm.model.TreatmentCourse;

public class CourseChangeSummary extends CourseDocument {
    public CourseChangeSummary(TreatmentCourse course, DocumentFormat format) {
        super(course, format);
    }

    @Override
    protected String getTitle() {
        return "Course Change History Summary - " + course.getCourseId();
    }

    @Override
    protected List<String> buildSections() {
        List<String> sections = new ArrayList<>();
        sections.add("Course ID: " + course.getCourseId());
        for (CourseChange change : course.getHistory()) {
            sections.add(change.toString());
        }
        return sections;
    }
}