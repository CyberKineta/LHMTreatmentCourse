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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lhm.ocl.Ocl;

public abstract class TreatmentCourse {
    private String courseId;
    private LocalDate startDate;
    private LocalDate plannedEndDate;
    private double estimatedCost;
    private CourseStatus status;

    private Client client;
    private List<Practitioner> practitioners;
    private InsurancePolicy insurancePolicy;
    private Cancellation cancellation;

    // Composition: owned exclusively by TreatmentCourse
    private List<TreatmentItem> items;
    private List<CourseChange> history;
    private List<Notification> notifications;

    public TreatmentCourse(String courseId, LocalDate startDate, LocalDate plannedEndDate,
                           Client client, List<Practitioner> initialPractitioners,
                           List<TreatmentItem> initialItems) {
        this.courseId = courseId;
        this.startDate = startDate;
        this.plannedEndDate = plannedEndDate;
        this.status = CourseStatus.PLANNED;
        this.client = client;

        this.practitioners = new ArrayList<>();
        if (initialPractitioners != null) {
            this.practitioners.addAll(initialPractitioners);
        }

        this.items = new ArrayList<>();
        if (initialItems != null) {
            this.items.addAll(initialItems);
        }

        this.history = new ArrayList<>();
        this.notifications = new ArrayList<>();
        this.estimatedCost = calculateItemsTotal();

        checkInvariants();
        client.addCourse(this);
    }

    /*
     * context TreatmentCourse
     *   inv HasClient:        self.client->size() = 1
     *   inv HasPractitioner:  self.practitioners->size() >= 1
     *   inv HasItems:         self.items->size() >= 1
     *   inv EndAfterStart:    self.plannedEndDate > self.startDate
     */
    protected final void checkInvariants() {
        Ocl.inv("TreatmentCourse", "HasClient", client != null, "a course belongs to one client");
        Ocl.inv("TreatmentCourse", "HasPractitioner", !practitioners.isEmpty(),
                "a course needs at least one practitioner");
        Ocl.inv("TreatmentCourse", "HasItems", !items.isEmpty(), "a course needs at least one item");
        Ocl.inv("TreatmentCourse", "EndAfterStart", isAfterStart(plannedEndDate),
                "start " + startDate + ", planned end " + plannedEndDate);
    }

    protected boolean isAfterStart(LocalDate date) {
        return startDate != null && date != null && date.isAfter(startDate);
    }

    /** Only the course's own client or one of its practitioners may change it. */
    public boolean isAuthorised(Person person) {
        return person != null && (person == client || practitioners.contains(person));
    }

    /** A course is running when treatment can go on. */
    public boolean isRunning() {
        return status == CourseStatus.ACTIVE || status == CourseStatus.RESTARTED;
    }

    public void activate() {
        Ocl.pre("TreatmentCourse::activate", "IsPlanned", status == CourseStatus.PLANNED, "status is " + status);
        status = CourseStatus.ACTIVE;
    }

    public void complete() {
        Ocl.pre("TreatmentCourse::complete", "IsRunning", isRunning(), "status is " + status);
        status = CourseStatus.COMPLETED;
    }

    protected double calculateItemsTotal() {
        double total = 0.0;
        for (TreatmentItem item : items) {
            total += item.getCost();
        }
        return total;
    }

    public double getEstimatedCost() {
        this.estimatedCost = calculateItemsTotal();
        return estimatedCost;
    }

    public void edit(CourseChange change) {
        Ocl.pre("TreatmentCourse::edit", "NotEnded",
                status != CourseStatus.CANCELLED && status != CourseStatus.COMPLETED, "status is " + status);
        Ocl.pre("TreatmentCourse::edit", "AuthorisedPerson",
                change != null && isAuthorised(change.getMadeBy()), "not the client or a practitioner of the course");
        if (change.getNewItem() != null) {
            items.add(change.getNewItem());
        }
        history.add(change);
        this.estimatedCost = calculateItemsTotal();
    }

