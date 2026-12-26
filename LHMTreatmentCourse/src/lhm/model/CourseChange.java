/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
        
public class CourseChange {
    private String changeId;
    private LocalDateTime changedOn;
    private ChangeType changeType;
    private String oldValue;
    private String newValue;
    private String reason;
    private Person madeBy;
    private TreatmentItem newItem;

    /** An EDIT_ITEMS change that adds an item to the course. */
    public CourseChange(String changeId, TreatmentItem newItem, String reason, Person madeBy) {
        this(changeId, ChangeType.EDIT_ITEMS, "-", newItem.getItemType(), reason, madeBy);
        this.newItem = newItem;
    }

    public CourseChange(String changeId, ChangeType changeType, String oldValue,
                        String newValue, String reason, Person madeBy) {
        this.changeId = changeId;
        this.changedOn = LocalDateTime.now();
        this.changeType = changeType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.reason = reason;
        this.madeBy = madeBy;
    }

    public String getChangeId() {
        return changeId;
    }

    public LocalDateTime getChangedOn() {
        return changedOn;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public String getReason() {
        return reason;
    }

    public Person getMadeBy() {
        return madeBy;
    }

    public TreatmentItem getNewItem() {
        return newItem;
    }

    @Override
    public String toString() {
        return "[" + changedOn.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "] " + changeType + ": " + oldValue
                + " -> " + newValue + " (" + reason + ") by "
                + (madeBy != null ? madeBy.getName() : "System");
    }
}