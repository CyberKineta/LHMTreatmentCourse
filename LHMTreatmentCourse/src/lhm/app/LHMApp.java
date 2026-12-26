/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package lhm.app;
                
/**
 *
 * @author mohdy
 */

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import lhm.interfaces.ICourseRecords;
import lhm.model.Client;
import lhm.model.Consultant;
import lhm.model.CourseChange;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.LongTermCourse;
import lhm.model.Payment;
import lhm.model.Person;
import lhm.model.Practitioner;
import lhm.model.Refund;
import lhm.model.RestartFeePolicy;
import lhm.model.RestartRequest;
import lhm.model.ShortTermCourse;
import lhm.model.Surgeon;
import lhm.model.TreatmentCourse;
import lhm.model.TreatmentItem;
import lhm.service.CourseDocumentService;
import lhm.service.CourseRepository;
import lhm.service.FeeService;
import lhm.service.InsuranceService;
import lhm.service.NotificationService;
import lhm.service.PaymentService;
import lhm.system.LHMCourseSystem;

/** Runs the Restart Treatment Course use case and its alternative flows on seed data. */
public class LHMApp {
    private final CourseDocumentService documents = new CourseDocumentService();
    private LHMCourseSystem system;

    private Client alice;
    private Client ben;
    private Practitioner consultant;
    private Practitioner surgeon;
    private LongTermCourse insuredCourse;
    private LongTermCourse selfPaidCourse;
    private ShortTermCourse shortCourse;

    public static void main(String[] args) {
        LHMApp app = new LHMApp();
        app.setUp();
        app.showPolymorphism();
        app.mainSuccessScenario();
        app.refusedRestarts();
        app.failedPaymentThenPractitionerRestart();
        app.editAndRefund();
        app.showBridgePattern();
    }

    private void setUp() {
        ICourseRecords repository = new CourseRepository();
        system = new LHMCourseSystem(repository,
                new FeeService(new RestartFeePolicy(50.0, 20.0)), // GBP 50 base + GBP 20 a month
                new InsuranceService(), new PaymentService(), new NotificationService(), documents);

        alice = new Client("P001", "Alice Brown", "alice@example.com", "07700900111",
                "CL-101", "14 Baker Street, London");
        ben = new Client("P004", "Ben Carter", "ben@example.com", "07700900222",
                "CL-102", "3 Mill Lane, Leeds");
        consultant = new Consultant("P002", "Dr. Omar Patel", "o.patel@lhm.co.uk", "02079460001",
                "STF-201", "Orthopaedics");
        surgeon = new Surgeon("P003", "Dr. Hannah Lee", "h.lee@lhm.co.uk", "02079460002",
                "STF-202", "Orthopaedics");
        repository.savePractitioner(consultant);
        repository.savePractitioner(surgeon);

        InsurancePolicy policy = new InsurancePolicy("POL-8891", LocalDate.now().plusYears(1),
                new Insurer("VitalCare UK"));
        policy.setSurchargeRate("LONG_TERM", 25.0);
        alice.addPolicy(policy);

        insuredCourse = new LongTermCourse("CRS-LT-01",
                LocalDate.now().minusMonths(4), LocalDate.now().plusMonths(6),
                alice, Arrays.asList(consultant), physiotherapyItems(), 2);
        insuredCourse.setInsurancePolicy(policy);
        insuredCourse.activate();

        selfPaidCourse = new LongTermCourse("CRS-LT-02",
                LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(4),
                ben, Arrays.asList(surgeon), physiotherapyItems(), 1);
        selfPaidCourse.activate();

        shortCourse = new ShortTermCourse("CRS-ST-01",
                LocalDate.now(), LocalDate.now().plusWeeks(2), alice, Arrays.asList(surgeon),
                Arrays.asList(new TreatmentItem("IT-3", "Vaccination", 60.0)), 1);
        shortCourse.activate();

        repository.saveCourse(insuredCourse);
        repository.saveCourse(selfPaidCourse);
        repository.saveCourse(shortCourse);
    }

    // Each course owns its items, so every course gets new objects (composition)
    private List<TreatmentItem> physiotherapyItems() {
        return Arrays.asList(
                new TreatmentItem("IT-1", "Consultation", 120.0, true, true),
                new TreatmentItem("IT-2", "Physiotherapy Block", 350.0, true, false));
    }

    private void showPolymorphism() {
        title("POLYMORPHISM");
        for (Person p : Arrays.asList(alice, consultant, surgeon)) {
            System.out.println(p.getName() + " -> " + p.getRoleDescription());
        }
        for (TreatmentCourse c : Arrays.asList(insuredCourse, shortCourse)) {
            System.out.println("Course " + c.getCourseId() + " estimated cost: " + money(c.getEstimatedCost()));
        }
    }

