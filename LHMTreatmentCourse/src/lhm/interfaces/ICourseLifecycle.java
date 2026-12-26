/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.interfaces;

/**
 *
 * @author mohdy
 */
import java.time.LocalDate;
import java.util.List;
import lhm.model.Cancellation;
import lhm.model.CourseChange;
import lhm.model.LongTermCourse;
import lhm.model.Payment;
import lhm.model.Person;
import lhm.model.Refund;
import lhm.model.RestartRequest;

public interface ICourseLifecycle {
    LongTermCourse findCourse(String courseId);
    void editCourse(String courseId, CourseChange change);
    void changeDuration(String courseId, LocalDate newEndDate, String reason);
    Cancellation cancelCourse(String courseId, Person requestedBy, String reason);
    Refund refundUnusedPayment(String courseId);
    RestartRequest restartCourse(String courseId, Person requestedBy);
    double calculateRestartFee(String courseId);
    double applyInsuranceSurcharge(String courseId, double fee);
    Payment takePayment(String requestId, double amount, String method);
    void reallocatePractitioner(String courseId, String practitionerId);
    void notifyParties(String courseId, String message);
    List<CourseChange> getCourseHistory(String courseId);
}