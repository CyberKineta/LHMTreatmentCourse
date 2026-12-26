/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.model;

/**
 *
 * @author mohdy
 */
import lhm.ocl.Ocl;

public class TreatmentItem {
    private String itemId;
    private String itemType;
    private double cost;
    private boolean prepaid;
    private boolean delivered;

    public TreatmentItem(String itemId, String itemType, double cost) {
        this(itemId, itemType, cost, false, false);
    }

    public TreatmentItem(String itemId, String itemType, double cost,
                         boolean prepaid, boolean delivered) {
        this.itemId = itemId;
        this.itemType = itemType;
        setCost(cost);
        this.prepaid = prepaid;
        this.delivered = delivered;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public double getCost() {
        return cost;
    }

    // context TreatmentItem inv CostNotNegative: self.cost >= 0
    public final void setCost(double cost) {
        Ocl.inv("TreatmentItem", "CostNotNegative", cost >= 0, "cost is " + cost);
        this.cost = cost;
    }

    public boolean isPrepaid() {
        return prepaid;
    }

    public void setPrepaid(boolean prepaid) {
        this.prepaid = prepaid;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public void setDelivered(boolean delivered) {
        this.delivered = delivered;
    }
}