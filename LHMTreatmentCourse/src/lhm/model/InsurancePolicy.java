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
import java.util.HashMap;
import java.util.Map;
import lhm.ocl.Ocl;

public class InsurancePolicy {
    private String policyNo;
    private LocalDate validUntil;
    private Insurer insurer;
    private Map<String, Double> surchargeRates;

    public InsurancePolicy(String policyNo, LocalDate validUntil, Insurer insurer) {
        this.policyNo = policyNo;
        this.validUntil = validUntil;
        this.insurer = insurer;
        this.surchargeRates = new HashMap<>();
    }

    public void setSurchargeRate(String itemType, double surcharge) {
        // context InsurancePolicy inv SurchargeNotNegative: self.surchargeRates->forAll(r | r >= 0)
        Ocl.inv("InsurancePolicy", "SurchargeNotNegative", surcharge >= 0, "surcharge is " + surcharge);
        surchargeRates.put(itemType, surcharge);
    }

    public double surchargeFor(String itemType) {
        if (!isValid()) {
            return 0.0;
        }
        return surchargeRates.getOrDefault(itemType, 0.0);
    }

    public boolean isValid() {
        return validUntil != null && !validUntil.isBefore(LocalDate.now());
    }

    public String getPolicyNo() {
        return policyNo;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public Insurer getInsurer() {
        return insurer;
    }
}