    private void mainSuccessScenario() {
        title("SCENARIO 1: RESTART TREATMENT COURSE (MAIN FLOW, INSURED CLIENT)");
        system.cancelCourse("CRS-LT-01", alice, "Client travelling abroad");
        insuredCourse.setInactiveSince(LocalDate.now().minusMonths(3)); // simulate 3 months away
        consultant.setAvailable(false);                                 // so step 7 has work to do

        RestartRequest request = system.restartCourse("CRS-LT-01", alice);
        System.out.println("Steps 1-3: request " + request.getRequestId() + " created");
        System.out.println("Step 4:    fee " + money(request.getFee())
                + " = 50 base + 3 months x 20 + 25 insurance surcharge");

        Payment payment = system.takePayment(request.getRequestId(), request.getFee(), "CARD");
        System.out.println("Step 5:    paid = " + payment.isPaid());
        System.out.println("Step 6:    status = " + insuredCourse.getStatus()
                + ", restart count = " + insuredCourse.getRestartCount());
        System.out.println("Step 7:    practitioner is now " + insuredCourse.getPractitioners().get(0).getName());
        System.out.println("Course history:");
        for (CourseChange change : system.getCourseHistory("CRS-LT-01")) {
            System.out.println(" - " + change);
        }
        attempt("Paying the same request twice",
                () -> system.takePayment(request.getRequestId(), request.getFee(), "CARD"));
    }

    private void refusedRestarts() {
        title("SCENARIO 2: REFUSED RESTARTS (OCL PRECONDITIONS)");
        attempt("2a Restart a course that is already running", () -> system.restartCourse("CRS-LT-01", alice));
        attempt("Restart a short-term course", () -> system.restartCourse("CRS-ST-01", alice));
        selfPaidCourse.suspend(LocalDate.now().minusMonths(1));
        attempt("Another client restarts Ben's course", () -> system.restartCourse("CRS-LT-02", alice));

        RestartRequest rejected = system.restartCourse("CRS-LT-02", ben);
        system.rejectRestart(rejected.getRequestId());
        System.out.println("4a Ben rejects the fee of " + money(rejected.getFee()) + ": request closed = "
                + rejected.isClosed() + ", status = " + selfPaidCourse.getStatus());
    }

    private void failedPaymentThenPractitionerRestart() {
        title("SCENARIO 3: FAILED PAYMENT (5a), THEN A PRACTITIONER RESTARTS FOR THE CLIENT (1a)");
        RestartRequest failed = system.restartCourse("CRS-LT-02", ben);
        for (int i = 1; i <= 2; i++) {
            Payment payment = system.takePayment(failed.getRequestId(), failed.getFee(), "DECLINED");
            System.out.println("Payment attempt " + i + ": paid = " + payment.isPaid()
                    + ", request closed = " + failed.isClosed());
        }
        System.out.println("Course status is still " + selfPaidCourse.getStatus());

        RestartRequest request = system.restartCourse("CRS-LT-02", surgeon);
        system.takePayment(request.getRequestId(), request.getFee(), "CARD");
        System.out.println("Restarted by " + surgeon.getName() + ", approved = " + request.isApproved()
                + ", status = " + selfPaidCourse.getStatus());
    }

    private void editAndRefund() {
        title("SCENARIO 4: EDIT, CHANGE DURATION, CANCEL AND REFUND");
        system.editCourse("CRS-LT-02", new CourseChange("CHG-X-RAY",
                new TreatmentItem("IT-4", "X-Ray", 80.0), "Check progress", surgeon));
        system.changeDuration("CRS-LT-02", LocalDate.now().plusMonths(6), "Recovery is slower than planned");
        system.cancelCourse("CRS-LT-02", ben, "Moving to another city");
        Refund refund = system.refundUnusedPayment("CRS-LT-02");
        System.out.println("Refund for prepaid items not delivered: " + money(refund.getAmount()));
        attempt("Asking for the refund again", () -> system.refundUnusedPayment("CRS-LT-02"));
    }

    private void showBridgePattern() {
        title("SCENARIO 5: BRIDGE PATTERN (EVERY DOCUMENT IN EVERY FORMAT)");
        System.out.println("Documents already archived in the EDMS by scenarios 1-4: "
                + documents.getArchive().size());
        for (String format : Arrays.asList("PDF", "WEB", "EDMS")) {
            show("CANCEL", selfPaidCourse, format);
            show("RESTART", insuredCourse, format);
            show("CHANGE", insuredCourse, format);
        }
    }

    private void show(String docType, TreatmentCourse course, String format) {
        System.out.println("--- " + docType + " as " + format + " ---");
        System.out.println(new String(documents.produce(docType, course, format), StandardCharsets.UTF_8).trim());
    }

    /** Runs an action that should be refused and prints the reason. */
    private void attempt(String description, Runnable action) {
        try {
            action.run();
            System.out.println(description + " -> ALLOWED (this should not happen)");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println(description + " -> REFUSED: " + ex.getMessage());
        }
    }

    private static void title(String text) {
        System.out.println("\n=== " + text + " ===");
    }

    private static String money(double amount) {
        return String.format("GBP %.2f", amount);
    }
}
