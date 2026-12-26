/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.system;

/**
 *
 * @author mohdy
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lhm.interfaces.ICourseLifecycle;
import lhm.interfaces.ICourseRecords;
import lhm.interfaces.IDocumentService;
import lhm.interfaces.IFeePolicy;
import lhm.interfaces.IInsurance;
import lhm.interfaces.INotification;
import lhm.interfaces.IPayment;
import lhm.model.Cancellation;
import lhm.model.CourseChange;
import lhm.model.CourseStatus;
import lhm.model.LongTermCourse;
import lhm.model.Notification;
import lhm.model.Payment;
import lhm.model.Person;
import lhm.model.Practitioner;
import lhm.model.Refund;
import lhm.model.RestartRequest;
import lhm.model.TreatmentCourse;
import lhm.ocl.Ocl;

public class LHMCourseSystem implements ICourseLifecycle {
    private static final int MAX_PAYMENT_ATTEMPTS = 2;

    private final ICourseRecords courseRecords;
    private final IFeePolicy feePolicy;
    private final IInsurance insuranceService;
    private final IPayment paymentService;
    private final INotification notificationService;
    private final IDocumentService documentService;

    private final Map<String, RestartRequest> restartRequests = new HashMap<>();
    private final Map<String, Integer> failedAttempts = new HashMap<>();

    public LHMCourseSystem(ICourseRecords courseRecords,
                           IFeePolicy feePolicy,
                           IInsurance insuranceService,
                           IPayment paymentService,
                           INotification notificationService,
                           IDocumentService documentService) {
        this.courseRecords = courseRecords;
        this.feePolicy = feePolicy;
        this.insuranceService = insuranceService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
        this.documentService = documentService;
    }

    @Override
    public LongTermCourse findCourse(String courseId) {
        TreatmentCourse course = courseRecords.findById(courseId);
        if (course instanceof LongTermCourse) {
            return (LongTermCourse) course;
        }
        return null;
    }

    private LongTermCourse requireCourse(String courseId) {
        LongTermCourse course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Long-term course not found: " + courseId);
        }
        return course;
    }

    @Override
    public void editCourse(String courseId, CourseChange change) {
        LongTermCourse course = requireCourse(courseId);
        course.edit(change);
        notifyParties(courseId, "Course " + courseId + " has been EDITED. New estimated cost: GBP "
                + String.format("%.2f", course.getEstimatedCost()));
        documentService.produce("CHANGE", course, "EDMS");
    }

    @Override
    public void changeDuration(String courseId, LocalDate newEndDate, String reason) {
        LongTermCourse course = requireCourse(courseId);
        course.changeDuration(newEndDate, reason);
        notifyParties(courseId, "Course " + courseId + " now ends on " + newEndDate);
        documentService.produce("CHANGE", course, "EDMS");
    }

    @Override
    public Cancellation cancelCourse(String courseId, Person requestedBy, String reason) {
        LongTermCourse course = requireCourse(courseId);
        Cancellation cancellation = course.cancel(requestedBy, reason);
        notifyParties(courseId, "Course " + courseId + " has been CANCELLED. Reason: " + reason);
        documentService.produce("CANCEL", course, "EDMS");
        return cancellation;
    }

    @Override
    public Refund refundUnusedPayment(String courseId) {
        LongTermCourse course = requireCourse(courseId);
        Cancellation cancellation = course.getCancellation();
        // context LHMCourseSystem::refundUnusedPayment
        //   pre IsCancelled:  course.cancellation->notEmpty()
        //   pre NotRefunded:  course.cancellation.refund->isEmpty()
        //   pre RefundIsDue:  course.cancellation.refundDue() > 0
        Ocl.pre("LHMCourseSystem::refundUnusedPayment", "IsCancelled", cancellation != null,
                "status is " + course.getStatus());
        Ocl.pre("LHMCourseSystem::refundUnusedPayment", "NotRefunded", cancellation.getRefund() == null,
                "the refund was already paid");
        Ocl.pre("LHMCourseSystem::refundUnusedPayment", "RefundIsDue", cancellation.refundDue() > 0,
                "there are no unused prepaid items");

        Refund refund = paymentService.issueRefund(cancellation.refundDue());
        cancellation.setRefund(refund);
        course.markUnusedItemsRefunded();
        return refund;
    }

    @Override
    public RestartRequest restartCourse(String courseId, Person requestedBy) {
        TreatmentCourse rawCourse = courseRecords.findById(courseId);
        if (!(rawCourse instanceof LongTermCourse)) {
            throw new IllegalArgumentException("Only long-term courses can be restarted: " + courseId);
        }

        LongTermCourse course = (LongTermCourse) rawCourse;
        // Steps 2 and 3: restart() checks its OCL preconditions and creates the request
        RestartRequest request = course.restart(requestedBy);
        double baseFee = calculateRestartFee(courseId);
        double totalFee = applyInsuranceSurcharge(courseId, baseFee);
        request.setFee(totalFee);

        // If requested by a practitioner on client's behalf, approve automatically if available
        if (requestedBy instanceof Practitioner) {
            ((Practitioner) requestedBy).approveRestart(request);
        }

        restartRequests.put(request.getRequestId(), request);
        return request;
    }

    @Override
    public double calculateRestartFee(String courseId) {
        LongTermCourse course = requireCourse(courseId);
        return feePolicy.calculateRestartFee(course);
    }

    @Override
    public double applyInsuranceSurcharge(String courseId, double fee) {
        LongTermCourse course = requireCourse(courseId);
        double total = fee + insuranceService.surchargeFor(course, "LONG_TERM");
        Ocl.post("LHMCourseSystem::applyInsuranceSurcharge", "NeverReducesFee", total >= fee, "total is " + total);
        return total;
    }

    @Override
    public Payment takePayment(String requestId, double amount, String method) {
        RestartRequest request = restartRequests.get(requestId);
        if (request == null) {
            throw new IllegalArgumentException("RestartRequest not found: " + requestId);
        }
        // context LHMCourseSystem::takePayment(requestId : String, amount : Real, method : String) : Payment
        //   pre  RequestOpen: request.isOpen()
        //   pre  ExactFee:    amount = request.fee
        //   post PaidMeansRestarted: result.paid implies course.status = CourseStatus::RESTARTED
        //   post FailedMeansUnchanged: not result.paid implies course.status = course.status@pre
        Ocl.pre("LHMCourseSystem::takePayment", "RequestOpen", request.isOpen(),
                "request " + requestId + " is already paid or closed");
        Ocl.pre("LHMCourseSystem::takePayment", "ExactFee", Math.abs(amount - request.getFee()) < 0.005,
                "the fee is GBP " + String.format("%.2f", request.getFee()));
        LongTermCourse course = request.getCourse();
        CourseStatus statusBefore = course.getStatus();

        Payment payment = paymentService.chargeRestartFee(requestId, amount, method);
        request.setPayment(payment);

        if (!payment.isPaid()) {
            int attempts = failedAttempts.getOrDefault(requestId, 0) + 1;
            failedAttempts.put(requestId, attempts);
            if (attempts >= MAX_PAYMENT_ATTEMPTS) {
                request.setClosed(true); // Alternative Flow 5a: close after second failure
            }
            Ocl.post("LHMCourseSystem::takePayment", "FailedMeansUnchanged",
                    course.getStatus() == statusBefore, "status is " + course.getStatus());
            return payment;
        }

        course.completeRestart(request);

        // Step 7: Re-allocate practitioner if any allocated practitioner is unavailable
        ensurePractitionerAvailable(course);

        // Step 8: Notify client and all allocated practitioners
        notifyParties(course.getCourseId(),
                "Course " + course.getCourseId() + " has been RESTARTED. Fee paid: GBP "
                + String.format("%.2f", payment.getAmount()));

        // Produce confirmation document (Bridge pattern via IDocumentService)
        documentService.produce("RESTART", course, "EDMS");
        Ocl.post("LHMCourseSystem::takePayment", "PaidMeansRestarted",
                course.getStatus() == CourseStatus.RESTARTED, "status is " + course.getStatus());
        return payment;
    }

    public void rejectRestart(String requestId) {
        RestartRequest request = restartRequests.get(requestId);
        if (request == null) {
            throw new IllegalArgumentException("RestartRequest not found: " + requestId);
        }
        Ocl.pre("LHMCourseSystem::rejectRestart", "RequestOpen", request.isOpen(),
                "request " + requestId + " is already paid or closed");
        request.setClosed(true); // Alternative Flow 4a: client rejects fee
    }

    private void ensurePractitionerAvailable(LongTermCourse course) {
        List<Practitioner> current = new ArrayList<>(course.getPractitioners());
        for (Practitioner p : current) {
            if (!p.isAvailable()) {
                Practitioner replacement = courseRecords.findAvailablePractitioner(p.getSpecialty());
                if (replacement != null) {
                    course.replacePractitioner(p, replacement);
                }
            }
        }
    }

    @Override
    public void reallocatePractitioner(String courseId, String practitionerId) {
        LongTermCourse course = findCourse(courseId);
        Practitioner newPractitioner = courseRecords.findPractitionerById(practitionerId);
        if (course == null || newPractitioner == null) {
            throw new IllegalArgumentException("Invalid course or practitioner ID");
        }
        Ocl.pre("LHMCourseSystem::reallocatePractitioner", "IsAvailable", newPractitioner.isAvailable(),
                newPractitioner.getName() + " is not available");
        Ocl.pre("LHMCourseSystem::reallocatePractitioner", "NotAllocated",
                !course.getPractitioners().contains(newPractitioner),
                newPractitioner.getName() + " is already on the course");

        // Replace the unavailable practitioner, or the first one if all are available
        Practitioner oldPractitioner = course.getPractitioners().get(0);
        for (Practitioner p : course.getPractitioners()) {
            if (!p.isAvailable()) {
                oldPractitioner = p;
                break;
            }
        }
        course.replacePractitioner(oldPractitioner, newPractitioner);
        notifyParties(courseId, newPractitioner.getName() + " now treats course " + courseId
                + " in place of " + oldPractitioner.getName());
    }

    @Override
    public void notifyParties(String courseId, String message) {
        TreatmentCourse course = courseRecords.findById(courseId);
        if (course == null) {
            return;
        }
        List<Person> recipients = new ArrayList<>();
        if (course.getClient() != null) {
            recipients.add(course.getClient());
        }
        recipients.addAll(course.getPractitioners());
        Notification notification = notificationService.notifyRecipients(recipients, message);
        course.addNotification(notification);
    }

    @Override
    public List<CourseChange> getCourseHistory(String courseId) {
        TreatmentCourse course = courseRecords.findById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course not found: " + courseId);
        }
        return course.getHistory();
    }

    public RestartRequest findRestartRequest(String requestId) {
        return restartRequests.get(requestId);
    }
}