/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
public class Consultant extends Practitioner {
    public Consultant(String personId, String name, String email, String phone,
                      String staffNo, String specialty) {
        super(personId, name, email, phone, staffNo, specialty);
    }

    @Override
    public String getRoleDescription() {
        return "Consultant (" + getSpecialty() + ")";
    }
}