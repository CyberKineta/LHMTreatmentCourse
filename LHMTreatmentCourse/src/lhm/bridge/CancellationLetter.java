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

public class CancellationLetter extends CourseDocument {
    public CancellationLetter(TreatmentCourse course, DocumentFormat format) {
        super(course, format);
    }

    @Override
    protected String getTitle() {
        return "Treatment Course Cancellation Letter - " + course.getCourseId();
    }

    @Override
    protected List<String> buildSections() {
        List<String> sections = new ArrayList<>();
        sections.add("Course ID: " + course.getCourseId());
        sections.add("Client: " + course.getClient().getName());
        if (course.getCancellation() != null) {
            sections.add("Reason: " + course.getCancellation().getReason());
            sections.add("Refund Due: GBP " + String.format("%.2f", course.getCancellation().refundDue()));
        }
        sections.add("Generated On: " + getCreatedOnText());
        return sections;
    }
}