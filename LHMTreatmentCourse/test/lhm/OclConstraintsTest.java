package lhm;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lhm.model.CourseChange;
import lhm.model.CourseStatus;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.LongTermCourse;
import lhm.model.Practitioner;
import lhm.model.RestartFeePolicy;
import lhm.model.RestartRequest;
import lhm.model.TreatmentItem;
import lhm.ocl.OclViolationException;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/** Breaks each OCL constraint in OCL.md and checks that the right rule stops it. */
public class OclConstraintsTest {
    private final LocalDate today = LocalDate.now();
    private TestData data;

    @Before
    public void setUp() {
        data = new TestData();
    }

    private void assertViolates(String kind, String rule, Runnable action) {
        try {
            action.run();
        } catch (OclViolationException ex) {
            assertEquals(rule, ex.getRule());
            assertEquals(kind, ex.getKind());
            return;
        }
        fail("Expected " + kind + " " + rule + " to be violated");
    }

    private void newCourse(lhm.model.Client client, List<Practitioner> team,
                           List<TreatmentItem> items, LocalDate end) {
        new LongTermCourse("X", today, end, client, team, items, 1);
    }

    private final List<TreatmentItem> items = Arrays.asList(new TreatmentItem("I", "Consultation", 10));

    @Test
    public void courseInvariants() {
        List<Practitioner> team = Arrays.asList(data.consultant);
        LocalDate end = today.plusDays(1);
        assertViolates("inv", "HasClient", () -> newCourse(null, team, items, end));
        assertViolates("inv", "HasPractitioner", () -> newCourse(data.client, Collections.emptyList(), items, end));
        assertViolates("inv", "HasItems", () -> newCourse(data.client, team, Collections.emptyList(), end));
        assertViolates("inv", "EndAfterStart", () -> newCourse(data.client, team, items, today)); // boundary
        newCourse(data.client, team, items, end); // one day later is accepted
    }

    @Test
    public void amountsAreNeverNegative() {
        assertViolates("inv", "CostNotNegative", () -> new TreatmentItem("I", "Consultation", -1));
        assertViolates("inv", "RatesNotNegative", () -> new RestartFeePolicy(-1, 20));
        assertViolates("inv", "RatesNotNegative", () -> new RestartFeePolicy(50, -1));
        assertViolates("inv", "SurchargeNotNegative",
                () -> new InsurancePolicy("P", today, new Insurer("A")).setSurchargeRate("LONG_TERM", -1));
        data.suspendFor(1);
        RestartRequest request = data.course.restart();
        assertViolates("inv", "FeeNotNegative", () -> request.setFee(-1));
    }

    @Test
    public void flow2a_activeOrCompletedCourseCannotRestart() {
        assertViolates("pre", "CanRestart", () -> data.system.restartCourse(TestData.ID, data.client));
        data.course.complete();
        assertViolates("pre", "CanRestart", () -> data.system.restartCourse(TestData.ID, data.client));
        assertTrue("no request is left behind", data.course.getRestartRequests().isEmpty());
    }

    @Test
    public void onlyTheClientOrPractitionersMayChangeTheCourse() {
        assertViolates("pre", "AuthorisedPerson",
                () -> data.system.cancelCourse(TestData.ID, data.stranger, "No reason"));
        assertViolates("pre", "AuthorisedPerson", () -> data.system.editCourse(TestData.ID,
                new CourseChange("C", items.get(0), "Add", data.stranger)));
        assertViolates("pre", "AuthorisedPerson",
                () -> data.course.changeDuration(today.plusYears(1), "Longer", data.stranger));
        assertEquals(CourseStatus.ACTIVE, data.course.getStatus());
        assertTrue(data.course.getHistory().isEmpty());

        data.suspendFor(1);
        assertViolates("pre", "AuthorisedPerson", () -> data.system.restartCourse(TestData.ID, data.stranger));
    }

    @Test
    public void onlyOneRestartRequestIsOpenAtATime() {
        data.suspendFor(1);
        RestartRequest first = data.system.restartCourse(TestData.ID, data.client);
        assertViolates("pre", "NoOpenRequest", () -> data.system.restartCourse(TestData.ID, data.client));
        data.system.rejectRestart(first.getRequestId());
        assertTrue(data.system.restartCourse(TestData.ID, data.client).isOpen());
    }

    @Test
    public void restartFeeIsPaidExactlyOnce() {
        data.suspendFor(1);
        RestartRequest request = data.system.restartCourse(TestData.ID, data.client);
        String id = request.getRequestId();
        assertViolates("pre", "ExactFee", () -> data.system.takePayment(id, request.getFee() - 0.01, "CARD"));
        assertViolates("pre", "ExactFee", () -> data.system.takePayment(id, request.getFee() + 0.01, "CARD"));
        data.system.takePayment(id, request.getFee(), "CARD");
        assertViolates("pre", "RequestOpen", () -> data.system.takePayment(id, request.getFee(), "CARD"));
        assertViolates("pre", "RequestOpen", () -> data.system.rejectRestart(id));
        assertEquals(1, data.course.getRestartCount());
    }

    @Test
    public void courseCannotRestartWithoutPayment() {
        data.suspendFor(1);
        RestartRequest request = data.course.restart();
        assertViolates("pre", "FeePaid", () -> data.course.completeRestart(request));
        assertEquals(CourseStatus.SUSPENDED, data.course.getStatus());
    }

    @Test
    public void cancelRules() {
        assertViolates("pre", "ReasonGiven", () -> data.system.cancelCourse(TestData.ID, data.client, "  "));
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        assertViolates("pre", "NotEnded", () -> data.system.cancelCourse(TestData.ID, data.client, "Again"));
    }

    @Test
    public void refundRules() {
        assertViolates("pre", "IsCancelled", () -> data.system.refundUnusedPayment(TestData.ID));
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        data.system.refundUnusedPayment(TestData.ID);
        assertViolates("pre", "NotRefunded", () -> data.system.refundUnusedPayment(TestData.ID));

        // After a restart, the item that was refunded is not refunded a second time
        RestartRequest request = data.system.restartCourse(TestData.ID, data.client);
        data.system.takePayment(request.getRequestId(), request.getFee(), "CARD");
        data.system.cancelCourse(TestData.ID, data.client, "Travelling again");
        assertViolates("pre", "RefundIsDue", () -> data.system.refundUnusedPayment(TestData.ID));
    }

    @Test
    public void durationRules() {
        LocalDate start = data.course.getStartDate();
        assertViolates("pre", "EndAfterStart", () -> data.system.changeDuration(TestData.ID, start, "Too early"));
        data.system.changeDuration(TestData.ID, start.plusDays(1), "Shortest course"); // boundary
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        assertViolates("pre", "NotEnded",
                () -> data.system.changeDuration(TestData.ID, today.plusYears(1), "Longer"));
    }

    @Test
    public void statusRules() {
        assertViolates("pre", "IsPlanned", () -> data.course.activate());
        data.suspendFor(1);
        assertViolates("pre", "IsRunning", () -> data.suspendFor(2));
        assertViolates("pre", "IsRunning", () -> data.course.complete());
    }

    @Test
    public void reallocationRules() {
        assertViolates("pre", "NotAllocated", () -> data.system.reallocatePractitioner(TestData.ID, "P2"));
        data.surgeon.setAvailable(false);
        assertViolates("pre", "IsAvailable", () -> data.system.reallocatePractitioner(TestData.ID, "P3"));
    }
}
