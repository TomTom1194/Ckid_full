/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

/**
 *
 * @author fullhouse
 */
public class Order {
    private int order_id;
    private int customer_id;
    private String employee_id;
    private LocalDateTime order_date;
    private float total_amount;
    private String payment_method;
    private String voucher_code;
    private int discount_value;

    public int getOrder_id() {
        return order_id;
    }

    public int getCustomer_id() {
        return customer_id;
    }

    public String getEmployee_id() {
        return employee_id;
    }

    public LocalDateTime getOrder_date() {
        return order_date;
    }

    public float getTotal_amount() {
        return total_amount;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public String getVoucher_code() {
        return voucher_code;
    }

    public int getDiscount_value() {
        return discount_value;
    }

    @Override
    public String toString() {
        return "Orders{" + "order_id=" + order_id + ", customer_id=" + customer_id + ", employee_id=" + employee_id + ", order_date=" + order_date + ", total_amount=" + total_amount + ", payment_method=" + payment_method + ", voucher_code=" + voucher_code + ", discount_value=" + discount_value + '}';
    }
    
    
}
