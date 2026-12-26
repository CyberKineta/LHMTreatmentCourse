/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.interfaces;

/**
 *
 * @author mohdy
 */
import java.util.List;
import lhm.model.Notification;
import lhm.model.Person;

public interface INotification {
    Notification notifyRecipients(List<Person> recipients, String message);
}