/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lhm.ocl.Ocl;

public class LongTermCourse extends TreatmentCourse {
    private int reviewInterval;
    private int restartCount;
    private LocalDate inactiveSince;
    private List<RestartRequest> restartRequests;

    public LongTermCourse(String courseId, LocalDate startDate, LocalDate plannedEndDate,
                          Client client, List<Practitioner> initialPractitioners,
                          List<TreatmentItem> initialItems, int reviewInterval) {
        super(courseId, startDate, plannedEndDate, client, initialPractitioners, initialItems);
        this.reviewInterval = reviewInterval;
        this.restartCount = 0;
        this.restartRequests = new ArrayList<>();
    }

    public boolean canRestart() {
        return getStatus() == CourseStatus.CANCELLED || getStatus() == CourseStatus.SUSPENDED;
    }

    public void changeDuration(LocalDate newEndDate, String reason) {
        changeDuration(newEndDate, reason, getClient());
    }

    public void changeDuration(LocalDate newEndDate, String reason, Person requestedBy) {
        Ocl.pre("LongTermCourse::changeDuration", "NotEnded",
                getStatus() != CourseStatus.CANCELLED && getStatus() != CourseStatus.COMPLETED,
                "status is " + getStatus());
        Ocl.pre("LongTermCourse::changeDuration", "AuthorisedPerson", isAuthorised(requestedBy),
                "not the client or a practitioner of the course");
        Ocl.pre("LongTermCourse::changeDuration", "EndAfterStart", isAfterStart(newEndDate),
                "start " + getStartDate() + ", new end " + newEndDate);

        String oldDate = String.valueOf(getPlannedEndDate());
        setPlannedEndDate(newEndDate);
        recordChange(ChangeType.CHANGE_DURATION, oldDate, String.valueOf(newEndDate), reason, requestedBy);
    }

    @Override
    public Cancellation cancel(Person requestedBy, String reason) {
        LocalDate since = getStatus() == CourseStatus.SUSPENDED ? inactiveSince : LocalDate.now();
        Cancellation result = super.cancel(requestedBy, reason);
        this.inactiveSince = since;
        return result;
    }

    public void suspend(LocalDate suspendedDate) {
        Ocl.pre("LongTermCourse::suspend", "IsRunning", isRunning(), "status is " + getStatus());
        setStatus(CourseStatus.SUSPENDED);
        this.inactiveSince = suspendedDate;
    }

    public RestartRequest restart() {
        return restart(getClient());
    }

    /*
     * context LongTermCourse::restart(requestedBy : Person) : RestartRequest
     *   pre  CanRestart:       self.status = CourseStatus::CANCELLED or self.status = CourseStatus::SUSPENDED
     *   pre  AuthorisedPerson: self.client = requestedBy or self.practitioners->includes(requestedBy)
     *   pre  NoOpenRequest:    not self.restartRequests->exists(r | r.isOpen())
     *   post RequestCreated:   self.restartRequests->size() = self.restartRequests@pre->size() + 1
     */
    public RestartRequest restart(Person requestedBy) {
        Ocl.pre("LongTermCourse::restart", "CanRestart", canRestart(), "status is " + getStatus());
        Ocl.pre("LongTermCourse::restart", "AuthorisedPerson", isAuthorised(requestedBy),
                "not the client or a practitioner of the course");
        Ocl.pre("LongTermCourse::restart", "NoOpenRequest", !hasOpenRestartRequest(),
                "an earlier restart request is still open");
        int requestsBefore = restartRequests.size();

        String reqId = "REQ-" + UUID.randomUUID().toString().substring(0, 8);
        RestartRequest request = new RestartRequest(reqId, this, requestedBy);
        restartRequests.add(request);

        Ocl.post("LongTermCourse::restart", "RequestCreated",
                restartRequests.size() == requestsBefore + 1, "the request was not stored");
        return request;
    }

    private boolean hasOpenRestartRequest() {
        for (RestartRequest request : restartRequests) {
            if (request.isOpen()) {
                return true;
            }
        }
        return false;
    }

    /*
     * context LongTermCourse::completeRestart(request : RestartRequest)
     *   pre  FeePaid:   self.restartRequests->includes(request) and request.payment.paid
     *   pre  CanRestart
     *   post Restarted: self.status = CourseStatus::RESTARTED
     *                   and self.restartCount = self.restartCount@pre + 1
     *                   and self.history->size() = self.history@pre->size() + 1
     */
    public void completeRestart(RestartRequest request) {
        Ocl.pre("LongTermCourse::completeRestart", "FeePaid",
                restartRequests.contains(request) && request.isPaid(), "the restart fee has not been paid");
        Ocl.pre("LongTermCourse::completeRestart", "CanRestart", canRestart(), "status is " + getStatus());
        int countBefore = restartCount;
        int historyBefore = getHistory().size();

        String oldStatus = getStatus().name();
        setStatus(CourseStatus.RESTARTED);
        this.restartCount++;
        this.inactiveSince = null;
        clearCancellation();
        recordChange(ChangeType.RESTART, oldStatus, CourseStatus.RESTARTED.name(),
                "Course restarted after fee payment", request.getRequestedBy());

        Ocl.post("LongTermCourse::completeRestart", "Restarted",
                getStatus() == CourseStatus.RESTARTED && restartCount == countBefore + 1
                        && getHistory().size() == historyBefore + 1,
                "the restart was not recorded");
    }

    public long getMonthsInactive() {
        if (inactiveSince == null) {
            return 0;
        }
        long months = ChronoUnit.MONTHS.between(inactiveSince, LocalDate.now());
        return Math.max(0, months);
    }

    public void setInactiveSince(LocalDate inactiveSince) {
        this.inactiveSince = inactiveSince;
    }

    public int getReviewInterval() {
        return reviewInterval;
    }

    public void setReviewInterval(int reviewInterval) {
        this.reviewInterval = reviewInterval;
    }

    public int getRestartCount() {
        return restartCount;
    }

    public List<RestartRequest> getRestartRequests() {
        return Collections.unmodifiableList(restartRequests);
    }
}
