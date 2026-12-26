/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
public abstract class Practitioner extends Person {
    private String staffNo;
    private String specialty;
    private boolean available;

    public Practitioner(String personId, String name, String email, String phone,
                        String staffNo, String specialty) {
        super(personId, name, email, phone);
        this.staffNo = staffNo;
        this.specialty = specialty;
        this.available = true;
    }

    public String getStaffNo() {
        return staffNo;
    }

    public void setStaffNo(String staffNo) {
        this.staffNo = staffNo;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean approveRestart(RestartRequest request) {
        if (request != null && isAvailable()) {
            request.approve(this);
            return true;
        }
        return false;
    }
}

