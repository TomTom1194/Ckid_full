/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * FXML Controller class
 *
 * @author fullhouse
 */
public class Main_layoutController implements Initializable {

    @FXML
    private Button btnOrders;
    @FXML
    private Button btnMenu;
    @FXML
    private Button btnEmployees;
    @FXML
    private Button btnIngredients;
//    @FXML
//    private Button btnSalary;
    @FXML
    private Button btnCustomers;
    @FXML
    private Button btnVouchers;
    @FXML
    private Button btnCalculating;
    @FXML
    private StackPane contentPane;
    @FXML
    private Label username;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
//        System.out.println("btnOrders=" + btnOrders);
//        System.out.println("btnMenu=" + btnMenu);
//        System.out.println("btnEmployees=" + btnEmployees);
//        System.out.println("btnIngredients=" + btnIngredients);
//        System.out.println("btnCustomers=" + btnCustomers);
//        System.out.println("btnVouchers=" + btnVouchers);
//        System.out.println("btnCalculating=" + btnCalculating);
//        System.out.println("contentPane=" + contentPane);
//        System.out.println("username=" + username);

        setUsername("Admin");
        openOrders();
    }

    public void setUsername(String name) {
        username.setText(name);
    }

    @FXML
    private void openOrders() {
        loadView("orders.fxml", btnOrders);
    }

    @FXML
    private void openMenu() {
        loadView("menu.fxml", btnMenu);
    }

    @FXML
    private void openEmployees() {
        loadView("employee_root.fxml", btnEmployees);
    }

    @FXML
    private void openIngredients() {
        loadView("ingredients.fxml", btnIngredients);
    }

//    @FXML
//    private void openSalary() {
//        loadView("salary.fxml", btnSalary);
//    }
    @FXML
    private void openCustomers() {
        loadView("customers.fxml", btnCustomers);
    }

    @FXML
    private void openVouchers() {
        loadView("vouchers.fxml", btnVouchers);
    }

    @FXML
    private void openCalculating() {
        loadView("calculating.fxml", btnCalculating);
    }

    private void loadView(String fxml, Button activeBtn) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/" + fxml)
            );
            Parent view = loader.load();
            contentPane.getChildren().setAll(view);
            setActiveButton(activeBtn);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button activeBtn) {
        Button[] buttons = {
            btnOrders, btnMenu, btnEmployees, btnIngredients,
            btnCustomers, btnVouchers, btnCalculating
        };

        for (Button btn : buttons) {
            btn.getStyleClass().remove("active");
        }

        activeBtn.getStyleClass().add("active");
    }

}
