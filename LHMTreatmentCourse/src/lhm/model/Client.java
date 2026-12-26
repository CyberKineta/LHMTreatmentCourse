/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import java.util.ArrayList;
import java.util.List;

public class Client extends Person {
    private String clientNo;
    private String address;
    private List<InsurancePolicy> policies;
    private List<TreatmentCourse> courses;

    public Client(String personId, String name, String email, String phone,
                  String clientNo, String address) {
        super(personId, name, email, phone);
        this.clientNo = clientNo;
        this.address = address;
        this.policies = new ArrayList<>();
        this.courses = new ArrayList<>();
    }

    public String getClientNo() {
        return clientNo;
    }

    public void setClientNo(String clientNo) {
        this.clientNo = clientNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<InsurancePolicy> getPolicies() {
        return policies;
    }

    public void addPolicy(InsurancePolicy policy) {
        if (policy != null && !policies.contains(policy)) {
            policies.add(policy);
        }
    }

    public List<TreatmentCourse> getCourses() {
        return courses;
    }

    public void addCourse(TreatmentCourse course) {
        if (course != null && !courses.contains(course)) {
            courses.add(course);
        }
    }

    @Override
    public String getRoleDescription() {
        return "Client (" + clientNo + ")";
    }
}