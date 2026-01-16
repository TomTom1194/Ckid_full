package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Ingredients {

    private String ingredient_id;
    private String name;
    private String unit;
    private double unit_price;
    private String supplier;
    private LocalDate expiry_date;

    // tồn kho thực tế
    private int stock;

    // ngưỡng cảnh báo
    private int safety_stock;

    // ===== CONSTRUCTOR =====
    public Ingredients() {}

    public Ingredients(String ingredient_id, String name, String unit,
                       double unit_price, String supplier,
                       LocalDate expiry_date,
                       int stock,
                       int safety_stock) {
        this.ingredient_id = ingredient_id;
        this.name = name;
        this.unit = unit;
        this.unit_price = unit_price;
        this.supplier = supplier;
        this.expiry_date = expiry_date;
        this.stock = stock;
        this.safety_stock = safety_stock;
    }

    // ===== GETTER / SETTER =====
    public String getIngredient_id() {
        return ingredient_id;
    }

    public void setIngredient_id(String ingredient_id) {
        this.ingredient_id = ingredient_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getUnit_price() {
        return unit_price;
    }

    public void setUnit_price(double unit_price) {
        this.unit_price = unit_price;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public LocalDate getExpiry_date() {
        return expiry_date;
    }

    public void setExpiry_date(LocalDate expiry_date) {
        this.expiry_date = expiry_date;
    }

    

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }



    public int getSafety_stock() {
        return safety_stock;
    }

    public void setSafety_stock(int safety_stock) {
        this.safety_stock = safety_stock;
    }
}
