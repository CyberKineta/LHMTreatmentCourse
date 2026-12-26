/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.bridge;

/**
 *
 * @author mohdy
 */
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lhm.model.TreatmentCourse;

public abstract class CourseDocument {
    protected DocumentFormat format;
    protected TreatmentCourse course;
    protected LocalDateTime createdOn;

    public CourseDocument(TreatmentCourse course, DocumentFormat format) {
        this.course = course;
        this.format = format;
        this.createdOn = LocalDateTime.now();
    }

    public byte[] produce() {
        return format.render(getTitle(), buildSections());
    }

    public String getFormatType() {
        return format.fileType();
    }

    protected String getCreatedOnText() {
        return createdOn.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    protected abstract String getTitle();
    protected abstract List<String> buildSections();
}