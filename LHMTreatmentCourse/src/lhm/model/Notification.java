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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Notification {
    private String message;
    private LocalDateTime sentAt;
    private List<Person> recipients;

    public Notification(String message) {
        this.message = message;
        this.sentAt = LocalDateTime.now();
        this.recipients = new ArrayList<>();
    }

    public boolean send(Person to) {
        if (to == null) {
            return false;
        }
        if (!recipients.contains(to)) {
            recipients.add(to);
        }
        System.out.println("[Notification to " + to.getName() + " <" + to.getEmail() + ">]: " + message);
        return true;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public List<Person> getRecipients() {
        return Collections.unmodifiableList(recipients);
    }
}