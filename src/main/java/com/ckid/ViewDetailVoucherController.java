/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.VoucherDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Voucher;

import java.time.format.DateTimeFormatter;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;

public class ViewDetailVoucherController {

    @FXML
    private Label lblId;
    @FXML
    private Label lblCode;
    @FXML
    private Label lblDescription;
    @FXML
    private Label lblDiscountType;
    @FXML
    private Label lblDiscountValue;
    @FXML
    private Label lblMinOrderValue;
    @FXML
    private Label lblStartDate;
    @FXML
    private Label lblEndDate;

    private final DateTimeFormatter formatter
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final VoucherDAO voucherDAO = new VoucherDAO();

    private Voucher voucher;

    public void setVoucher(Voucher v) {
        this.voucher = v;

        lblId.setText(String.valueOf(v.getId()));
        lblCode.setText(v.getCode());
        lblDescription.setText(v.getDescription());
        lblDiscountType.setText(v.getDiscountType());
        lblDiscountValue.setText(v.getDiscountValue().toString());
        lblMinOrderValue.setText(v.getMinOrderValue().toString());
        lblStartDate.setText(v.getStartDate().format(formatter));
        lblEndDate.setText(v.getEndDate().format(formatter));
    }

    private void refreshView() {
        if (voucher == null) {
            return;
        }

        lblId.setText(String.valueOf(voucher.getId()));
        lblCode.setText(voucher.getCode());
        lblDescription.setText(voucher.getDescription());
        lblDiscountType.setText(voucher.getDiscountType());
        lblDiscountValue.setText(voucher.getDiscountValue().toString());
        lblMinOrderValue.setText(voucher.getMinOrderValue().toString());
        lblStartDate.setText(voucher.getStartDate().format(formatter));
        lblEndDate.setText(voucher.getEndDate().format(formatter));
    }

    @FXML
    private void onEdit() throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/edit_voucher.fxml")
        );

        Parent root = loader.load();

        EditVoucherController controller = loader.getController();
        controller.setVoucher(voucher);

        
        controller.setOnUpdated(() -> {
            refreshView();
        });

        Stage stage = new Stage();
        stage.setTitle("Edit Voucher");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    @FXML
    private void onClose() {
        Stage stage = (Stage) lblCode.getScene().getWindow();
        stage.close();
    }
}
