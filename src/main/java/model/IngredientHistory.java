/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

public class IngredientHistory {
    private String type;               // IMPORT / EXPORT
    private LocalDateTime action_date; // import_date / taken_date
    private String ingredient_id;
    private String ingredient_name;
    private String unit;
    private double quantity;           // quantity_import / quantity_taken
    private String employee_id;

    public IngredientHistory() {}

    public IngredientHistory(String type, LocalDateTime action_date,
                             String ingredient_id, String ingredient_name,
                             String unit, double quantity, String employee_id) {
        this.type = type;
        this.action_date = action_date;
        this.ingredient_id = ingredient_id;
        this.ingredient_name = ingredient_name;
        this.unit = unit;
        this.quantity = quantity;
        this.employee_id = employee_id;
    }

    public String getType() { return type; }
    public LocalDateTime getAction_date() { return action_date; }
    public String getIngredient_id() { return ingredient_id; }
    public String getIngredient_name() { return ingredient_name; }
    public String getUnit() { return unit; }
    public double getQuantity() { return quantity; }
    public String getEmployee_id() { return employee_id; }

    public void setType(String type) { this.type = type; }
    public void setAction_date(LocalDateTime action_date) { this.action_date = action_date; }
    public void setIngredient_id(String ingredient_id) { this.ingredient_id = ingredient_id; }
    public void setIngredient_name(String ingredient_name) { this.ingredient_name = ingredient_name; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public void setEmployee_id(String employee_id) { this.employee_id = employee_id; }
}

