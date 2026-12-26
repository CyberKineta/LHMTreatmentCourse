package lhm;

import java.time.LocalDate;
import java.util.Arrays;
import lhm.interfaces.IPayment;
import lhm.model.ChangeType;
import lhm.model.CourseChange;
import lhm.model.CourseStatus;
import lhm.model.Notification;
import lhm.model.Payment;
import lhm.model.Refund;
import lhm.model.RestartRequest;
import lhm.model.ShortTermCourse;
import lhm.model.TreatmentItem;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/** The main success scenario and alternative flows of Restart Treatment Course. */
public class RestartTreatmentCourseTest {
    private static final double DELTA = 0.001;
    private TestData data;

    @Before
    public void setUp() {
        data = new TestData();
    }

    private RestartRequest restart() {
        return data.system.restartCourse(TestData.ID, data.client);
    }

    private Payment pay(RestartRequest request, String method) {
        return data.system.takePayment(request.getRequestId(), request.getFee(), method);
    }

    @Test
    public void steps1To3_requestIsCreatedWithTheRightFee() {
        data.suspendFor(3);
        RestartRequest request = restart();
        assertEquals(110.0, request.getFee(), DELTA); // 50 + 3 x 20
        assertTrue(request.isOpen());
        assertEquals("nothing changes before payment", CourseStatus.SUSPENDED, data.course.getStatus());
    }

    @Test
    public void steps5And6_paymentRestartsTheCourseAndRecordsTheChange() {
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        RestartRequest request = restart();
        assertEquals("base fee only when no month has passed", 50.0, request.getFee(), DELTA);
        assertTrue(pay(request, "CARD").isPaid());

        assertEquals(CourseStatus.RESTARTED, data.course.getStatus());
        assertEquals(1, data.course.getRestartCount());
        assertNull(data.course.getCancellation());
        CourseChange last = data.system.getCourseHistory(TestData.ID).get(1);
        assertEquals(ChangeType.RESTART, last.getChangeType());
        assertSame(data.client, last.getMadeBy());
    }

    @Test
    public void step7_unavailablePractitionerIsReplaced() {
        data.suspendFor(1);
        data.consultant.setAvailable(false);
        pay(restart(), "CARD");
        assertEquals(Arrays.asList(data.surgeon), data.course.getPractitioners());
    }

    @Test
    public void step7_practitionerStaysWhenNoReplacementExists() {
        data.suspendFor(1);
        data.consultant.setAvailable(false);
        data.surgeon.setAvailable(false);
        pay(restart(), "CARD");
        assertEquals(Arrays.asList(data.consultant), data.course.getPractitioners());
    }

    @Test
    public void step8_clientAndEveryPractitionerAreNotified() {
        data.course.addPractitioner(data.surgeon);
        data.suspendFor(1);
        pay(restart(), "CARD");
        Notification sent = data.course.getNotifications().get(0);
        assertEquals(Arrays.asList(data.client, data.consultant, data.surgeon), sent.getRecipients());
        assertTrue(sent.getMessage().contains("RESTARTED"));
    }

    @Test
    public void flow1a_practitionerRestartsForTheClient() {
        data.suspendFor(1);
        RestartRequest request = data.system.restartCourse(TestData.ID, data.consultant);
        assertTrue(request.isApproved());
        pay(request, "CARD");
        assertSame(data.consultant, data.course.getHistory().get(0).getMadeBy());
    }

    @Test
    public void flow3a_insuredCoursePaysTheSurcharge() {
        data.insureUntil(LocalDate.now().plusYears(1));
        data.suspendFor(3);
        assertEquals(135.0, restart().getFee(), DELTA); // 50 + 60 + 25
    }

    @Test
    public void flow3a_expiredPolicyAddsNoSurcharge() {
        data.insureUntil(LocalDate.now().minusDays(1));
        data.suspendFor(3);
        assertEquals(110.0, restart().getFee(), DELTA);
    }

    @Test
    public void flow4a_rejectedFeeClosesTheRequest() {
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        RestartRequest request = restart();
        data.system.rejectRestart(request.getRequestId());
        assertTrue(request.isClosed());
        assertEquals(CourseStatus.CANCELLED, data.course.getStatus());
    }

    @Test
    public void flow5a_secondPaymentAttemptCanSucceed() {
        data.suspendFor(1);
        RestartRequest request = restart();
        assertFalse(pay(request, "DECLINED").isPaid());
        assertFalse(request.isClosed());
        assertTrue(pay(request, "CARD").isPaid());
        assertEquals(CourseStatus.RESTARTED, data.course.getStatus());
    }

    @Test
    public void flow5a_requestClosesAfterTwoFailures() {
        data.suspendFor(1);
        RestartRequest request = restart();
        pay(request, "DECLINED");
        pay(request, "DECLINED");
        assertTrue(request.isClosed());
        assertEquals(CourseStatus.SUSPENDED, data.course.getStatus());
        assertEquals(0, data.course.getRestartCount());
    }

    @Test
    public void courseCanBeRestartedMoreThanOnce() {
        for (int i = 1; i <= 2; i++) {
            data.system.cancelCourse(TestData.ID, data.client, "Pause " + i);
            pay(restart(), "CARD");
        }
        assertEquals(2, data.course.getRestartCount());
        assertEquals(4, data.course.getHistory().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void shortTermCourseCannotBeRestarted() {
        data.repository.saveCourse(new ShortTermCourse("ST-1", LocalDate.now(), LocalDate.now().plusDays(7),
                data.client, Arrays.asList(data.surgeon),
                Arrays.asList(new TreatmentItem("I3", "Vaccination", 60)), 1));
        data.system.restartCourse("ST-1", data.client);
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownCourseIsRefused() {
        data.system.restartCourse("NOPE", data.client);
    }

    @Test
    public void editAddsTheItemAndRecalculatesTheCost() {
        data.system.editCourse(TestData.ID, new CourseChange("C1",
                new TreatmentItem("I4", "X-Ray", 80), "Check progress", data.consultant));
        assertEquals(550.0, data.course.getEstimatedCost(), DELTA); // 120 + 350 + 80
        assertEquals(ChangeType.EDIT_ITEMS, data.course.getHistory().get(0).getChangeType());
    }

    @Test
    public void changeDurationMovesTheEndDate() {
        LocalDate newEnd = LocalDate.now().plusMonths(9);
        data.system.changeDuration(TestData.ID, newEnd, "Complex operation");
        assertEquals(newEnd, data.course.getPlannedEndDate());
    }

    @Test
    public void refundCoversOnlyUndeliveredPrepaidItems() {
        data.system.cancelCourse(TestData.ID, data.client, "Travelling");
        assertEquals(350.0, data.system.refundUnusedPayment(TestData.ID).getAmount(), DELTA);
    }

    @Test
    public void reallocatePractitionerReplacesTheOldOne() {
        data.system.reallocatePractitioner(TestData.ID, "P3");
        assertEquals(Arrays.asList(data.surgeon), data.course.getPractitioners());
    }

    /** Component test: the payment provider is swapped behind IPayment. */
    @Test
    public void paymentProviderCanBeReplacedByAStub() {
        IPayment offline = new IPayment() {
            @Override
            public Payment chargeRestartFee(String requestId, double amount, String method) {
                return new Payment("OFFLINE", amount, method); // pay() is never called
            }

            @Override
            public Refund issueRefund(double amount) {
                return new Refund(amount, LocalDate.now());
            }
        };
        data = new TestData(offline);
        data.suspendFor(1);
        assertFalse(pay(restart(), "CARD").isPaid());
        assertEquals(CourseStatus.SUSPENDED, data.course.getStatus());
    }
}
