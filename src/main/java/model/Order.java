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
    private float discount_value;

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

    public float getDiscount_value() {
        return discount_value;
    }

    @Override
    public String toString() {
        return "Orders{" + "order_id=" + order_id + ", customer_id=" + customer_id + ", employee_id=" + employee_id + ", order_date=" + order_date + ", total_amount=" + total_amount + ", payment_method=" + payment_method + ", voucher_code=" + voucher_code + ", discount_value=" + discount_value + '}';
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }

    public void setCustomer_id(int customer_id) {
        this.customer_id = customer_id;
    }

    public void setEmployee_id(String employee_id) {
        this.employee_id = employee_id;
    }

    public void setOrder_date(LocalDateTime order_date) {
        this.order_date = order_date;
    }

    public void setTotal_amount(float total_amount) {
        this.total_amount = total_amount;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public void setVoucher_code(String voucher_code) {
        this.voucher_code = voucher_code;
    }

    public void setDiscount_value(int discount_value) {
        this.discount_value = discount_value;
    }

    public Order() {
    }
    

    public Order(int order_id, int customer_id, String employee_id, LocalDateTime order_date, float total_amount, String payment_method, String voucher_code, float discount_value) {
        this.order_id = order_id;
        this.customer_id = customer_id;
        this.employee_id = employee_id;
        this.order_date = order_date;
        this.total_amount = total_amount;
        this.payment_method = payment_method;
        this.voucher_code = voucher_code;
        this.discount_value = discount_value;
    }
    
    
}
