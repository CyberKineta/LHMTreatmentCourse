package lhm;

import java.time.LocalDate;
import java.util.Arrays;
import lhm.interfaces.IPayment;
import lhm.model.Client;
import lhm.model.Consultant;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.LongTermCourse;
import lhm.model.Practitioner;
import lhm.model.RestartFeePolicy;
import lhm.model.Surgeon;
import lhm.model.TreatmentItem;
import lhm.service.CourseDocumentService;
import lhm.service.CourseRepository;
import lhm.service.FeeService;
import lhm.service.InsuranceService;
import lhm.service.NotificationService;
import lhm.service.PaymentService;
import lhm.system.LHMCourseSystem;

/** Seed data with simple numbers: base fee 50, 20 a month, insurance surcharge 25. */
class TestData {
    static final String ID = "LT-1";

    final Client client = new Client("P1", "Test Client", "c@test.com", "1", "CL-1", "London");
    final Client stranger = new Client("P9", "Other Client", "o@test.com", "9", "CL-9", "Leeds");
    final Practitioner consultant = new Consultant("P2", "Dr. One", "1@test.com", "2", "S-1", "Orthopaedics");
    final Practitioner surgeon = new Surgeon("P3", "Dr. Two", "2@test.com", "3", "S-2", "Orthopaedics");
    final CourseRepository repository = new CourseRepository();
    final CourseDocumentService documents = new CourseDocumentService();
    final LongTermCourse course;
    final LHMCourseSystem system;

    TestData() {
        this(new PaymentService());
    }

    TestData(IPayment payments) {
        course = new LongTermCourse(ID, LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6),
                client, Arrays.asList(consultant), Arrays.asList(
                        new TreatmentItem("I1", "Consultation", 120, true, true),
                        new TreatmentItem("I2", "Physiotherapy", 350, true, false)), 2);
        course.activate();
        repository.savePractitioner(consultant);
        repository.savePractitioner(surgeon);
        repository.saveCourse(course);
        system = new LHMCourseSystem(repository, new FeeService(new RestartFeePolicy(50, 20)),
                new InsuranceService(), payments, new NotificationService(), documents);
    }

    void suspendFor(int months) {
        course.suspend(LocalDate.now().minusMonths(months));
    }

    void insureUntil(LocalDate validUntil) {
        InsurancePolicy policy = new InsurancePolicy("POL-1", validUntil, new Insurer("Test Insurer"));
        policy.setSurchargeRate("LONG_TERM", 25);
        course.setInsurancePolicy(policy);
    }
}
