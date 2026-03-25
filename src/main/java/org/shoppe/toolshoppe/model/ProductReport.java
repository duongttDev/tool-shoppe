package org.shoppe.toolshoppe.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductReport {
    private String name;
    private int quantity;
    private double revenue;
    private double avgPrice;
    private double profit;
    private int thuyQuantity;
    private double thuyProfit;


}