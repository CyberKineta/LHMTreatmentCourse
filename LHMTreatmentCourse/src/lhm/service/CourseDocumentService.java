/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lhm.bridge.CancellationLetter;
import lhm.bridge.CourseChangeSummary;
import lhm.bridge.CourseDocument;
import lhm.bridge.DocumentFormat;
import lhm.bridge.EdmsArchiveFormat;
import lhm.bridge.PdfFormat;
import lhm.bridge.RestartConfirmation;
import lhm.bridge.WebPortalFormat;
import lhm.interfaces.IDocumentService;
import lhm.model.TreatmentCourse;

public class CourseDocumentService implements IDocumentService {
    // Stands in for the enterprise document management system (EDMS)
    private final List<byte[]> archive = new ArrayList<>();

    @Override
    public byte[] produce(String docType, TreatmentCourse course, String formatType) {
        DocumentFormat format = resolveFormat(formatType);
        CourseDocument document;

        switch (docType.toUpperCase()) {
            case "RESTART":
                document = new RestartConfirmation(course, format);
                break;
            case "CANCEL":
                document = new CancellationLetter(course, format);
                break;
            default:
                document = new CourseChangeSummary(course, format);
                break;
        }
        byte[] content = document.produce();
        if ("EDMS".equals(format.fileType())) {
            archive.add(content);
        }
        return content;
    }

    public List<byte[]> getArchive() {
        return Collections.unmodifiableList(archive);
    }

    private DocumentFormat resolveFormat(String formatType) {
        if ("PDF".equalsIgnoreCase(formatType)) {
            return new PdfFormat();
        } else if ("WEB".equalsIgnoreCase(formatType) || "HTML".equalsIgnoreCase(formatType)) {
            return new WebPortalFormat();
        } else {
            return new EdmsArchiveFormat();
        }
    }
}