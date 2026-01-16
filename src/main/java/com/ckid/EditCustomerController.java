/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.CustomersDAO;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Customers;
import javafx.fxml.FXML;

public class EditCustomerController {

    @FXML
    private TextField txtId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPoints;

    private Customers customer;

    private CustomersController parent;

    public void setParent(CustomersController c) {
        this.parent = c;
    }

    
    public void setCustomer(Customers c) {
        this.customer = c;

        txtId.setText(String.valueOf(c.getId()));
        txtName.setText(c.getName());
        txtPhone.setText(c.getPhone());
        txtEmail.setText(c.getEmail());
        txtPoints.setText(String.valueOf(c.getPoints()));
    }

    // ---- NÚT UPDATE ----
    @FXML
    public void onUpdate() {

        // ===== VALIDATE PHONE =====
        if (txtPhone.getText().isBlank()) {
            new Alert(Alert.AlertType.WARNING,
                    "Phone number is required!").show();
            return;
        }

        if (!txtPhone.getText().matches("\\d+")) {
            new Alert(Alert.AlertType.WARNING,
                    "Phone number must contain digits only!").show();
            return;
        }

        CustomersDAO dao = new CustomersDAO();
        if (dao.existsByPhoneExceptId(
                txtPhone.getText().trim(),
                customer.getId())) {

            new Alert(Alert.AlertType.WARNING,
                    "This phone number already belongs to another customer!").show();
            return;
        }

        try {
            String name = txtName.getText() == null ? "" : txtName.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

            
            customer.setName(name.isBlank() ? null : name);

            
            if (!email.isBlank()) {
                if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                    new Alert(Alert.AlertType.WARNING,
                            "Invalid email format!").show();
                    return;
                }
                customer.setEmail(email);
            } else {
                customer.setEmail(null);
            }

            
            customer.setPhone(txtPhone.getText().trim());

            
            customer.setPoints(Integer.parseInt(txtPoints.getText().trim()));

            if (dao.update(customer)) {
                new Alert(Alert.AlertType.INFORMATION,
                        "Customer Updated Successfully!").show();

                if (parent != null) {
                    parent.loadData();
                }

                close();
            } else {
                new Alert(Alert.AlertType.ERROR,
                        "Update Failed!").show();
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Points must be a number!").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Invalid Input!").show();
        }

    }

    // ---- NÚT CANCEL ----
    @FXML
    public void onCancel() {
        close();
    }

    private void close() {
        Stage s = (Stage) txtName.getScene().getWindow();
        s.close();
    }

    void setCustomerData(int parseInt, String text, String text0, String text1, int parseInt0, String text2) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