    public Cancellation cancel(String reason) {
        return cancel(client, reason);
    }

    public Cancellation cancel(Person requestedBy, String reason) {
        Ocl.pre("TreatmentCourse::cancel", "NotEnded",
                status != CourseStatus.CANCELLED && status != CourseStatus.COMPLETED, "status is " + status);
        Ocl.pre("TreatmentCourse::cancel", "AuthorisedPerson", isAuthorised(requestedBy),
                "not the client or a practitioner of the course");
        Ocl.pre("TreatmentCourse::cancel", "ReasonGiven", reason != null && !reason.trim().isEmpty(),
                "a cancellation reason is required");
        int historyBefore = history.size(); // history@pre->size()

        String oldStatus = this.status.name();
        this.status = CourseStatus.CANCELLED;

        double unusedRefund = 0.0;
        for (TreatmentItem item : items) {
            if (item.isPrepaid() && !item.isDelivered()) {
                unusedRefund += item.getCost();
            }
        }

        this.cancellation = new Cancellation(reason, unusedRefund);
        recordChange(ChangeType.CANCEL, oldStatus, CourseStatus.CANCELLED.name(), reason, requestedBy);

        Ocl.post("TreatmentCourse::cancel", "CancelRecorded",
                status == CourseStatus.CANCELLED && history.size() == historyBefore + 1,
                "the cancellation was not recorded");
        return this.cancellation;
    }

    /** After a refund the unused items are no longer prepaid, so they cannot be refunded again. */
    public void markUnusedItemsRefunded() {
        for (TreatmentItem item : items) {
            if (item.isPrepaid() && !item.isDelivered()) {
                item.setPrepaid(false);
            }
        }
    }

    /** A restarted course has no active cancellation; the history still shows it. */
    protected void clearCancellation() {
        this.cancellation = null;
    }

    protected void recordChange(ChangeType type, String oldVal, String newVal,
                                String reason, Person madeBy) {
        String changeId = "CHG-" + UUID.randomUUID().toString().substring(0, 8);
        history.add(new CourseChange(changeId, type, oldVal, newVal, reason, madeBy));
    }

    public void addItem(TreatmentItem item) {
        if (item != null) {
            items.add(item);
            this.estimatedCost = calculateItemsTotal();
        }
    }

    public void addPractitioner(Practitioner practitioner) {
        if (practitioner != null && !practitioners.contains(practitioner)) {
            practitioners.add(practitioner);
        }
    }

    public void replacePractitioner(Practitioner oldPractitioner, Practitioner newPractitioner) {
        if (newPractitioner == null) {
            return;
        }
        if (oldPractitioner != null) {
            practitioners.remove(oldPractitioner);
        }
        if (!practitioners.contains(newPractitioner)) {
            practitioners.add(newPractitioner);
        }
    }

    public void addNotification(Notification notification) {
        if (notification != null) {
            notifications.add(notification);
        }
    }

    // Getters and controlled setters
    public String getCourseId() {
        return courseId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getPlannedEndDate() {
        return plannedEndDate;
    }

    protected void setPlannedEndDate(LocalDate plannedEndDate) {
        this.plannedEndDate = plannedEndDate;
    }

    public CourseStatus getStatus() {
        return status;
    }

    // Not public: the status changes only through activate(), cancel(), restart and complete()
    protected void setStatus(CourseStatus status) {
        this.status = status;
    }

    public Client getClient() {
        return client;
    }

    public List<Practitioner> getPractitioners() {
        return Collections.unmodifiableList(practitioners);
    }

    public InsurancePolicy getInsurancePolicy() {
        return insurancePolicy;
    }

    public void setInsurancePolicy(InsurancePolicy insurancePolicy) {
        this.insurancePolicy = insurancePolicy;
    }

    public Cancellation getCancellation() {
        return cancellation;
    }

    public List<TreatmentItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<CourseChange> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}