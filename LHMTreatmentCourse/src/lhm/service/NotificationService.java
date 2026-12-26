/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.service;

/**
 *
 * @author mohdy
 */
import java.util.List;
import lhm.interfaces.INotification;
import lhm.model.Notification;
import lhm.model.Person;

public class NotificationService implements INotification {
    @Override
    public Notification notifyRecipients(List<Person> recipients, String message) {
        Notification notification = new Notification(message);
        for (Person person : recipients) {
            notification.send(person);
        }
        return notification;
    }
}
