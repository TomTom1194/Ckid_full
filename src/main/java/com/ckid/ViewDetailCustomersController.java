/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Customers;

public class ViewDetailCustomersController {

    @FXML
    private Label lblId;
    @FXML
    private Label lblName;
    @FXML
    private Label lblPhone;
    @FXML
    private Label lblEmail;
    @FXML
    private Label lblPoints;
    @FXML
    private Label lblMembership;
    @FXML
    private Label lblRegisterDate;

    private CustomersController parent;

    public void setParent(CustomersController c) {
        this.parent = c;
    }

    // giữ lại customer để Edit dùng
    private Customers currentCustomer;

    // ---- nhận dữ liệu từ CustomersController ----
    public void setCustomer(Customers c) {
        currentCustomer = c;

        lblId.setText(String.valueOf(c.getId()));
        lblName.setText(c.getName());
        lblPhone.setText(c.getPhone());
        lblEmail.setText(c.getEmail());
        lblPoints.setText(String.valueOf(c.getPoints()));
        lblMembership.setText(c.getMembershipLevel());
        lblRegisterDate.setText(String.valueOf(c.getRegisterDate()));
    }

    // ---- NÚT CLOSE ----
    public void onClose(javafx.event.ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();
        stage.close();
    }

    // ---- NÚT EDIT ----
    @FXML
    public void onEdit(ActionEvent event) {

        

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/edit_customer.fxml")
            );
            Parent root = loader.load();

            EditCustomerController controller = loader.getController();
            controller.setCustomer(currentCustomer);
            controller.setParent(parent);

            Stage stage = new Stage();
            stage.setTitle("Edit Customer");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((Node) event.getSource())
                    .getScene().getWindow());

            stage.showAndWait(); // ⭐ quan trọng

            // code ở đây chạy sau khi form Edit đóng
            parent.loadData(); // nếu muốn refresh lại bảng

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Cannot open Edit Customer form!").show();
        }
    }

}
