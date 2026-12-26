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
import lhm.model.TreatmentCourse;

public class RestartConfirmation extends CourseDocument {
    public RestartConfirmation(TreatmentCourse course, DocumentFormat format) {
        super(course, format);
    }

    @Override
    protected String getTitle() {
        return "Treatment Course Restart Confirmation - " + course.getCourseId();
    }

    @Override
    protected List<String> buildSections() {
        List<String> sections = new ArrayList<>();
        sections.add("Course ID: " + course.getCourseId());
        sections.add("Client: " + course.getClient().getName());
        sections.add("Status: " + course.getStatus());
        sections.add("Estimated Cost: GBP " + String.format("%.2f", course.getEstimatedCost()));
        sections.add("Generated On: " + getCreatedOnText());
        return sections;
    }
}
