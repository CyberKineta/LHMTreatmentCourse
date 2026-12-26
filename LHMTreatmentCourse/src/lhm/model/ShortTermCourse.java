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
import java.util.List;

public class ShortTermCourse extends TreatmentCourse {
    private int sessions;

    public ShortTermCourse(String courseId, LocalDate startDate, LocalDate plannedEndDate,
                           Client client, List<Practitioner> initialPractitioners,
                           List<TreatmentItem> initialItems, int sessions) {
        super(courseId, startDate, plannedEndDate, client, initialPractitioners, initialItems);
        this.sessions = sessions;
    }

    public int getSessions() {
        return sessions;
    }

    public void setSessions(int sessions) {
        this.sessions = sessions;
    }
}