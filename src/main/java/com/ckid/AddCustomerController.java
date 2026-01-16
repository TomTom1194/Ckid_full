/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.CustomersDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Customers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AddCustomerController {

    @FXML
    private TextField txtName;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtRegisterDate;

    private LocalDateTime registerDate;

    private CustomersDAO dao = new CustomersDAO();

    @FXML
    public void initialize() {
        // ✅ set mặc định thời điểm hiện tại
        registerDate = LocalDateTime.now();

        DateTimeFormatter formatter
                = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        txtRegisterDate.setText(registerDate.format(formatter));
    }

    @FXML
    public void saveCustomer() {

        String phone = txtPhone.getText() == null ? "" : txtPhone.getText().trim();
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

        
        if (phone.isBlank()) {
            alert("Phone number is required");
            return;
        }

        if (!phone.matches("\\d+")) {
            alert("Phone number must contain digits only");
            return;
        }

        if (dao.existsByPhone(phone)) {
            alert("This phone number already exists!");
            return;
        }

        
        if (!email.isBlank()) {
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                alert("Invalid email format!");
                return;
            }
        }

        Customers c = new Customers();
        c.setName(name.isBlank() ? null : name);     
        c.setPhone(phone);
        c.setEmail(email.isBlank() ? null : email);  

        c.setRegisterDate(registerDate);

        boolean success = dao.insert(c);

        if (success) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Customer added successfully!").show();
            close();
        } else {
            new Alert(Alert.AlertType.ERROR,
                    "Insert failed! Check database.").show();
        }
    }

    @FXML
    public void cancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) txtName.getScene().getWindow();
        stage.close();
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).show();
    }
}
