/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Order;

/**
 * FXML Controller class
 *
 * @author fullhouse
 */
public class OrdersController implements Initializable {

    @FXML
    private TableColumn<Order, Integer> col_orderid;
    @FXML
    private TableColumn<Order, Integer> col_customerid;
    @FXML
    private TableColumn<Order, String> col_employee_id;
    @FXML
    private TableColumn<Order, LocalDateTime> col_order_date;
    @FXML
    private TableColumn<Order, String> col_vouchercode;
    @FXML
    private TableColumn<Order, Integer> col_discountvalue;
    @FXML
    private TableColumn<Order, Float> col_totalamount;
    @FXML
    private TableColumn<Order, String> col_paymentmethod;
    @FXML
    private Label lalTotal;
    @FXML
    private Label lblPage;
    @FXML
    private TableView<Order> tbOrders;
    @FXML
    private DatePicker dpOrderDate;

    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
